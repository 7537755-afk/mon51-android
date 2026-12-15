package ru.mon51.weather

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONArray
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Api {
    const val BASE = "https://mon51.ru"

    fun getChartData(devType: String, hours: Int): MutableList<Pair<Long, Double>> {
        val end = System.currentTimeMillis()
        val start = end - hours * 3_600_000L
        val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
        fmt.timeZone = TimeZone.getTimeZone("UTC")
        val url = "$BASE/get-chart-data/?start_date=${fmt.format(Date(start))}&end_date=${fmt.format(Date(end))}&dev_type=$devType"
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 10_000
        conn.readTimeout = 15_000
        try {
            val text = InputStreamReader(conn.inputStream, Charsets.UTF_8).readText()
            val arr = JSONArray(text)
            val out = ArrayList<Pair<Long, Double>>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out.add(parseIso(o.getString("date")) to o.getDouble("temp"))
            }
            out.sortBy { it.first }
            return out
        } finally {
            conn.disconnect()
        }
    }

    private fun parseIso(s: String): Long = try {
        val f = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        f.timeZone = TimeZone.getTimeZone("UTC")
        f.parse(if (s.length > 19) s.substring(0, 19) else s)?.time ?: 0L
    } catch (e: Exception) {
        0L
    }

    fun fetchBitmap(url: String): Bitmap? = try {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 10_000
        conn.readTimeout = 20_000
        conn.inputStream.use { BitmapFactory.decodeStream(it) }
    } catch (e: Exception) {
        null
    }
}
