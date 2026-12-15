package com.crayzoo.coloring.kids.games

import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.SystemClock
import android.view.MotionEvent
import com.crayzoo.coloring.kids.R
import com.crayzoo.coloring.kids.Sound
import com.crayzoo.coloring.kids.Ui
import com.crayzoo.coloring.kids.engine.Glyph
import com.crayzoo.coloring.kids.engine.Glyphs
import com.crayzoo.coloring.kids.engine.ShapeKind
import com.crayzoo.coloring.kids.engine.TraceProgress
import kotlin.math.sin

/** Trace letters, numbers or shapes with a finger, following the arrows in order. */
class TraceView(host: Host) : GameView(host) {
    private val set: List<Glyph> = Glyphs.set(host.def.variant)
    private var round: List<Glyph> = emptyList()
    private var index = 0
    private lateinit var trace: TraceProgress
    private val box = RectF()
    private var doneAt = 0L
    private val track = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
    private val dash = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; color = 0x88FFFFFF.toInt() }
    private val colors = intArrayOf(0xFFFF6FB0.toInt(), 0xFF3FA9F5.toInt(), 0xFF4CC38A.toInt(), 0xFFFF9A3C.toInt(), 0xFFB06CFF.toInt())

    init { restart() }

    override fun restart() {
        // Letters and numbers go in order, a few more each time; shapes are random.
        val plays = host.prefs.plays(host.def.id)
        round = if (host.def.variant == "shapes") set.shuffled(rnd).take(3)
        else List(3) { set[(plays * 3 + it) % set.size] }
        index = 0
        begin()
    }

    private fun begin() {
        trace = TraceProgress(round[index])
        if (host.demo) trace.strokes.take(2).flatten().take(trace.strokes.take(2).flatten().size - 4).forEach { trace.touch(it.x, it.y) }
        doneAt = 0L
        ask(str(R.string.ask_trace))
        host.say(spoken(round[index]))
    }

    private fun spoken(g: Glyph): String = when (host.def.variant) {
        "shapes" -> ShapeKind.valueOf(g.label.uppercase()).name(host.lang)
        else -> g.label
    }

    override fun layoutGame() {
        val s = area.height() * 0.98f
        box.set(area.centerX() - s / 2, area.top, area.centerX() + s / 2, area.top + s)
    }

    override val animating get() = true

    private fun pt(x: Float, y: Float) = floatArrayOf(box.left + x * box.width(), box.top + y * box.height())

    override fun drawGame(c: Canvas) {
        val now = SystemClock.uptimeMillis()
        if (doneAt != 0L && now - doneAt > 900) {
            if (index + 1 >= round.size) { doneAt = 0L; win(); } else { index++; begin() }
        }
        Ui.panel(c, box, 0xFF5B3FD0.toInt(), box.width() * 0.08f)
        val w = box.width() * 0.085f
        val color = colors[index % colors.size]
        trace.strokes.forEachIndexed { si, pts ->
            val path = Path()
            pts.forEachIndexed { i, p -> val (x, y) = pt(p.x, p.y).let { it[0] to it[1] }; if (i == 0) path.moveTo(x, y) else path.lineTo(x, y) }
            track.color = 0x40FFFFFF; track.strokeWidth = w
            c.drawPath(path, track)
            dash.strokeWidth = w * 0.12f
            dash.pathEffect = DashPathEffect(floatArrayOf(w * 0.3f, w * 0.35f), 0f)
            c.drawPath(path, dash)
            // The traced part, in color.
            val f = trace.fraction(si)
            if (f > 0f) {
                val done = Path()
                val n = (pts.size * f).toInt().coerceAtLeast(1)
                for (i in 0 until n) { val q = pt(pts[i].x, pts[i].y); if (i == 0) done.moveTo(q[0], q[1]) else done.lineTo(q[0], q[1]) }
                track.color = color; track.strokeWidth = w * 0.9f
                c.drawPath(done, track)
            }
            // Number each stroke at its start.
            if (trace.strokes.size > 1 && si >= trace.stroke) {
                val s = pt(pts[0].x, pts[0].y)
                paint.color = Ui.WHITE
                c.drawCircle(s[0], s[1], w * 0.42f, paint)
                Ui.label(c, "${si + 1}", s[0], s[1], w * 0.55f, Ui.INK, Ui.WHITE)
            }
        }
        trace.nextPoint?.let { p ->
            val q = pt(p.x, p.y)
            val pulse = 1f + 0.18f * sin(now / 140f)
            paint.color = Ui.GOLD
            c.drawCircle(q[0], q[1], w * 0.55f * pulse, paint)
            paint.color = Ui.WHITE
            c.drawPath(Ui.starPath(q[0], q[1], w * 0.36f), paint)
        }
        if (doneAt != 0L) {
            val t = ((now - doneAt) / 400f).coerceAtMost(1f)
            Ui.label(c, round[index].label.takeIf { it.length == 1 } ?: "★", box.right + area.width() * 0.08f, box.centerY(), box.height() * 0.3f * easeOutBack(t))
        }
    }

    override fun touchGame(e: MotionEvent): Boolean {
        if (doneAt != 0L) return false
        if (e.actionMasked != MotionEvent.ACTION_DOWN && e.actionMasked != MotionEvent.ACTION_MOVE) return false
        var moved = false
        for (h in 0 until e.historySize) moved = feed(e.getHistoricalX(h), e.getHistoricalY(h)) || moved
        moved = feed(e.x, e.y) || moved
        if (trace.done) {
            doneAt = SystemClock.uptimeMillis()
            host.sound.play(Sound.Fx.GOOD)
            host.say(spoken(round[index]))
        }
        return moved
    }

    private fun feed(x: Float, y: Float): Boolean {
        val before = trace.stroke
        val moved = trace.touch((x - box.left) / box.width(), (y - box.top) / box.height())
        if (trace.stroke != before && !trace.done) host.sound.play(Sound.Fx.TAP)
        return moved
    }
}
