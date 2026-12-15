package com.schoolfalid.app.web

import android.content.Context
import android.webkit.JavascriptInterface
import com.schoolfalid.app.widget.WidgetScheduler
import com.schoolfalid.app.widget.WidgetUpdater

class WebAppInterface(private val context: Context) {

    /** Сохраняет JSON-расписание недели (массив из 7 дней) и обновляет все виджеты. */
    @JavascriptInterface
    fun saveSchedule(json: String) {
        context.getSharedPreferences("schedule", Context.MODE_PRIVATE)
            .edit().putString("week", json).apply()
        WidgetUpdater.updateAll(context)
        WidgetScheduler.scheduleNext(context)
    }

    /** Возвращает сохранённый JSON расписания (пустая строка, если пусто). */
    @JavascriptInterface
    fun getSchedule(): String {
        return context.getSharedPreferences("schedule", Context.MODE_PRIVATE)
            .getString("week", "") ?: ""
    }
}
