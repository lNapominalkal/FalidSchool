package com.schoolfalid.app.widget

import android.content.Context

/** Виджет 2×2 (RemoteViews: widget_2x2.xml). */
class Widget2x2Provider : BaseScheduleWidgetProvider() {
    override val providerClass: Class<*> = Widget2x2Provider::class.java

    companion object {
        fun updateAll(context: Context) {
            WidgetRenderer.updateFor(context, Widget2x2Provider::class.java)
        }
    }
}
