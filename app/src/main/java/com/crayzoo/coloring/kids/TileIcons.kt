package com.crayzoo.coloring.kids

import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.crayzoo.coloring.kids.art.Art
import com.crayzoo.coloring.kids.engine.ActivityDef
import com.crayzoo.coloring.kids.engine.KidColor
import com.crayzoo.coloring.kids.engine.Kind
import com.crayzoo.coloring.kids.engine.ShapeKind
import com.crayzoo.coloring.kids.engine.Thing
import com.crayzoo.coloring.kids.engine.Visual
import com.crayzoo.coloring.kids.games.Visuals

/** Draws the little picture on each home tile, so children find games without reading. */
object TileIcons {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
    private val halfColors = HashMap<String, IntArray>()

    private fun sub(r: RectF, l: Float, t: Float, rr: Float, b: Float) =
        RectF(r.left + r.width() * l, r.top + r.height() * t, r.left + r.width() * rr, r.top + r.height() * b)

    fun draw(c: Canvas, d: ActivityDef, r: RectF) {
        when (d.kind) {
            Kind.COLORING, Kind.COLOR_BY_NUMBER -> coloring(c, d, r)
            Kind.PIXEL_ART -> pixel(c, r)
            Kind.DRAW -> draw(c, d.variant, r)
            Kind.TRACE -> trace(c, d.variant, r)
            Kind.DOTS -> dots(c, r)
            Kind.QUIZ -> quiz(c, d.variant, r)
            Kind.BALLOONS -> balloons(c, d.variant == "numbers", r)
            Kind.MEMORY -> memory(c, r)
            Kind.MUSIC -> music(c, d.id, r)
            Kind.JIGSAW -> jigsaw(c, r)
            Kind.MAZE -> maze(c, r)
            Kind.SCENE -> scene(c, d.variant, r)
        }
    }

    private fun coloring(c: Canvas, d: ActivityDef, r: RectF) {
        val pic = Art.page(d.variant)
        // Half the picture colored, half still white: "come and finish me".
        val colors = halfColors.getOrPut(d.id) { IntArray(pic.parts.size) { i -> if (i % 2 == 0 || i < 2) pic.parts[i].color else Ui.WHITE } }
        p.color = Ui.WHITE; p.style = Paint.Style.FILL
        c.drawRoundRect(sub(r, .08f, .08f, .92f, .92f), r.width() * .12f, r.width() * .12f, p)
        pic.draw(c, sub(r, .12f, .12f, .88f, .88f), colors)
        if (d.kind == Kind.COLOR_BY_NUMBER) Ui.label(c, "1 2 3", r.centerX(), r.bottom - r.height() * .14f, r.height() * .2f)
        else crayon(c, sub(r, .58f, .6f, .98f, .98f), 0xFFFF6F61.toInt())
    }

    private fun crayon(c: Canvas, r: RectF, color: Int) {
        c.save(); c.rotate(-40f, r.centerX(), r.centerY())
        val h = r.height() * .26f
        val body = RectF(r.left + r.width() * .25f, r.centerY() - h / 2, r.right, r.centerY() + h / 2)
        p.style = Paint.Style.FILL; p.color = color
        c.drawPath(Path().apply { moveTo(body.left, body.top); lineTo(r.left, r.centerY()); lineTo(body.left, body.bottom); close() }, p)
        c.drawRoundRect(body, h * .3f, h * .3f, p)
        p.style = Paint.Style.STROKE; p.color = Ui.INK; p.strokeWidth = h * .14f
        c.drawRoundRect(body, h * .3f, h * .3f, p)
        c.restore()
    }

    private fun pixel(c: Canvas, r: RectF) {
        val grid = listOf(".11.11.", "1221111", "1211111", "1111111", ".11111.", "..111..", "...1...")
        val box = sub(r, .14f, .14f, .86f, .86f)
        val s = box.width() / 7
        p.style = Paint.Style.FILL
        p.color = Ui.WHITE
        c.drawRoundRect(RectF(box).apply { inset(-s * .3f, -s * .3f) }, s * .6f, s * .6f, p)
        grid.forEachIndexed { y, row -> row.forEachIndexed { x, ch ->
            if (ch == '.') return@forEachIndexed
            p.color = if (ch == '1') 0xFFF44336.toInt() else 0xFFFF6FB0.toInt()
            if (y >= 4 && x >= 4) p.color = 0xFFEEEEEE.toInt()
            c.drawRect(box.left + x * s, box.top + y * s, box.left + (x + 1) * s - 1, box.top + (y + 1) * s - 1, p)
        } }
    }

