package ru.mon51.weather

object TideParser {
    data class Tide(
        val rising: Boolean,
        val level: String,
        val nextHigh: String,
        val nextLow: String
    )

    fun parse(html: String): Tide? {
        val rising = html.contains("Прибывает")
        val level = Regex("Уровень:\\s*(-?[\\d.]+)\\s*м").find(html)?.groupValues?.get(1) ?: return null

        fun section(after: String): String {
            val idx = html.indexOf(after)
            if (idx < 0) return "—"
            val m = Regex("<b>(\\d{1,2}:\\d{2})</b>\\s*\\(\\s*(-?[\\d.]+)\\s*м\\s*\\)").find(html, idx) ?: return "—"
            return m.groupValues[1] + " (" + m.groupValues[2] + " м)"
        }

        val high = section("Ближ. прилив")
        val low = section("Ближ. отлив")
        return Tide(rising, level, high, low)
    }
}
