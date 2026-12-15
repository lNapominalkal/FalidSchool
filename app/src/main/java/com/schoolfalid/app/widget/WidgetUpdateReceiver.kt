package com.schoolfalid.app.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Принимает срабатывание AlarmManager: перерисовывает все виджеты
 * и планирует следующую границу урока.
 */
class WidgetUpdateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        WidgetRenderer.updateAll(context)
        WidgetScheduler.scheduleNext(context)
    }
}
