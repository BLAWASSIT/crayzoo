package com.crayzoo.coloring.kids.games

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import com.crayzoo.coloring.kids.Ui

/**
 * The paint box on the right of coloring and drawing screens: big round paints
 * that small fingers can't miss. The chosen one gets a white ring.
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
            val sel = i == selected
            val r = minOf(s.width(), s.height()) * (if (sel) 0.47f else 0.4f)
            val cx = s.centerX(); val cy = s.centerY()
            val color = colors[i]
            outline.strokeWidth = r * 0.12f
            if (sel) {
                // A white ring shows the chosen paint.
                paint.color = Ui.WHITE
                c.drawCircle(cx, cy, r * 1.12f, paint)
            }
            paint.color = Ui.shade(if (color == GLITTER) Ui.GOLD else color, 0.75f)
            c.drawCircle(cx, cy + r * 0.1f, r, paint)
            paint.color = if (color == GLITTER) Ui.GOLD else color
            c.drawCircle(cx, cy, r, paint)
            c.drawCircle(cx, cy, r, outline)
            paint.color = 0x66FFFFFF
            c.drawCircle(cx - r * 0.35f, cy - r * 0.35f, r * 0.25f, paint)
            if (color == GLITTER) {
                paint.color = Ui.WHITE
                c.drawPath(Ui.starPath(cx + r * 0.15f, cy + r * 0.1f, r * 0.45f), paint)
            }
            if (color == ERASER && !numbers) {
                // An eraser: pink block on the white paint.
                paint.color = 0xFFFF8FAB.toInt()
                c.save(); c.rotate(-30f, cx, cy)
                c.drawRoundRect(cx - r * 0.55f, cy - r * 0.28f, cx + r * 0.55f, cy + r * 0.28f, r * 0.12f, r * 0.12f, paint)
                c.drawRoundRect(cx - r * 0.55f, cy - r * 0.28f, cx + r * 0.55f, cy + r * 0.28f, r * 0.12f, r * 0.12f, outline)
                c.restore()
            }
            if (numbers) Ui.label(c, "${i + 1}", cx, cy, r * 0.95f)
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
