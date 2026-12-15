package ru.mon51.weather

import java.text.SimpleDateFormat
import java.util.Locale

object SunCalc {
    fun sunText(sunrise: String, sunset: String): String {
        val sr = if (sunrise.length > 10) sunrise.substring(11) else ""
        val ss = if (sunset.length > 10) sunset.substring(11) else ""
        return if (sr == "00:00" && ss == "00:00") {
            "Полярная ночь — солнце не восходит"
        } else if (ss == "24:00" || ss == "00:00") {
            "Полярный день — солнце не заходит"
        } else {
            try {
                val f = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
                val r = f.parse(sunrise)?.time ?: 0L
                val s = f.parse(sunset)?.time ?: 0L
                val mins = ((s - r) / 60000L).toInt()
                "Восход: $sr   Закат: $ss   День: ${mins / 60} ч ${mins % 60} мин"
            } catch (e: Exception) {
                "Восход: $sr   Закат: $ss"
            }
        }
    }
}
