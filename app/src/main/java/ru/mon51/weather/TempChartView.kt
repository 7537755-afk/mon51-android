package ru.mon51.weather

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TempChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var series: List<List<Pair<Long, Double>>> = emptyList()
    private var startMs = 0L
    private var endMs = 1L
    private val colors = intArrayOf(0xFF6366F1.toInt(), 0xFF10B981.toInt())
    private val legend = arrayOf("Мурманск", "Кола")

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = 4f }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 24f
        color = 0xFF64748B.toInt()
    }
    private val gridPaint = Paint().apply {
        color = 0xFFE2E8F0.toInt()
        strokeWidth = 1f
    }
    private val timeFmt = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault())

    fun setData(series: List<List<Pair<Long, Double>>>, startMs: Long, endMs: Long) {
        this.series = series
        this.startMs = startMs
        this.endMs = endMs
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val padL = 66f
        val padR = 16f
        val padT = 46f
        val padB = 54f
        val cw = w - padL - padR
        val ch = h - padT - padB
        if (cw <= 0 || ch <= 0) return

        canvas.drawColor(Color.WHITE)

        if (series.all { it.isEmpty() }) {
            canvas.drawText("Нет данных за период", padL, h / 2, textPaint)
            return
        }

        var minY = Double.MAX_VALUE
        var maxY = -Double.MAX_VALUE
        for (s in series) for (p in s) {
            if (p.second < minY) minY = p.second
            if (p.second > maxY) maxY = p.second
        }
        if (minY > maxY) return
        var span = maxY - minY
        if (span < 2.0) span = 2.0
        val yMin = minY - span * 0.1
        val yMax = maxY + span * 0.1
        val yRange = yMax - yMin
        val spanSec = (endMs - startMs).toFloat().coerceAtLeast(1f)

        for (i in 0..4) {
            val t = yMin + yRange * i / 4.0
            val y = padT + (ch * (1.0 - (t - yMin) / yRange)).toFloat()
            canvas.drawLine(padL, y, w - padR, y, gridPaint)
            canvas.drawText(String.format(Locale.getDefault(), "%.0f°", t), 6f, y + 8f, textPaint)
        }

        for (i in 0..4) {
            val t = startMs + ((endMs - startMs) * i / 4.0).toLong()
            val x = padL + cw * i / 4f
            canvas.drawText(timeFmt.format(Date(t)), (x - 36f).coerceAtLeast(4f), h - 14f, textPaint)
        }

        series.forEachIndexed { idx, s ->
            if (s.isEmpty()) return@forEachIndexed
            linePaint.color = colors[idx % colors.size]
            val path = Path()
            var first = true
            for (p in s) {
                val x = padL + cw * ((p.first - startMs).toFloat() / spanSec)
                val y = padT + (ch * (1.0 - (p.second - yMin) / yRange)).toFloat()
                if (first) {
                    path.moveTo(x, y)
                    first = false
                } else {
                    path.lineTo(x, y)
                }
            }
            canvas.drawPath(path, linePaint)
        }

        series.forEachIndexed { idx, s ->
            if (s.isEmpty()) return@forEachIndexed
            textPaint.color = colors[idx % colors.size]
            canvas.drawText(legend[idx % legend.size], padL, 22f, textPaint)
        }
        textPaint.color = 0xFF64748B.toInt()
    }
}
