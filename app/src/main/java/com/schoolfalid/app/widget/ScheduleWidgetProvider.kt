package com.schoolfalid.app.widget

import android.content.Context

/** Виджет 4×2 — основной провайдер (RemoteViews: widget_4x2.xml). */
class ScheduleWidgetProvider : BaseScheduleWidgetProvider() {
    override val providerClass: Class<*> = ScheduleWidgetProvider::class.java

    companion object {
        /** Обновить все экземпляры этого виджета. */
        fun updateAll(context: Context) {
            WidgetRenderer.updateFor(context, ScheduleWidgetProvider::class.java)
        }
    }
}
