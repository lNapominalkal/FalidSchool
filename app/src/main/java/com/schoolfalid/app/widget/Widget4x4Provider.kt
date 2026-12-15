package com.schoolfalid.app.widget

import android.content.Context

/** Виджет 4×4 (RemoteViews: widget_4x4.xml, до 6 строк списка). */
class Widget4x4Provider : BaseScheduleWidgetProvider() {
    override val providerClass: Class<*> = Widget4x4Provider::class.java

    companion object {
        fun updateAll(context: Context) {
            WidgetRenderer.updateFor(context, Widget4x4Provider::class.java)
        }
    }
}
