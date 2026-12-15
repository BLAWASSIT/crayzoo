package com.crayzoo.coloring.kids.games

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.crayzoo.coloring.kids.Ui

/**
 * The crayon box on the right of coloring and drawing screens. Each crayon is a big
 * target; the chosen one slides out.
 */
class Crayons(val colors: IntArray, private val numbers: Boolean = false) {
    var selected = 0
    private val slots = Array(colors.size) { RectF() }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val outline = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = Ui.INK; strokeJoin = Paint.Join.ROUND }

    /** Lays the crayons out in [box], in [cols] columns. */
    fun layout(box: RectF, cols: Int) {
        val rows = (colors.size + cols - 1) / cols
        val cw = box.width() / cols
        val ch = box.height() / rows
        for (i in colors.indices) {
            val col = i % cols; val row = i / cols
            slots[i].set(box.left + col * cw, box.top + row * ch, box.left + (col + 1) * cw, box.top + (row + 1) * ch)
        }
    }

    fun hit(x: Float, y: Float): Int = slots.indexOfFirst { it.contains(x, y) }

    fun draw(c: Canvas) {
        for (i in colors.indices) {
            val s = slots[i]
            val pad = s.height() * 0.14f
            val out = if (i == selected) -s.width() * 0.12f else 0f
            val body = RectF(s.left + s.width() * 0.22f + out, s.top + pad, s.right - s.width() * 0.08f + out, s.bottom - pad)
            val tip = body.width() * 0.0f + body.height() * 0.55f
            val color = colors[i]
            paint.shader = null
            outline.strokeWidth = s.height() * 0.05f
            // Tip, then the body with a paper band.
            val p = Path().apply {
                moveTo(body.left + tip, body.top); lineTo(body.left, body.centerY()); lineTo(body.left + tip, body.bottom); close()
            }
            paint.color = if (color == GLITTER) Ui.GOLD else color
            c.drawPath(p, paint); c.drawPath(p, outline)
            val rr = RectF(body.left + tip - 2f, body.top, body.right, body.bottom)
            c.drawRoundRect(rr, body.height() * 0.25f, body.height() * 0.25f, paint)
            paint.color = 0x55FFFFFF
            c.drawRect(rr.left + rr.width() * 0.25f, rr.top, rr.left + rr.width() * 0.45f, rr.bottom, paint)
            c.drawRoundRect(rr, body.height() * 0.25f, body.height() * 0.25f, outline)
            if (color == GLITTER) {
                paint.color = Ui.WHITE
                for (k in 0 until 3) c.drawPath(Ui.starPath(rr.left + rr.width() * (0.3f + k * 0.22f), rr.centerY() + (k - 1) * rr.height() * 0.15f, rr.height() * 0.2f), paint)
            }
            if (color == ERASER) {
                paint.color = 0xFFFF8FAB.toInt()
                c.drawRoundRect(RectF(rr.right - rr.width() * 0.3f, rr.top, rr.right, rr.bottom), body.height() * 0.25f, body.height() * 0.25f, paint)
            }
            if (numbers) Ui.label(c, "${i + 1}", rr.left + rr.width() * 0.62f, rr.centerY(), rr.height() * 0.62f)
        }
    }

    companion object {
        /** Special "colors" that are tools. */
        const val GLITTER = 0xFEFFD24A.toInt()
        const val ERASER = 0xFFFFFFFF.toInt()

        val BOX = intArrayOf(
            0xFFF44336.toInt(), 0xFFFF9800.toInt(), 0xFFFFD600.toInt(), 0xFF8BC34A.toInt(),
            0xFF2E9E4F.toInt(), 0xFF4FC3F7.toInt(), 0xFF1E63D6.toInt(), 0xFF9C27B0.toInt(),
            0xFFFF6FB0.toInt(), 0xFF8D5A3B.toInt(), 0xFF3B2A4A.toInt(), 0xFFFFE0B2.toInt(),
            GLITTER, ERASER,
        )
    }
}