    private fun squiggle(r: RectF, phase: Float = 0f) = Path().apply {
        moveTo(r.left, r.centerY())
        cubicTo(r.left + r.width() * .3f, r.top - r.height() * phase, r.left + r.width() * .4f, r.bottom, r.centerX(), r.centerY())
        cubicTo(r.left + r.width() * .6f, r.top, r.left + r.width() * .75f, r.bottom, r.right, r.centerY() - r.height() * .2f)
    }

    private fun draw(c: Canvas, mode: String, r: RectF) {
        val paper = sub(r, .1f, .1f, .9f, .9f)
        p.style = Paint.Style.FILL
        p.color = if (mode == "glow") 0xFF120B2E.toInt() else Ui.WHITE
        c.drawRoundRect(paper, r.width() * .12f, r.width() * .12f, p)
        p.style = Paint.Style.STROKE
        val colors = if (mode == "glow") intArrayOf(0xFFFF4FD8.toInt(), 0xFF39FF14.toInt(), 0xFF00E5FF.toInt()) else intArrayOf(0xFFF44336.toInt(), 0xFFFFD600.toInt(), 0xFF2196F3.toInt())
        if (mode == "mirror") {
            p.color = 0x33000000; p.strokeWidth = r.width() * .015f
            c.drawLine(paper.centerX(), paper.top, paper.centerX(), paper.bottom, p)
            val wing = Path().apply {
                moveTo(paper.centerX(), paper.centerY())
                cubicTo(paper.left, paper.top, paper.left, paper.centerY(), paper.centerX(), paper.centerY())
                cubicTo(paper.left + paper.width() * .1f, paper.bottom, paper.left + paper.width() * .3f, paper.bottom, paper.centerX(), paper.centerY())
            }
            p.color = 0xFFB06CFF.toInt(); p.strokeWidth = r.width() * .05f
            c.drawPath(wing, p)
            c.save(); c.scale(-1f, 1f, paper.centerX(), 0f); c.drawPath(wing, p); c.restore()
            return
        }
        colors.forEachIndexed { i, col ->
            val band = sub(r, .2f, .25f + i * .17f, .8f, .45f + i * .17f)
            if (mode == "glow") { p.color = col; p.alpha = 70; p.strokeWidth = r.width() * .1f; c.drawPath(squiggle(band), p); p.alpha = 255 }
            p.color = if (mode == "glow") 0xFFFFFFFF.toInt() else col
            p.strokeWidth = r.width() * (if (mode == "glow") .025f else .06f)
            if (mode == "glow") { p.color = col; p.strokeWidth = r.width() * .045f }
            c.drawPath(squiggle(band), p)
        }
    }

    private fun trace(c: Canvas, mode: String, r: RectF) {
        val text = when (mode) { "letters" -> "Aa"; "numbers" -> "123"; else -> "" }
        if (text.isNotEmpty()) {
            p.style = Paint.Style.STROKE; p.color = Ui.WHITE; p.strokeWidth = r.width() * .03f
            p.pathEffect = DashPathEffect(floatArrayOf(r.width() * .04f, r.width() * .03f), 0f)
            p.textSize = r.height() * (if (text.length == 3) .42f else .55f)
            p.typeface = Ui.BOLD; p.textAlign = Paint.Align.CENTER
            c.drawText(text, r.centerX(), r.centerY() + p.textSize * .36f, p)
            p.pathEffect = null
        } else {
            p.style = Paint.Style.STROKE; p.color = Ui.WHITE; p.strokeWidth = r.width() * .04f
            p.pathEffect = DashPathEffect(floatArrayOf(r.width() * .05f, r.width() * .04f), 0f)
            c.drawPath(Ui.starPath(r.centerX(), r.centerY() + r.height() * .03f, r.width() * .34f), p)
            p.pathEffect = null
        }
        // A pointing finger dot showing where to start.
        p.style = Paint.Style.FILL; p.color = Ui.GOLD
        c.drawCircle(r.left + r.width() * .74f, r.top + r.height() * .76f, r.width() * .08f, p)
    }

    private fun dots(c: Canvas, r: RectF) {
        val pts = listOf(.5f to .2f, .8f to .75f, .2f to .75f)
        p.style = Paint.Style.STROKE; p.color = Ui.WHITE; p.strokeWidth = r.width() * .035f
        c.drawLine(r.left + r.width() * .5f, r.top + r.height() * .2f, r.left + r.width() * .8f, r.top + r.height() * .75f, p)
        p.style = Paint.Style.FILL
        pts.forEachIndexed { i, (x, y) ->
            p.color = Ui.GOLD
            c.drawCircle(r.left + r.width() * x, r.top + r.height() * y, r.width() * .07f, p)
            Ui.label(c, "${i + 1}", r.left + r.width() * x, r.top + r.height() * y, r.width() * .1f, Ui.INK, Ui.WHITE)
        }
    }

