package ru.mon51.weather

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Api {
    const val BASE = "https://mon51.ru"

    fun httpGet(url: String, timeoutMs: Int = 20000): String {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 10_000
        conn.readTimeout = timeoutMs
        try {
            return InputStreamReader(conn.inputStream, Charsets.UTF_8).readText()
        } finally {
            conn.disconnect()
        }
    }

    fun getChartData(devType: String, hours: Int): MutableList<Pair<Long, Double>> {
        val end = System.currentTimeMillis()
        val start = end - hours * 3_600_000L
        val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
        fmt.timeZone = TimeZone.getTimeZone("UTC")
        val url = "$BASE/get-chart-data/?start_date=${fmt.format(Date(start))}&end_date=${fmt.format(Date(end))}&dev_type=$devType"
        val arr = JSONArray(httpGet(url))
        val out = ArrayList<Pair<Long, Double>>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out.add(parseIso(o.getString("date")) to o.getDouble("temp"))
        }
        out.sortBy { it.first }
        return out
    }

    private fun parseIso(s: String): Long = try {
        val f = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        f.timeZone = TimeZone.getTimeZone("UTC")
        f.parse(if (s.length > 19) s.substring(0, 19) else s)?.time ?: 0L
    } catch (e: Exception) {
        0L
    }

    fun openMeteoCurrent(lat: Double, lon: Double): JSONObject {
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$lat&longitude=$lon" +
            "&current=temperature_2m,apparent_temperature,wind_speed_10m,surface_pressure" +
            "&daily=temperature_2m_max,temperature_2m_min,precipitation_sum,sunrise,sunset" +
            "&timezone=auto&forecast_days=3&wind_speed_unit=ms"
        return JSONObject(httpGet(url))
    }

    fun openMeteoRegion(cities: List<Triple<String, Double, Double>>): JSONArray {
        val lat = cities.joinToString(",") { it.second.toString() }
        val lon = cities.joinToString(",") { it.third.toString() }
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$lat&longitude=$lon" +
            "&current=temperature_2m,apparent_temperature,wind_speed_10m,surface_pressure" +
            "&daily=temperature_2m_max,temperature_2m_min,precipitation_sum,sunrise,sunset" +
            "&timezone=auto&forecast_days=3&wind_speed_unit=ms"
        return JSONArray(httpGet(url, 30000))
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
