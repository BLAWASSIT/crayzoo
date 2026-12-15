package com.crayzoo.coloring.kids.art

import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Region

/** One fillable area of a picture. In coloring pages each part is one region the child paints. */
class Part(val path: Path, val color: Int)

/** Lines and dots drawn on top of the parts (eyes, mouths, seams). They are never colored. */
class Ink(val path: Path, val fill: Boolean, val width: Float = 2.2f)

/**
 * A picture drawn in a 100 x 100 box. All Crayzoo art is built from these, so the same
 * drawing is a sticker, a quiz picture and a coloring page.
 */
class Pic(val parts: List<Part>, val ink: List<Ink>, val outline: Float = 2.4f) {

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        color = INK_COLOR
    }
    private val m = Matrix()
    private val tmp = Path()

    /**
     * Draws the picture into [dst] (keeping it square and centered).
     * [colors] overrides part colors (coloring pages); [alpha] fades the whole picture.
     */
    fun draw(
        c: Canvas, dst: RectF, colors: IntArray? = null, alpha: Int = 255, lines: Boolean = true,
        overlay: ((Canvas, Int, Path) -> Unit)? = null,
    ) {
        val s = minOf(dst.width(), dst.height()) / 100f
        c.save()
        c.translate(dst.centerX() - 50f * s, dst.centerY() - 50f * s)
        c.scale(s, s)
        fill.alpha = alpha
        parts.forEachIndexed { i, p ->
            fill.color = colors?.getOrNull(i) ?: p.color
            fill.alpha = alpha
            c.drawPath(p.path, fill)
            overlay?.invoke(c, i, p.path)
            if (lines && outline > 0f) {
                stroke.strokeWidth = outline
                stroke.alpha = alpha
                c.drawPath(p.path, stroke)
            }
        }
        for (k in ink) {
            if (k.fill) {
                fill.color = INK_COLOR; fill.alpha = alpha
                c.drawPath(k.path, fill)
            } else {
                stroke.strokeWidth = k.width; stroke.alpha = alpha
                c.drawPath(k.path, stroke)
            }
        }
        c.restore()
    }

    /** The index of the top-most part under (x, y), in [dst] coordinates, or -1. */
    fun hit(dst: RectF, x: Float, y: Float): Int {
        val s = minOf(dst.width(), dst.height()) / 100f
        val px = (x - (dst.centerX() - 50f * s)) / s
        val py = (y - (dst.centerY() - 50f * s)) / s
        for (i in parts.indices.reversed()) {
            val r = Region()
            // Regions work on whole numbers, so test in a 10x finer grid.
            m.setScale(10f, 10f)
            parts[i].path.transform(m, tmp)
            r.setPath(tmp, Region(-100, -100, 1100, 1100))
            if (r.contains((px * 10).toInt(), (py * 10).toInt())) return i
        }
        return -1
    }

    companion object {
        const val INK_COLOR = 0xFF3B2A4A.toInt()
    }
}

/** Small builder so pictures read like drawing instructions. Coordinates are in a 100 x 100 box. */
class PicBuilder {
    private val parts = ArrayList<Part>()
    private val ink = ArrayList<Ink>()

    fun part(path: Path, color: Long) { parts += Part(path, color.toInt()) }

    fun circle(cx: Float, cy: Float, r: Float, color: Long) = part(Shapes.circle(cx, cy, r), color)
    fun oval(l: Float, t: Float, r: Float, b: Float, color: Long) = part(Path().apply { addOval(RectF(l, t, r, b), Path.Direction.CW) }, color)
    fun rect(l: Float, t: Float, r: Float, b: Float, color: Long, radius: Float = 0f) =
        part(Path().apply { addRoundRect(RectF(l, t, r, b), radius, radius, Path.Direction.CW) }, color)
    fun poly(color: Long, vararg xy: Float) = part(Shapes.poly(*xy), color)
    fun rotOval(cx: Float, cy: Float, rx: Float, ry: Float, deg: Float, color: Long) = part(Shapes.rotOval(cx, cy, rx, ry, deg), color)

    fun dot(cx: Float, cy: Float, r: Float) { ink += Ink(Shapes.circle(cx, cy, r), fill = true) }
    fun line(vararg xy: Float, width: Float = 2.2f) {
        val p = Path(); p.moveTo(xy[0], xy[1])
        var i = 2
        while (i < xy.size) { p.lineTo(xy[i], xy[i + 1]); i += 2 }
        ink += Ink(p, fill = false, width = width)
    }
    /** A smile from (x0, y) to (x1, y) bending down by [depth]. */
    fun smile(x0: Float, x1: Float, y: Float, depth: Float, width: Float = 2.2f) {
        val p = Path(); p.moveTo(x0, y); p.quadTo((x0 + x1) / 2, y + depth * 2, x1, y)
        ink += Ink(p, fill = false, width = width)
    }
    fun inkPath(path: Path, fill: Boolean, width: Float = 2.2f) { ink += Ink(path, fill, width) }

    fun build(outline: Float = 2.4f) = Pic(parts.toList(), ink.toList(), outline)
}

fun pic(outline: Float = 2.4f, block: PicBuilder.() -> Unit): Pic = PicBuilder().apply(block).build(outline)
