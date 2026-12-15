package com.crayzoo.coloring.kids.games

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.crayzoo.coloring.kids.Ui
import com.crayzoo.coloring.kids.art.Art
import com.crayzoo.coloring.kids.art.Shapes
import com.crayzoo.coloring.kids.engine.KidColor
import com.crayzoo.coloring.kids.engine.ShapeKind
import com.crayzoo.coloring.kids.engine.Visual
import kotlin.math.ceil
import kotlin.math.sqrt

/** Draws quiz visuals (numbers, letters, groups of things, shapes, balloons) into a box. */
object Visuals {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; color = Ui.INK; strokeJoin = Paint.Join.ROUND; strokeCap = Paint.Cap.ROUND
    }

    fun draw(c: Canvas, v: Visual, r: RectF) {
        when (v) {
            is Visual.Num -> Ui.label(c, "${v.n}", r.centerX(), r.centerY(), r.height() * 0.62f)
            is Visual.Letter -> Ui.label(c, v.c.toString(), r.centerX(), r.centerY(), r.height() * 0.66f)
            is Visual.Sign -> Ui.label(c, v.text, r.centerX(), r.centerY(), r.height() * 0.5f)
            is Visual.Item -> {
                val s = v.scale
                val sub = RectF(r.centerX() - r.width() * s / 2, r.centerY() - r.height() * s / 2, r.centerX() + r.width() * s / 2, r.centerY() + r.height() * s / 2)
                Art.of(v.thing).draw(c, sub)
            }
            is Visual.Group -> group(c, v, r)
            is Visual.Shape -> shape(c, v.shape, Ui.kid(v.color), r)
            is Visual.Balloon -> balloon(c, Ui.kid(v.color), r)
        }
    }

    private fun group(c: Canvas, g: Visual.Group, r: RectF) {
        val n = g.count
        // Pick the grid that makes items as big as possible in this box.
        var best = 1; var bestSize = 0f
        for (cols in 1..n) {
            val rows = ceil(n / cols.toFloat()).toInt()
            val size = minOf(r.width() / cols, r.height() / rows)
            if (size > bestSize) { bestSize = size; best = cols }
        }
        val cols = best
        val rows = ceil(n / cols.toFloat()).toInt()
        val size = bestSize * 0.92f
        val pic = Art.of(g.thing)
        for (i in 0 until n) {
            val row = i / cols
            val inRow = if (row == rows - 1) n - row * cols else cols
            val col = i % cols
            val x0 = r.centerX() - inRow * bestSize / 2 + col * bestSize
            val y0 = r.centerY() - rows * bestSize / 2 + row * bestSize
            val cell = RectF(x0 + (bestSize - size) / 2, y0 + (bestSize - size) / 2, x0 + (bestSize + size) / 2, y0 + (bestSize + size) / 2)
            pic.draw(c, cell)
        }
    }

    fun shapePath(s: ShapeKind, r: RectF): Path {
        val side = minOf(r.width(), r.height()) * 0.8f
        val cx = r.centerX(); val cy = r.centerY(); val h = side / 2
        return when (s) {
            ShapeKind.CIRCLE -> Shapes.circle(cx, cy, h)
            ShapeKind.SQUARE -> Shapes.rect(cx - h * 0.85f, cy - h * 0.85f, cx + h * 0.85f, cy + h * 0.85f, h * 0.12f)
            ShapeKind.TRIANGLE -> Shapes.poly(cx, cy - h, cx + h, cy + h * 0.8f, cx - h, cy + h * 0.8f)
            ShapeKind.STAR -> Shapes.star(cx, cy + h * 0.08f, h * 1.05f, h * 0.45f)
            ShapeKind.HEART -> Shapes.heart(cx - h, cy - h * 0.85f, cx + h, cy + h * 0.95f)
            ShapeKind.RECTANGLE -> Shapes.rect(cx - h, cy - h * 0.55f, cx + h, cy + h * 0.55f, h * 0.1f)
        }
    }

    fun shape(c: Canvas, s: ShapeKind, color: Int, r: RectF) {
        val p = shapePath(s, r)
        fill.color = color
        c.drawPath(p, fill)
        line.strokeWidth = r.height() * 0.035f
        c.drawPath(p, line)
    }

    fun balloon(c: Canvas, color: Int, r: RectF) {
        val w = minOf(r.width(), r.height() * 0.75f)
        val cx = r.centerX()
        val top = r.top + r.height() * 0.04f
        val body = RectF(cx - w * 0.42f, top, cx + w * 0.42f, top + r.height() * 0.66f)
        line.strokeWidth = r.height() * 0.018f
        val string = Path().apply {
            moveTo(cx, body.bottom); cubicTo(cx - w * 0.12f, body.bottom + r.height() * 0.1f, cx + w * 0.12f, body.bottom + r.height() * 0.18f, cx, r.bottom - r.height() * 0.02f)
        }
        c.drawPath(string, line)
        fill.color = color
        c.drawPath(Shapes.poly(cx, body.bottom - 2f, cx - w * 0.07f, body.bottom + r.height() * 0.05f, cx + w * 0.07f, body.bottom + r.height() * 0.05f), fill)
        c.drawOval(body, fill)
        line.strokeWidth = r.height() * 0.022f
        c.drawOval(body, line)
        fill.color = 0x66FFFFFF
        c.drawOval(RectF(body.left + body.width() * 0.18f, body.top + body.height() * 0.12f, body.left + body.width() * 0.38f, body.top + body.height() * 0.38f), fill)
    }

    fun balloonColor(k: KidColor) = Ui.kid(k)

    /** Rough size for a choice card holding [count] items: groups get wider cards. */
    fun aspect(v: Visual): Float = when (v) {
        is Visual.Group -> if (v.count > 3) 1.4f else 1f
        else -> 1f
    }

    fun sqrtCeil(n: Int) = ceil(sqrt(n.toFloat())).toInt()
}
