package com.schoolfalid.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import com.schoolfalid.app.MainActivity
import com.schoolfalid.app.R
import com.schoolfalid.app.data.NowState
import com.schoolfalid.app.data.ScheduleRepository

/**
 * Общий рендер виджетов. Каждый AppWidgetProvider (2×2, 4×2, 4×4, ретро)
 * вызывает [render] со своим layout/идом — RemoteViews собираются нативно,
 * живой обратный отсчёт обеспечивает Chronometer, тикающий без обновлений.
 */
object WidgetRenderer {

    private val allProviders = listOf(
        Widget2x2Provider::class.java,
        ScheduleWidgetProvider::class.java,
        Widget4x4Provider::class.java,
        WidgetRetroProvider::class.java
    )

    /** Обновляет экземпляры всех четырёх виджетов. */
    fun updateAll(ctx: Context) {
        val mgr = AppWidgetManager.getInstance(ctx)
        for (cls in allProviders) {
            val ids = mgr.getAppWidgetIds(ComponentName(ctx, cls)) ?: continue
            for (id in ids) render(ctx, mgr, id, cls)
        }
    }

    /** Обновляет экземпляры одного провайдера. */
    fun updateFor(ctx: Context, provider: Class<*>) {
        val mgr = AppWidgetManager.getInstance(ctx)
        val ids = mgr.getAppWidgetIds(ComponentName(ctx, provider)) ?: return
        for (id in ids) render(ctx, mgr, id, provider)
    }

    private fun layoutFor(provider: Class<*>): Int = when (provider) {
        Widget2x2Provider::class.java -> R.layout.widget_2x2
        Widget4x4Provider::class.java -> R.layout.widget_4x4
        WidgetRetroProvider::class.java -> R.layout.widget_retro
        else -> R.layout.widget_4x2
    }

    fun render(ctx: Context, mgr: AppWidgetManager, widgetId: Int, provider: Class<*>) {
        val st = ScheduleRepository(ctx).computeNowState()
        val rv = RemoteViews(ctx.packageName, layoutFor(provider))

        // Бейдж статуса
        val badge = when {
            st.finished -> "ВСЕ УРОКОВ НЕТ"
            st.isActive -> "ИДЁТ УРОК"
            else -> "ПЕРЕМЕНА"
        }
        setText(rv, R.id.w_badge, badge)

        // Предмет и время
        setText(rv, R.id.w_subject, st.subject)
        setText(rv, R.id.w_time, "${st.start} — ${st.end}")

        // Прогресс-бар (если есть в layout)
        trySetProgress(rv, R.id.w_progress, st.progress)

        // Строка «След: ...»
        setText(rv, R.id.w_next, if (st.finished && st.nextLine.isBlank()) "На сегодня всё" else st.nextLine)

        // Живой обратный отсчёт через Chronometer
        val chronoId = findChronoId(provider)
        if (chronoId != 0) {
            if (!st.finished && st.remainingMs > 0) {
                val base = SystemClock.elapsedRealtime() + st.remainingMs
                rv.setChronometer(chronoId, base, null, true)
                rv.setChronometerCountDown(chronoId, true)
                rv.setViewVisibility(chronoId, View.VISIBLE)
            } else {
                rv.setChronometer(chronoId, 0L, null, false)
                rv.setViewVisibility(chronoId, View.GONE)
            }
        }

        // Мини-превью оставшихся уроков (фиксированные TextView-строки)
        renderRows(rv, st, rowIdsFor(provider))

        // Клик → открыть приложение
        val pi = PendingIntent.getActivity(
            ctx, widgetId, Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        rv.setOnClickPendingIntent(R.id.w_root, pi)

        mgr.updateAppWidget(widgetId, rv)
    }

    private fun findChronoId(provider: Class<*>): Int = when (provider) {
        Widget2x2Provider::class.java -> R.id.w2_chrono
        Widget4x4Provider::class.java -> R.id.w4_chrono
        WidgetRetroProvider::class.java -> R.id.wr_chrono
        else -> R.id.w_chrono
    }

    private fun rowIdsFor(provider: Class<*>): IntArray = when (provider) {
        Widget4x4Provider::class.java -> intArrayOf(
            R.id.w4_row1, R.id.w4_row2, R.id.w4_row3,
            R.id.w4_row4, R.id.w4_row5, R.id.w4_row6
        )
        WidgetRetroProvider::class.java -> intArrayOf(
            R.id.wr_row1, R.id.wr_row2, R.id.wr_row3, R.id.wr_row4
        )
        else -> intArrayOf(
            R.id.w_row1, R.id.w_row2, R.id.w_row3, R.id.w_row4
        )
    }

    private fun renderRows(rv: RemoteViews, st: NowState, rowIds: IntArray) {
        rowIds.forEachIndexed { i, rid ->
            val l = st.visibleLessons.getOrNull(i)
            if (l != null) {
                rv.setViewVisibility(rid, View.VISIBLE)
                val flags = buildString {
                    if (l.dz) append(" 📝")
                    if (l.kr) append(" ❗")
                }
                rv.setTextViewText(rid, "${l.start}  ${l.subject}$flags")
            } else {
                rv.setViewVisibility(rid, View.GONE)
            }
        }
    }

    private fun setText(rv: RemoteViews, id: Int, text: String) {
        try {
            rv.setTextViewText(id, text)
        } catch (_: Exception) {
            // В layout нет такого id — пропускаем
        }
    }

    private fun trySetProgress(rv: RemoteViews, id: Int, progress: Int) {
        try {
            rv.setProgressBar(id, 100, progress, false)
        } catch (_: Exception) {
        }
    }
}