    private fun quiz(c: Canvas, v: String, r: RectF) {
        val full = sub(r, .1f, .1f, .9f, .9f)
        when (v) {
            "count" -> {
                Visuals.draw(c, Visual.Group(Thing.APPLE, 3), sub(r, .08f, .1f, .92f, .6f))
                Ui.label(c, "3", r.centerX(), r.top + r.height() * .76f, r.height() * .3f)
            }
            "compare" -> {
                Visuals.draw(c, Visual.Group(Thing.STAR, 1), sub(r, .05f, .25f, .45f, .75f))
                Visuals.draw(c, Visual.Group(Thing.STAR, 4), sub(r, .52f, .2f, .95f, .8f))
            }
            "sums" -> Ui.label(c, "1+2", r.centerX(), r.centerY(), r.height() * .38f)
            "find_letter" -> Ui.label(c, "ABC", r.centerX(), r.centerY(), r.height() * .36f)
            "first_letter" -> {
                Art.apple.draw(c, sub(r, .08f, .2f, .58f, .8f))
                Ui.label(c, "A", r.left + r.width() * .74f, r.centerY(), r.height() * .44f)
            }
            "odd_one_out" -> {
                Art.star.draw(c, sub(r, .02f, .3f, .38f, .7f))
                Art.heart.draw(c, sub(r, .32f, .3f, .68f, .7f))
                Art.star.draw(c, sub(r, .62f, .3f, .98f, .7f))
            }
            "pattern" -> {
                val cs = listOf(KidColor.RED, KidColor.BLUE, KidColor.RED)
                cs.forEachIndexed { i, k -> Visuals.balloon(c, Ui.kid(k), sub(r, .04f + i * .23f, .2f, .27f + i * .23f, .8f)) }
                Ui.label(c, "?", r.left + r.width() * .84f, r.centerY(), r.height() * .34f)
            }
            "sizes" -> {
                Art.ball.draw(c, sub(r, .06f, .18f, .64f, .82f))
                Art.ball.draw(c, sub(r, .64f, .52f, .92f, .82f))
            }
            "shapes" -> {
                Visuals.shape(c, ShapeKind.CIRCLE, Ui.kid(KidColor.YELLOW), sub(r, .05f, .12f, .5f, .52f))
                Visuals.shape(c, ShapeKind.TRIANGLE, Ui.kid(KidColor.GREEN), sub(r, .5f, .12f, .95f, .52f))
                Visuals.shape(c, ShapeKind.SQUARE, Ui.kid(KidColor.RED), sub(r, .28f, .5f, .72f, .9f))
            }
            "colors" -> {
                listOf(KidColor.RED, KidColor.YELLOW, KidColor.BLUE).forEachIndexed { i, k -> Visuals.balloon(c, Ui.kid(k), sub(r, .06f + i * .3f, .15f, .34f + i * .3f, .85f)) }
            }
            "next_number" -> Ui.label(c, "1 2 ?", r.centerX(), r.centerY(), r.height() * .3f)
            else -> Art.star.draw(c, full)
        }
    }

    private fun balloons(c: Canvas, numbers: Boolean, r: RectF) {
        val cs = listOf(KidColor.PINK, KidColor.YELLOW, KidColor.GREEN)
        cs.forEachIndexed { i, k ->
            val b = sub(r, .04f + i * .3f, .12f + (i % 2) * .1f, .36f + i * .3f, .82f + (i % 2) * .1f)
            Visuals.balloon(c, Ui.kid(k), b)
            if (numbers) Ui.label(c, "${i + 3}", b.centerX(), b.top + b.height() * .36f, b.height() * .26f)
        }
    }

    private fun memory(c: Canvas, r: RectF) {
        val a = sub(r, .1f, .16f, .48f, .84f)
        val b = sub(r, .52f, .16f, .9f, .84f)
        Ui.candy(c, a, Ui.CREAM, a.width() * .16f)
        Art.cat.draw(c, RectF(a).apply { inset(a.width() * .1f, a.height() * .2f) })
        Ui.candy(c, b, 0xFFFFC93C.toInt(), b.width() * .16f)
        p.style = Paint.Style.FILL; p.color = 0x88FFFFFF.toInt()
        c.drawPath(Ui.starPath(b.centerX(), b.centerY(), b.width() * .28f), p)
    }

