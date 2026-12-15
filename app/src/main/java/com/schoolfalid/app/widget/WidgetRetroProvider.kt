package com.schoolfalid.app.widget

import android.content.Context

/** Ретро-виджет в пиксель-арт стиле (RemoteViews: widget_retro.xml). */
class WidgetRetroProvider : BaseScheduleWidgetProvider() {
    override val providerClass: Class<*> = WidgetRetroProvider::class.java

    companion object {
        fun updateAll(context: Context) {
            WidgetRenderer.updateFor(context, WidgetRetroProvider::class.java)
        }
    }
}
