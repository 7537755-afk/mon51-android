package ru.mon51.weather

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context

class WeatherWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        Updater.updateNow(context)
    }

    override fun onEnabled(context: Context) {
        Updater.schedule(context)
        Updater.updateNow(context)
    }
}
