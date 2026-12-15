package com.crayzoo.coloring.kids.games

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.MotionEvent
import com.crayzoo.coloring.kids.R
import com.crayzoo.coloring.kids.Sound
import com.crayzoo.coloring.kids.Ui

/** Free drawing in three styles: crayons on paper, glowing neon on black, and mirror drawing. */
class DrawView(host: Host) : GameView(host) {
    private val mode = host.def.variant // free, glow, mirror
    private val glow = mode == "glow"
    private val mirror = mode == "mirror"
    private class Stroke(val path: Path, val color: Int, val width: Float)

    private val strokes = ArrayList<Stroke>()
    private var current: Stroke? = null
    private val palette = if (glow) intArrayOf(
        0xFFFF4FD8.toInt(), 0xFF39FF14.toInt(), 0xFF00E5FF.toInt(), 0xFFFFEA00.toInt(), 0xFFFF6D00.toInt(), 0xFFB388FF.toInt(), 0xFFFFFFFF.toInt(), 0xFFFF1744.toInt(),
    ) else Crayons.BOX.filter { it != Crayons.GLITTER && it != Crayons.ERASER }.toIntArray()
    private val crayons = Crayons(palette)
    private val paper = RectF()
    private val done = RectF()
    private val clear = RectF()
    private val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }

    init { ask(str(R.string.ask_color)) }

    override fun restart() { strokes.clear(); invalidate() }

    private var demoDone = false

    override fun layoutGame() {
        val pw = area.height() * 0.36f
        paper.set(area.left + area.height() * 0.24f, area.top, area.right - pw - area.width() * 0.02f, area.bottom)
        crayons.layout(RectF(paper.right + area.width() * 0.02f, area.top, area.right, area.bottom), 2)
        val d = area.height() * 0.2f
        done.set(area.left, area.bottom - d, area.left + d, area.bottom)
        clear.set(area.left, area.bottom - d * 2.25f, area.left + d, area.bottom - d * 1.25f)
        if (host.demo && !demoDone) {
            demoDone = true
            // A sun, a house and a smiling flower, drawn by "a child".
            val w = paper.width(); val h = paper.height(); val l = paper.left; val t = paper.top
            fun s(color: Int, vararg xy: Float) {
                val p = Path(); p.moveTo(l + xy[0] * w, t + xy[1] * h)
                var i = 2
                while (i < xy.size) { p.lineTo(l + xy[i] * w, t + xy[i + 1] * h); i += 2 }
                strokes += Stroke(p, color, h * 0.03f)
            }
            val sun = Path().apply { addCircle(l + w * .82f, t + h * .2f, h * .09f, Path.Direction.CW) }
            strokes += Stroke(sun, palette[2 % palette.size], h * 0.03f)
            for (k in 0 until 8) { val a = k * Math.PI / 4; s(palette[1 % palette.size], .82f + .1f * Math.cos(a).toFloat() * h / w, .2f + .13f * Math.sin(a).toFloat(), .82f + .15f * Math.cos(a).toFloat() * h / w, .2f + .19f * Math.sin(a).toFloat()) }
            s(palette[0], .12f, .85f, .12f, .55f, .3f, .35f, .48f, .55f, .48f, .85f, .12f, .85f)
            s(palette[6 % palette.size], .25f, .85f, .25f, .7f, .35f, .7f, .35f, .85f)
            s(palette[4 % palette.size], .65f, .9f, .65f, .62f)
            for (k in 0 until 6) { val a = k * Math.PI / 3; s(palette[8 % palette.size], .65f, .55f, .65f + .07f * Math.cos(a).toFloat() * h / w, .55f + .07f * Math.sin(a).toFloat()) }
            s(palette[3 % palette.size], .02f, .95f, .98f, .95f)
        }
    }

    override fun drawGame(c: Canvas) {
        paint.shader = null
        paint.color = if (glow) 0xFF120B2E.toInt() else Ui.WHITE
        c.drawRoundRect(paper, paper.height() * 0.05f, paper.height() * 0.05f, paint)
        c.save(); c.clipRect(paper)
        if (mirror) {
            paint.color = 0x22000000
            c.drawRect(paper.centerX() - 2f, paper.top, paper.centerX() + 2f, paper.bottom, paint)
        }
        val w = paper.height() * 0.025f
        for (s in strokes + listOfNotNull(current)) {
            drawStroke(c, s, w)
            if (mirror) { c.save(); c.scale(-1f, 1f, paper.centerX(), 0f); drawStroke(c, s, w); c.restore() }
        }
        c.restore()
        crayons.draw(c)
        Buttons.done(c, done)
        Buttons.clear(c, clear)
    }

    private fun drawStroke(c: Canvas, s: Stroke, w: Float) {
        if (glow) {
            pen.color = s.color; pen.alpha = 50; pen.strokeWidth = w * 3.2f; c.drawPath(s.path, pen)
            pen.alpha = 120; pen.strokeWidth = w * 1.8f; c.drawPath(s.path, pen)
            pen.color = Color.WHITE; pen.alpha = 230; pen.strokeWidth = w * 0.6f; c.drawPath(s.path, pen)
        } else {
            pen.color = s.color; pen.alpha = 255; pen.strokeWidth = s.width; c.drawPath(s.path, pen)
        }
    }

    override fun touchGame(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val k = crayons.hit(e.x, e.y)
                if (k >= 0) { crayons.selected = k; host.sound.play(Sound.Fx.TAP); return true }
                if (done.contains(e.x, e.y)) { if (strokes.isNotEmpty()) win() else host.sound.play(Sound.Fx.OOPS); return true }
                if (clear.contains(e.x, e.y)) { strokes.clear(); host.sound.play(Sound.Fx.PAINT); return true }
                if (!paper.contains(e.x, e.y)) return false
                current = Stroke(Path().apply { moveTo(e.x, e.y); lineTo(e.x + 0.1f, e.y) }, palette[crayons.selected], paper.height() * 0.03f)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val s = current ?: return false
                for (h in 0 until e.historySize) s.path.lineTo(e.getHistoricalX(h), e.getHistoricalY(h))
                s.path.lineTo(e.x, e.y)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                current?.let { strokes += it }
                current = null
                return true
            }
        }
        return false
    }
}
