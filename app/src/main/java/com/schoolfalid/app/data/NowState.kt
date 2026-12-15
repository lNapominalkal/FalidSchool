package com.schoolfalid.app.data

/**
 * Состояние «сейчас» для отрисовки виджетов.
 *
 * @param finished      уроки на сегодня закончились / выходной
 * @param isActive      сейчас идёт урок
 * @param subject       название текущего (или следующего) урока
 * @param start         начало текущего (или следующего) урока
 * @param end           конец текущего (или следующего) урока
 * @param remainingMs   сколько миллисекунд осталось до конца текущего / начала следующего
 * @param progress      прогресс текущего урока в процентах (0..100)
 * @param nextLine      строка «След: ...» / «Далее: ...» / пояснение про выходной
 * @param visibleLessons оставшиеся уроки (включая текущий), для превью-строк
 */
data class NowState(
    val finished: Boolean,
    val isActive: Boolean,
    val subject: String,
    val start: String,
    val end: String,
    val remainingMs: Long,
    val progress: Int,
    val nextLine: String,
    val visibleLessons: List<Lesson>
)