    private fun music(c: Canvas, id: String, r: RectF) {
        val rainbow = intArrayOf(0xFFF44336.toInt(), 0xFFFF9800.toInt(), 0xFFFFD600.toInt(), 0xFF4CAF50.toInt(), 0xFF2196F3.toInt())
        p.style = Paint.Style.FILL
        when (id) {
            "piano" -> {
                val box = sub(r, .1f, .2f, .9f, .82f)
                val w = box.width() / 5
                for (i in 0 until 5) {
                    p.color = Ui.WHITE
                    c.drawRoundRect(box.left + i * w + 2, box.top, box.left + (i + 1) * w - 2, box.bottom, w * .2f, w * .2f, p)
                    p.color = rainbow[i]
                    c.drawCircle(box.left + (i + .5f) * w, box.bottom - w * .5f, w * .25f, p)
                }
                p.color = Ui.INK
                for (i in listOf(1, 2, 4)) c.drawRoundRect(box.left + i * w - w * .25f, box.top, box.left + i * w + w * .25f, box.top + box.height() * .5f, w * .1f, w * .1f, p)
            }
            "xylophone" -> {
                val box = sub(r, .1f, .14f, .9f, .86f)
                val w = box.width() / 5
                for (i in 0 until 5) {
                    val h = box.height() * (1f - i * .12f)
                    p.color = rainbow[i]
                    c.drawRoundRect(box.left + i * w + 3, box.centerY() - h / 2, box.left + (i + 1) * w - 3, box.centerY() + h / 2, w * .3f, w * .3f, p)
                }
            }
            else -> {
                val d = sub(r, .14f, .3f, .86f, .86f)
                p.color = 0xFFE63946.toInt(); c.drawRoundRect(d, d.width() * .1f, d.width() * .1f, p)
                p.color = Ui.WHITE; c.drawOval(RectF(d.left, d.top - d.height() * .2f, d.right, d.top + d.height() * .25f), p)
                p.color = 0xFFFFC93C.toInt()
                p.style = Paint.Style.STROKE; p.strokeWidth = r.width() * .045f
                c.drawLine(r.left + r.width() * .3f, r.top + r.height() * .1f, r.left + r.width() * .48f, r.top + r.height() * .32f, p)
                c.drawLine(r.left + r.width() * .72f, r.top + r.height() * .1f, r.left + r.width() * .54f, r.top + r.height() * .32f, p)
            }
        }
        Ui.label(c, "♪", r.left + r.width() * .84f, r.top + r.height() * .16f, r.height() * .24f)
    }

    private fun jigsaw(c: Canvas, r: RectF) {
        val box = sub(r, .12f, .12f, .88f, .88f)
        p.style = Paint.Style.FILL; p.color = Ui.CREAM
        c.drawRect(box, p)
        Art.lion.draw(c, box)
        p.style = Paint.Style.STROKE; p.color = Ui.WHITE; p.strokeWidth = r.width() * .03f
        c.drawLine(box.centerX(), box.top, box.centerX(), box.bottom, p)
        c.drawLine(box.left, box.centerY(), box.right, box.centerY(), p)
        // One piece lifted out.
        p.style = Paint.Style.FILL; p.color = 0xFFFF9A3C.toInt()
        c.drawRect(box.centerX(), box.centerY(), box.right, box.bottom, p)
    }

    private fun maze(c: Canvas, r: RectF) {
        val b = sub(r, .12f, .12f, .88f, .88f)
        p.style = Paint.Style.STROKE; p.color = Ui.WHITE; p.strokeWidth = r.width() * .04f
        val s = b.width() / 4
        c.drawRect(b, p)
        c.drawLine(b.left + s, b.top, b.left + s, b.bottom - s, p)
        c.drawLine(b.left + s * 2, b.top + s, b.left + s * 2, b.bottom, p)
        c.drawLine(b.left + s * 3, b.top, b.left + s * 3, b.bottom - s, p)
        Art.lion.draw(c, RectF(b.left, b.top, b.left + s, b.top + s))
        Art.cupcake.draw(c, RectF(b.right - s, b.bottom - s, b.right, b.bottom))
    }

    private fun scene(c: Canvas, v: String, r: RectF) {
        when (v) {
            "aquarium" -> {
                p.style = Paint.Style.FILL; p.color = 0xFF7FD8FF.toInt()
                c.drawRoundRect(sub(r, .1f, .14f, .9f, .86f), r.width() * .1f, r.width() * .1f, p)
                Art.fish().draw(c, sub(r, .16f, .2f, .74f, .78f))
                Art.bubble.draw(c, sub(r, .68f, .2f, .86f, .38f))
            }
            "cake" -> {
                Art.cupcake.draw(c, sub(r, .12f, .2f, .78f, .92f))
                Art.candle.draw(c, sub(r, .56f, .06f, .9f, .46f))
            }
            else -> {
                Art.bear.draw(c, sub(r, .12f, .22f, .88f, .96f))
                Art.crown.draw(c, sub(r, .32f, .02f, .68f, .3f))
            }
        }
    }
}
