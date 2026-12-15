package ru.mon51.weather

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Updater {
    private const val INTERVAL = 15 * 60 * 1000L
    private const val PREFS = "mon51"

    fun schedule(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(
            context, 0, Intent(context, RefreshReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.setInexactRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP, 0, INTERVAL, pi)
    }

    fun updateNow(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, 0)
        try {
            val m = Api.getChartData("temp_m", 2)
            val k = Api.getChartData("temp_k", 2)
            if (m.isNotEmpty()) {
                prefs.edit().putString("m_txt", fmt(m.last().second)).apply()
            }
            if (k.isNotEmpty()) {
                prefs.edit().putString("k_txt", fmt(k.last().second)).apply()
            }
        } catch (e: Exception) {
            // показываем последний сохранённый результат
        }
        val mgr = AppWidgetManager.getInstance(context)
        val ids = mgr.getAppWidgetIds(ComponentName(context, WeatherWidget::class.java))
        if (ids.isEmpty()) return
        val views = RemoteViews(context.packageName, R.layout.widget_layout).apply {
            setTextViewText(R.id.wTempM, prefs.getString("m_txt", "—"))
            setTextViewText(R.id.wTempK, prefs.getString("k_txt", "—"))
            setTextViewText(R.id.wTime, "обновлено ${time()}")
        }
        mgr.updateAppWidget(ids, views)
    }

    fun fmt(t: Double): String = String.format(Locale.getDefault(), "%.1f°", t)

    private fun time(): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
}
