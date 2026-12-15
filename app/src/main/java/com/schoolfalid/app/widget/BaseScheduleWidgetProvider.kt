package com.schoolfalid.app.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent

/**
 * Базовый провайдер для всех четырёх виджетов SchoolFalid.
 * Наследники задают только [providerClass] — по нему WidgetRenderer выбирает layout и id-элементов.
 */
abstract class BaseScheduleWidgetProvider : android.appwidget.AppWidgetProvider() {

    protected abstract val providerClass: Class<*>

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        WidgetRenderer.updateFor(context, providerClass)
        WidgetScheduler.scheduleNext(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
    }

    override fun onEnabled(context: Context) {
        WidgetScheduler.scheduleNext(context)
    }
}
