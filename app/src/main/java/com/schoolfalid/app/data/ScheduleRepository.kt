package com.schoolfalid.app.data

import android.content.Context
import org.json.JSONArray
import java.util.Calendar

/**
 * Хранение расписания (SharedPreferences) + вычисление текущего состояния.
 */
class ScheduleRepository(private val ctx: Context) {

    companion object {
        const val PREFS = "schedule"
        const val KEY_WEEK = "week"
    }

    fun getWeek(): List<Day> {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_WEEK, "") ?: ""
        if (raw.isBlank()) return defaultWeek()
        return try {
            parseWeek(raw)
        } catch (e: Exception) {
            defaultWeek()
        }
    }

    private fun parseWeek(json: String): List<Day> {
        val arr = JSONArray(json)
        return (0 until arr.length()).map { i ->
            val day = arr.getJSONObject(i)
            val arrL = day.optJSONArray("lessons") ?: JSONArray()
            val lessons = (0 until arrL.length()).map { j ->
                val o = arrL.getJSONObject(j)
                Lesson(
                    o.optString("subject"),
                    o.optString("start"),
                    o.optString("end"),
                    o.optBoolean("dz"),
                    o.optBoolean("kr"),
                    o.optString("type", "school")
                )
            }.sortedBy { it.start }
            Day(lessons)
        }
    }

    /** Вычисляет состояние «сейчас» для сегодняшнего дня. */
    fun computeNowState(): NowState {
        val cal = Calendar.getInstance()
        val dayIdx = ((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7) // Пн=0 .. Вс=6
        val isWeekend = dayIdx >= 5
        val day = getWeek().getOrNull(dayIdx) ?: Day(emptyList())
        val nowMs = cal.timeInMillis

        if (isWeekend || day.lessons.isEmpty()) {
            return NowState(
                finished = true, isActive = false,
                subject = "ВСЕ УРОКОВ НЕТ", start = "--:--", end = "--:--",
                remainingMs = 0L, progress = 100,
                nextLine = "Сегодня выходной", visibleLessons = emptyList()
            )
        }

        val parsed = day.lessons.mapNotNull { l ->
            val s = parseHm(l.start) ?: return@mapNotNull null
            val e = parseHm(l.end) ?: return@mapNotNull null
            val sMs = atToday(cal, s.first, s.second)
            val eMs = atToday(cal, e.first, e.second)
            Triple(l, sMs, eMs)
        }.sortedBy { it.second }

        if (parsed.isEmpty()) {
            return NowState(
                finished = true, isActive = false,
                subject = "ВСЕ УРОКОВ НЕТ", start = "--:--", end = "--:--",
                remainingMs = 0L, progress = 100,
                nextLine = "Расписание не задано", visibleLessons = emptyList()
            )
        }

        val lastEnd = parsed.maxOf { it.third }
        if (nowMs >= lastEnd) {
            return NowState(
                finished = true, isActive = false,
                subject = "ВСЕ УРОКОВ НЕТ", start = "--:--", end = "--:--",
                remainingMs = 0L, progress = 100,
                nextLine = "На сегодня всё", visibleLessons = emptyList()
            )
        }

        val active = parsed.firstOrNull { nowMs in it.second until it.third }
        val next = parsed.firstOrNull { it.second > nowMs }
        val remaining = parsed.filter { it.third > nowMs }.map { it.first }

        return if (active != null) {
            val total = (active.third - active.second).coerceAtLeast(1L)
            val passed = nowMs - active.second
            NowState(
                finished = false, isActive = true,
                subject = active.first.subject,
                start = active.first.start, end = active.first.end,
                remainingMs = active.third - nowMs,
                progress = ((passed * 100) / total).toInt().coerceIn(0, 100),
                nextLine = next?.let { "След: ${it.first.subject} • ${it.first.start}" }
                    ?: "Последний на сегодня",
                visibleLessons = remaining
            )
        } else {
            // Перемена до следующего урока
            NowState(
                finished = false, isActive = false,
                subject = next?.first?.subject ?: "ВСЕ УРОКОВ НЕТ",
                start = next?.first?.start ?: "--:--",
                end = next?.first?.end ?: "--:--",
                remainingMs = (next?.second ?: 0L) - nowMs,
                progress = 0,
                nextLine = next?.let { "Далее: ${it.first.subject} • ${it.first.start}" } ?: "",
                visibleLessons = remaining
            )
        }
    }

    /** Ближайшая граница (начало или конец ближайшего урока) — момент для AlarmManager. */
    fun nextBoundaryMs(): Long? {
        val cal = Calendar.getInstance()
        val dayIdx = ((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7)
        val day = getWeek().getOrNull(dayIdx) ?: return null
        val nowMs = cal.timeInMillis
        val bounds = day.lessons.flatMap { l ->
            listOfNotNull(
                parseHm(l.start)?.let { atToday(cal, it.first, it.second) },
                parseHm(l.end)?.let { atToday(cal, it.first, it.second) }
            )
        }.filter { it > nowMs }
        return bounds.minOrNull()
    }

    private fun parseHm(s: String): Pair<Int, Int>? =
        s.split(":").takeIf { it.size == 2 }
            ?.mapNotNull { it.toIntOrNull() }
            ?.takeIf { it.size == 2 }
            ?.let { it[0] to it[1] }

    private fun atToday(cal: Calendar, h: Int, m: Int): Long {
        val c = cal.clone() as Calendar
        c.set(Calendar.HOUR_OF_DAY, h)
        c.set(Calendar.MINUTE, m)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun defaultWeek(): List<Day> = listOf(
        Day(listOf(
            Lesson("Информатика", "09:20", "10:00", dz = true),
            Lesson("Математика", "10:10", "10:50", dz = true),
            Lesson("Музыка", "11:50", "12:30", dz = true),
            Lesson("География", "12:40", "13:20", dz = true, kr = true),
            Lesson("Русский язык", "13:30", "14:10", dz = true)
        )),
        Day(listOf(
            Lesson("Английский", "08:30", "09:10", dz = true),
            Lesson("Физическая культура", "09:20", "10:00", dz = true),
            Lesson("История", "10:10", "10:50", dz = true),
            Lesson("Математика", "11:50", "12:30", dz = true),
            Lesson("Русский язык", "12:40", "13:20", dz = true),
            Lesson("Литература", "13:30", "14:10", dz = true)
        )),
        Day(listOf(
            Lesson("Информатика", "08:30", "09:10", dz = true),
            Lesson("Информатика", "09:20", "10:00"),
            Lesson("Русский язык", "10:10", "10:50"),
            Lesson("Математика", "11:50", "12:30"),
            Lesson("Изобразительное искусство", "12:40", "13:20", dz = true),
            Lesson("Биология", "13:30", "14:10", dz = true)
        )),
        Day(listOf(
            Lesson("Русский язык", "08:30", "09:10"),
            Lesson("Физическая культура", "09:20", "10:00", dz = true),
            Lesson("Математика", "10:10", "10:50"),
            Lesson("Русский язык", "11:50", "12:30"),
            Lesson("История", "12:40", "13:20"),
            Lesson("Литература", "13:30", "14:10")
        )),
        Day(listOf(
            Lesson("Труд", "08:30", "09:10", dz = true, kr = true),
            Lesson("Труд", "09:20", "10:00", dz = true, kr = true),
            Lesson("Литература", "10:10", "10:50"),
            Lesson("Английский", "11:50", "12:30"),
            Lesson("История", "12:40", "13:20"),
            Lesson("Математика", "13:30", "14:10")
        )),
        Day(emptyList()),
        Day(emptyList())
    )
}
