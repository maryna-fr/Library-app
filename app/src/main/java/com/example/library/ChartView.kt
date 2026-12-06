package com.example.library

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.text.TextUtils
import android.text.TextPaint
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import java.util.Locale
import kotlin.math.min

/** Проста діаграма без сторонніх бібліотек: горизонтальна стовпчикова або кругова. */
class ChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    enum class Type { BAR, PIE }

    private var type = Type.BAR
    private var data: List<Pair<String, Int>> = emptyList()

    private fun dp(v: Float) = v * resources.displayMetrics.density
    private fun sp(v: Float) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, resources.displayMetrics)

    private val palette = intArrayOf(
        0xFF3F51B5.toInt(), 0xFFE53935.toInt(), 0xFF43A047.toInt(), 0xFFFB8C00.toInt(),
        0xFF8E24AA.toInt(), 0xFF00ACC1.toInt(), 0xFFFDD835.toInt(), 0xFF6D4C41.toInt()
    )

    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = sp(14f)
        color = resolveTextColor()
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val gapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
        color = Color.WHITE
    }

    private val pad = dp(12f)
    private val barRow = dp(40f)
    private val legendRow = dp(26f)

    fun setData(type: Type, data: List<Pair<String, Int>>) {
        this.type = type
        this.data = data
        requestLayout()
        invalidate()
    }

    private fun resolveTextColor(): Int {
        val tv = TypedValue()
        return if (context.theme.resolveAttribute(android.R.attr.textColorPrimary, tv, true)) {
            if (tv.resourceId != 0) context.getColor(tv.resourceId) else tv.data
        } else Color.BLACK
    }

    private fun pieSize(width: Int) = min(width - 2 * pad, dp(280f))

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val h = when {
            data.isEmpty() -> dp(120f)
            type == Type.BAR -> data.size * barRow + 2 * pad
            else -> pieSize(w) + data.size * legendRow + 3 * pad
        }
        setMeasuredDimension(w, h.toInt())
    }

    override fun onDraw(canvas: Canvas) {
        if (data.isEmpty()) {
            textPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(context.getString(R.string.chart_no_data), width / 2f, height / 2f, textPaint)
            return
        }
        if (type == Type.BAR) drawBars(canvas) else drawPie(canvas)
    }

    private fun baselineFor(centerY: Float): Float =
        centerY - (textPaint.ascent() + textPaint.descent()) / 2

    private fun drawBars(canvas: Canvas) {
        textPaint.textAlign = Paint.Align.LEFT
        val labelW = min(data.maxOf { textPaint.measureText(it.first) }, width * 0.4f)
        val valueW = textPaint.measureText(data.maxOf { it.second }.toString()) + dp(8f)
        val left = pad + labelW + dp(8f)
        val right = width - pad - valueW
        val max = data.maxOf { it.second }.coerceAtLeast(1)

        data.forEachIndexed { i, (label, value) ->
            val top = pad + i * barRow
            val centerY = top + barRow / 2
            val shown = TextUtils.ellipsize(label, textPaint, labelW, TextUtils.TruncateAt.END)
            canvas.drawText(shown.toString(), pad, baselineFor(centerY), textPaint)

            fillPaint.color = palette[i % palette.size]
            val barEnd = left + (right - left) * value / max
            canvas.drawRect(left, top + barRow * 0.15f, barEnd, top + barRow * 0.85f, fillPaint)
            canvas.drawText(value.toString(), barEnd + dp(6f), baselineFor(centerY), textPaint)
        }
    }

    private fun drawPie(canvas: Canvas) {
        textPaint.textAlign = Paint.Align.LEFT
        val total = data.sumOf { it.second }.coerceAtLeast(1)
        val size = pieSize(width)
        val oval = RectF((width - size) / 2, pad, (width + size) / 2, pad + size)

        var start = -90f
        data.forEachIndexed { i, (_, value) ->
            val sweep = 360f * value / total
            fillPaint.color = palette[i % palette.size]
            canvas.drawArc(oval, start, sweep, true, fillPaint)
            canvas.drawArc(oval, start, sweep, true, gapPaint)
            start += sweep
        }

        val box = dp(14f)
        data.forEachIndexed { i, (label, value) ->
            val centerY = pad + size + 2 * pad + i * legendRow + legendRow / 2
            fillPaint.color = palette[i % palette.size]
            canvas.drawRect(pad, centerY - box / 2, pad + box, centerY + box / 2, fillPaint)
            val percent = String.format(Locale.getDefault(), "%.0f%%", 100.0 * value / total)
            canvas.drawText("$label — $value ($percent)", pad + box + dp(8f), baselineFor(centerY), textPaint)
        }
    }
}
