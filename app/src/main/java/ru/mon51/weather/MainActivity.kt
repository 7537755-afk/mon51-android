package ru.mon51.weather

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())

    private lateinit var tabHome: View
    private lateinit var tabRegion: View
    private lateinit var tabGreen: View

    private lateinit var tvM: TextView
    private lateinit var tvK: TextView
    private lateinit var tvSun: TextView
    private lateinit var tvSummary: TextView
    private lateinit var tvTide: TextView
    private lateinit var tvStats: TextView
    private lateinit var tvDiff: TextView
    private lateinit var chart: TempChartView

    private lateinit var lvRegion: ListView
    private lateinit var regionAdapter: RegionAdapter

    private lateinit var imgGreen: ImageView
    private lateinit var tvGreen: TextView

    private var currentPeriod = 24

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tabHome = findViewById(R.id.tabHome)
        tabRegion = findViewById(R.id.tabRegion)
        tabGreen = findViewById(R.id.tabGreen)

        tvM = findViewById(R.id.tvM)
        tvK = findViewById(R.id.tvK)
        tvSun = findViewById(R.id.tvSun)
        tvSummary = findViewById(R.id.tvSummary)
        tvTide = findViewById(R.id.tvTide)
        tvStats = findViewById(R.id.tvStats)
        tvDiff = findViewById(R.id.tvDiff)
        chart = findViewById(R.id.chart)

        lvRegion = findViewById(R.id.lvRegion)
        regionAdapter = RegionAdapter(this)
        lvRegion.adapter = regionAdapter

        imgGreen = findViewById(R.id.imgGreen)
        tvGreen = findViewById(R.id.tvGreen)

        findViewById<Button>(R.id.btnHome).setOnClickListener { selectTab(0) }
        findViewById<Button>(R.id.btnRegion).setOnClickListener { selectTab(1) }
        findViewById<Button>(R.id.btnGreen).setOnClickListener { selectTab(2) }

        findViewById<Button>(R.id.p6).setOnClickListener { currentPeriod = 6; loadChart() }
        findViewById<Button>(R.id.p24).setOnClickListener { currentPeriod = 24; loadChart() }
        findViewById<Button>(R.id.p168).setOnClickListener { currentPeriod = 168; loadChart() }

        findViewById<Button>(R.id.btnRefresh).setOnClickListener { refreshAll() }

        selectTab(0)
        Updater.schedule(this)
        refreshAll()
    }

    private fun selectTab(which: Int) {
        tabHome.visibility = if (which == 0) View.VISIBLE else View.GONE
        tabRegion.visibility = if (which == 1) View.VISIBLE else View.GONE
        tabGreen.visibility = if (which == 2) View.VISIBLE else View.GONE
    }

    private fun refreshAll() {
        loadHome()
        loadChart()
        loadRegion()
        loadGreen()
    }

    private fun loadHome() {
        tvSun.text = "Загрузка…"
        tvSummary.text = ""
        tvTide.text = "Загрузка…"
        Thread {
            try {
                val meteo: JSONObject = Api.openMeteoCurrent(68.9707, 33.0749)
                val cur = meteo.getJSONObject("current")
                val daily = meteo.getJSONObject("daily")
                val temp = cur.getString("temperature_2m")
                val feels = cur.getString("apparent_temperature")
                val wind = cur.getString("wind_speed_10m")
                val pressure = (cur.getDouble("surface_pressure") * 0.75006).toInt()
                val sb = StringBuilder()
                sb.append("Ощущается: ").append(feels).append(" °C")
                sb.append("   Ветер: ").append(wind).append(" м/с")
                sb.append("   Давление: ").append(pressure).append(" мм")
                for (i in 0 until daily.getJSONArray("time").length()) {
                    val day = daily.getJSONArray("time").getString(i).substring(8, 10)
                    val month = daily.getJSONArray("time").getString(i).substring(5, 7)
                    sb.append("\n").append(day).append(".").append(month)
                        .append(":  ")
                        .append(String.format(Locale.getDefault(), "%.0f..%.0f°",
                            daily.getJSONArray("temperature_2m_min").getDouble(i),
                            daily.getJSONArray("temperature_2m_max").getDouble(i)))
                        .append("   осадки: ")
                        .append(String.format(Locale.getDefault(), "%.1f мм",
                            daily.getJSONArray("precipitation_sum").getDouble(i)))
                }
                val sunrise = daily.getJSONArray("sunrise").getString(0)
                val sunset = daily.getJSONArray("sunset").getString(0)
                val sunText = SunCalc.sunText(sunrise, sunset) +
                    "\nПолярная ночь: 02.12 — 10.01   Полярный день: 22.05 — 22.07"
                handler.post {
                    tvSummary.text = "Сейчас: $temp °C\n" + sb.toString()
                    tvSun.text = sunText
                }
            } catch (e: Exception) {
                handler.post { tvSun.text = "Прогноз: нет связи (${e.message})" }
            }
            try {
                val tide = TideParser.parse(Api.httpGet(Api.BASE + "/"))
                handler.post {
                    if (tide != null) {
                        val dir = if (tide.rising) "Прибывает ↑" else "Убывает ↓"
                        tvTide.text = "$dir   Уровень: ${tide.level} м\n" +
                            "Ближ. прилив: ${tide.nextHigh}   Ближ. отлив: ${tide.nextLow}"
                    } else {
                        tvTide.text = "Нет данных о приливах"
                    }
                }
            } catch (e: Exception) {
                handler.post { tvTide.text = "Приливы: нет связи" }
            }
        }.start()
    }

    private fun loadChart() {
        tvStats.text = "Загрузка…"
        tvDiff.text = ""
        Thread {
            try {
                val m = Api.getChartData("temp_m", currentPeriod)
                val k = Api.getChartData("temp_k", currentPeriod)
                val end = System.currentTimeMillis()
                val start = end - currentPeriod * 3_600_000L
                handler.post {
                    if (m.isNotEmpty()) tvM.text = "Мурманск: ${Updater.fmt(m.last().second)}"
                    if (k.isNotEmpty()) tvK.text = "Кола: ${Updater.fmt(k.last().second)}"
                    val sM = stats(m)
                    val sK = stats(k)
                    tvStats.text = "Мурманск: мин ${sM.first}, макс ${sM.second}, средн ${sM.third}, ${trend(m)}\n" +
                        "Кола: мин ${sK.first}, макс ${sK.second}, средн ${sK.third}, ${trend(k)}"
                    if (m.isNotEmpty() && k.isNotEmpty()) {
                        val diff = m.last().second - k.last().second
                        val sign = if (diff >= 0) "+" else ""
                        tvDiff.text = "Разница (Мурманск − Кола): $sign${String.format(Locale.getDefault(), "%.1f", diff)} °C"
                    }
                    chart.setData(listOf(m.toList(), k.toList()), start, end)
                }
            } catch (e: Exception) {
                handler.post { tvStats.text = "Ошибка: ${e.message}" }
            }
        }.start()
    }

    private fun loadRegion() {
        Thread {
            try {
                val arr: JSONArray = Api.openMeteoRegion(Cities.DATA)
                val list = ArrayList<RegionAdapter.Row>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val cur = o.getJSONObject("current")
                    val daily = o.getJSONObject("daily")
                    val name = Cities.DATA[i].first
                    val temp = String.format(Locale.getDefault(), "%.1f°", cur.getDouble("temperature_2m"))
                    val feels = String.format(Locale.getDefault(), "%.1f°", cur.getDouble("apparent_temperature"))
                    val wind = String.format(Locale.getDefault(), "%.1f м/с", cur.getDouble("wind_speed_10m"))
                    val pressure = (cur.getDouble("surface_pressure") * 0.75006).toInt().toString()
                    val sr = daily.getJSONArray("sunrise").getString(0)
                    val ss = daily.getJSONArray("sunset").getString(0)
                    val sun = SunCalc.sunText(sr, ss)
                    val times = daily.getJSONArray("time")
                    val tmax = daily.getJSONArray("temperature_2m_max")
                    val tmin = daily.getJSONArray("temperature_2m_min")
                    val prec = daily.getJSONArray("precipitation_sum")
                    val sb = StringBuilder()
                    for (d in 0 until times.length()) {
                        if (d > 0) sb.append("   ")
                        val day = times.getString(d).substring(8, 10)
                        val month = times.getString(d).substring(5, 7)
                        sb.append(day).append(".").append(month).append(": ")
                        sb.append(String.format(Locale.getDefault(), "%.0f..%.0f°",
                            tmin.getDouble(d), tmax.getDouble(d)))
                        sb.append("  осн. ")
                        sb.append(String.format(Locale.getDefault(), "%.1f мм", prec.getDouble(d)))
                    }
                    list.add(RegionAdapter.Row(
                        name,
                        temp,
                        "Ощущается: $feels   Ветер: $wind   Давление: $pressure мм",
                        sun,
                        sb.toString()
                    ))
                }
                handler.post { regionAdapter.setRows(list) }
            } catch (e: Exception) {
                handler.post {
                    Toast.makeText(this, "Область: нет связи", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun loadGreen() {
        tvGreen.text = "Загрузка снимка…"
        Thread {
            val bmp = Api.fetchBitmap(Api.BASE + "/camera-snapshot/")
            handler.post {
                if (bmp != null) {
                    imgGreen.setImageBitmap(bmp)
                    tvGreen.text = "Снимок теплицы: " +
                        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                } else {
                    tvGreen.text = "Камера недоступна"
                }
            }
        }.start()
    }

    private fun stats(data: List<Pair<Long, Double>>): Triple<String, String, String> {
        if (data.isEmpty()) return Triple("—", "—", "—")
        val temps = data.map { it.second }
        return Triple(
            Updater.fmt(temps.min()),
            Updater.fmt(temps.max()),
            Updater.fmt(temps.average())
        )
    }

    private fun trend(data: List<Pair<Long, Double>>): String {
        if (data.size < 2) return "—"
        val last = data.last()
        val target = last.first - 3_600_000L
        var best = data.first()
        var minDiff = Long.MAX_VALUE
        for (p in data) {
            val d = Math.abs(p.first - target)
            if (d < minDiff) {
                minDiff = d
                best = p
            }
        }
        val delta = last.second - best.second
        return when {
            delta > 0.05 -> String.format(Locale.getDefault(), "↗ +%.1f°/ч", delta)
            delta < -0.05 -> String.format(Locale.getDefault(), "↘ %.1f°/ч", delta)
            else -> "→ 0.0°/ч"
        }
    }
}
