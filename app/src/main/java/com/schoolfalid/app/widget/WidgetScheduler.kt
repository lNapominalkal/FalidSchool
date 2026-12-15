package com.schoolfalid.app.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.schoolfalid.app.data.ScheduleRepository

/**
 * Планирует точное пробуждение (AlarmManager) ровно на ближайшую границу урока,
 * чтобы виджет переключился на следующий урок/перемену в нужный момент.
 */
object WidgetScheduler {

    private const val REQUEST_CODE = 42

    fun scheduleNext(ctx: Context) {
        val next = ScheduleRepository(ctx).nextBoundaryMs() ?: return
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(
            ctx, REQUEST_CODE,
            Intent(ctx, WidgetUpdateReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                // Без разрешения на точные будильники — неточный, но всё равно сработает
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pi)
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pi)
            }
        } catch (e: SecurityException) {
            am.set(AlarmManager.RTC_WAKEUP, next, pi)
        }
    }
}
