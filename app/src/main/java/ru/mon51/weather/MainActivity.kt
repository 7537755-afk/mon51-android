package ru.mon51.weather

import android.app.Activity
import android.graphics.Bitmap
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var tvTempM: TextView
    private lateinit var tvTempK: TextView
    private lateinit var tvStats: TextView
    private lateinit var tvCam: TextView
    private lateinit var imgCam: ImageView
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        tvTempM = findViewById(R.id.tvTempM)
        tvTempK = findViewById(R.id.tvTempK)
        tvStats = findViewById(R.id.tvStats)
        tvCam = findViewById(R.id.tvCam)
        imgCam = findViewById(R.id.imgCam)
        findViewById<Button>(R.id.btnRefresh).setOnClickListener { refresh() }
        Updater.schedule(this)
        refresh()
    }

    private fun refresh() {
        tvTempM.text = "Мурманск: загрузка…"
        tvTempK.text = "Кола: загрузка…"
        tvStats.text = ""
        Thread {
            try {
                val m = Api.getChartData("temp_m", 24)
                val k = Api.getChartData("temp_k", 24)
                val sM = stats(m)
                val sK = stats(k)
                handler.post {
                    tvTempM.text = "Мурманск: ${m.lastOrNull()?.second?.let { Updater.fmt(it) } ?: "—"}"
                    tvTempK.text = "Кола: ${k.lastOrNull()?.second?.let { Updater.fmt(it) } ?: "—"}"
                    tvStats.text = "За 24 ч:\n" +
                        "Мурманск — мин ${sM.first}°, макс ${sM.second}°, средн ${sM.third}°\n" +
                        "Кола — мин ${sK.first}°, макс ${sK.second}°, средн ${sK.third}°"
                }
                Updater.updateNow(this)
            } catch (e: Exception) {
                handler.post {
                    tvTempM.text = "Мурманск: нет связи"
                    tvTempK.text = "Кола: нет связи"
                    Toast.makeText(this, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
            val bmp: Bitmap? = Api.fetchBitmap("${Api.BASE}/camera-snapshot/")
            if (bmp != null) {
                handler.post {
                    imgCam.setImageBitmap(bmp)
                    tvCam.text = "Теплица, снимок: " +
                        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                }
            }
        }.start()
    }

    private fun stats(data: List<Pair<Long, Double>>): Triple<String, String, String> {
        if (data.isEmpty()) return Triple("—", "—", "—")
        val temps = data.map { it.second }
        val min = temps.min()
        val max = temps.max()
        val avg = temps.average()
        return Triple(Updater.fmt(min), Updater.fmt(max), Updater.fmt(avg))
    }
}
