package com.crayzoo.coloring.kids

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.crayzoo.coloring.kids.engine.Category
import com.crayzoo.coloring.kids.engine.KidColor

/** Shared colors and drawing helpers for the whole app. */
object Ui {
    val BOLD: Typeface = Typeface.create("sans-serif-black", Typeface.BOLD)

    const val SKY = 0xFF7B5CF0.toInt()
    const val SKY_DARK = 0xFF5B3FD0.toInt()
    const val CREAM = 0xFFFFF8E7.toInt()
    const val INK = 0xFF3B2A4A.toInt()
    const val WHITE = Color.WHITE
    const val GOLD = 0xFFFFC93C.toInt()

    fun categoryColor(c: Category): Int = when (c) {
        Category.COLORING -> 0xFFFF6FB0.toInt()
        Category.DRAWING -> 0xFFB06CFF.toInt()
        Category.NUMBERS -> 0xFF3FA9F5.toInt()
        Category.LETTERS -> 0xFF4CC38A.toInt()
        Category.PUZZLES -> 0xFFFF9A3C.toInt()
        Category.MUSIC -> 0xFFFFC93C.toInt()
        Category.PLAY -> 0xFF2EC4B6.toInt()
    }

    fun kid(c: KidColor): Int = c.argb.toInt()

    /** Makes a color darker (for shadows and borders). */
    fun shade(color: Int, f: Float = 0.75f): Int =
        Color.argb(Color.alpha(color), (Color.red(color) * f).toInt(), (Color.green(color) * f).toInt(), (Color.blue(color) * f).toInt())

    fun lighten(color: Int, f: Float = 0.35f): Int =
        Color.argb(Color.alpha(color), (Color.red(color) + (255 - Color.red(color)) * f).toInt(),
            (Color.green(color) + (255 - Color.green(color)) * f).toInt(), (Color.blue(color) + (255 - Color.blue(color)) * f).toInt())

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = BOLD; textAlign = Paint.Align.CENTER }
    private val textStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = BOLD; textAlign = Paint.Align.CENTER; style = Paint.Style.STROKE; strokeJoin = Paint.Join.ROUND
    }

    /** A chunky rounded "candy" tile: shadow, body, and a soft highlight on top. */
    fun candy(c: Canvas, r: RectF, color: Int, radius: Float = r.height() * 0.22f, pressed: Boolean = false) {
        val depth = r.height() * 0.06f
        fill.shader = null
        fill.color = shade(color, 0.7f)
        c.drawRoundRect(r.left, r.top + depth, r.right, r.bottom + depth, radius, radius, fill)
        val top = if (pressed) depth * 0.7f else 0f
        fill.color = color
        c.drawRoundRect(r.left, r.top + top, r.right, r.bottom + top, radius, radius, fill)
        // Soft highlight across the top, like a glossy sticker.
        fill.color = Color.argb(60, 255, 255, 255)
        val inset = r.height() * 0.08f
        c.drawRoundRect(r.left + inset, r.top + top + inset * 0.6f, r.right - inset, r.top + top + r.height() * 0.38f, radius * 0.6f, radius * 0.6f, fill)
    }

    /** A flat rounded panel with a soft drop shadow, for big play areas. */
    fun panel(c: Canvas, r: RectF, color: Int, radius: Float = r.height() * 0.06f) {
        fill.shader = null
        fill.color = shade(color, 0.7f)
        c.drawRoundRect(r.left, r.top + r.height() * 0.02f, r.right, r.bottom + r.height() * 0.02f, radius, radius, fill)
        fill.color = color
        c.drawRoundRect(r, radius, radius, fill)
    }

    /** White text with a dark outline, centered on (x, y). */
    fun label(c: Canvas, s: String, x: Float, y: Float, size: Float, color: Int = WHITE, outline: Int = INK) {
        text.textSize = size; textStroke.textSize = size
        textStroke.strokeWidth = size * 0.16f
        textStroke.color = outline
        val base = y - (text.ascent() + text.descent()) / 2
        c.drawText(s, x, base, textStroke)
        text.color = color
        c.drawText(s, x, base, text)
    }

    /** Fits [s] in [maxWidth] by shrinking the size if needed. */
    fun fitSize(s: String, size: Float, maxWidth: Float): Float {
        text.textSize = size
        val w = text.measureText(s)
        return if (w <= maxWidth) size else size * maxWidth / w
    }

    /** The playful purple background with soft doodles, used behind every screen. */
    fun background(c: Canvas, w: Float, h: Float, base: Int = SKY) {
        fill.shader = LinearGradient(0f, 0f, 0f, h, lighten(base, 0.12f), shade(base, 0.88f), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, fill)
        fill.shader = null
        fill.color = Color.argb(28, 255, 255, 255)
        val step = h / 5f
        var row = 0
        var y = step * 0.5f
        while (y < h + step) {
            var x = if (row % 2 == 0) step * 0.4f else step * 1.1f
            while (x < w + step) {
                when ((row + (x / step).toInt()) % 3) {
                    0 -> c.drawCircle(x, y, step * 0.13f, fill)
                    1 -> c.drawPath(starPath(x, y, step * 0.16f), fill)
                    else -> c.drawRoundRect(x - step * 0.1f, y - step * 0.1f, x + step * 0.1f, y + step * 0.1f, step * 0.05f, step * 0.05f, fill)
                }
                x += step * 1.4f
            }
            y += step; row++
        }
    }

    fun starPath(cx: Float, cy: Float, r: Float): Path = Path().apply {
        for (i in 0 until 10) {
            val a = Math.toRadians(-90.0 + i * 36.0)
            val rr = if (i % 2 == 0) r else r * 0.45f
            val x = cx + rr * Math.cos(a).toFloat(); val y = cy + rr * Math.sin(a).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }

    /** A round back button with a left arrow. */
    fun backButton(c: Canvas, cx: Float, cy: Float, r: Float) {
        candy(c, RectF(cx - r, cy - r, cx + r, cy + r), 0xFFFF6F61.toInt(), r)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = WHITE; style = Paint.Style.STROKE; strokeWidth = r * 0.22f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        }
        val path = Path().apply { moveTo(cx + r * 0.1f, cy - r * 0.4f); lineTo(cx - r * 0.32f, cy); lineTo(cx + r * 0.1f, cy + r * 0.4f) }
        c.drawPath(path, p)
        c.drawLine(cx - r * 0.3f, cy, cx + r * 0.42f, cy, p)
    }
}
