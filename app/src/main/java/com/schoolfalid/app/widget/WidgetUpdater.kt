package com.schoolfalid.app.widget

import android.content.Context

/** Фасад: обновить все виджеты (2×2, 4×2, 4×4, ретро). */
object WidgetUpdater {
    fun updateAll(context: Context) {
        WidgetRenderer.updateAll(context)
    }
}
