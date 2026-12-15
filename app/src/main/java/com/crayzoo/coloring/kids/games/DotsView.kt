package com.crayzoo.coloring.kids.games

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.SystemClock
import android.view.MotionEvent
import com.crayzoo.coloring.kids.R
import com.crayzoo.coloring.kids.Sound
import com.crayzoo.coloring.kids.Ui
import com.crayzoo.coloring.kids.engine.Dots
import kotlin.math.sin

/** Connect the numbered dots in order; the finished outline fills with color. */
class DotsView(host: Host) : GameView(host) {
    private var picture = 0
    private lateinit var dots: Dots
    private val box = RectF()
    private var doneAt = 0L
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND; color = Ui.INK }
    private val fills = intArrayOf(0xFFFFC93C.toInt(), 0xFFFF6F61.toInt(), 0xFFFF9A3C.toInt(), 0xFF3FA9F5.toInt(), 0xFFB06CFF.toInt())

    init { restart() }

    override fun restart() {
        picture = host.prefs.plays(host.def.id) % Dots.pictures.size
        dots = Dots(Dots.pictures[picture].second)
        doneAt = 0L
        ask(str(R.string.ask_dots))
        if (host.demo) dots.points.take(dots.points.size - 2).forEach { dots.touch(it.x, it.y) }
    }

    override fun layoutGame() {
        val s = area.height()
        box.set(area.centerX() - s / 2, area.top, area.centerX() + s / 2, area.bottom)
    }

    override val animating get() = true

    private fun x(p: Float) = box.left + p * box.width()
    private fun y(p: Float) = box.top + p * box.height()

    override fun drawGame(c: Canvas) {
        val now = SystemClock.uptimeMillis()
        Ui.candy(c, box, Ui.CREAM, box.width() * 0.06f)
        val pts = dots.points
        val path = Path()
        for (i in 0 until dots.reached) { if (i == 0) path.moveTo(x(pts[i].x), y(pts[i].y)) else path.lineTo(x(pts[i].x), y(pts[i].y)) }
        if (dots.done) {
            path.close()
            val t = ((now - doneAt) / 500f).coerceAtMost(1f)
            paint.color = fills[picture % fills.size]; paint.alpha = (255 * t).toInt()
            c.drawPath(path, paint); paint.alpha = 255
            if (now - doneAt > 1200) { doneAt = Long.MAX_VALUE / 2; win() }
        }
        line.strokeWidth = box.width() * 0.018f
        c.drawPath(path, line)
        val r = box.width() * 0.035f
        pts.forEachIndexed { i, p ->
            val next = i == dots.reached && !dots.done
            val pulse = if (next) 1f + 0.25f * sin(now / 130f) else 1f
            paint.color = when { i < dots.reached -> 0xFF4CC38A.toInt(); next -> Ui.GOLD; else -> 0xFF3FA9F5.toInt() }
            c.drawCircle(x(p.x), y(p.y), r * pulse, paint)
            val lx = x(p.x) + (if (p.x < 0.5f) -r * 1.9f else r * 1.9f)
            Ui.label(c, "${i + 1}", lx, y(p.y), r * 1.6f, Ui.WHITE, Ui.INK)
        }
    }

    override fun touchGame(e: MotionEvent): Boolean {
        if (dots.done || (e.actionMasked != MotionEvent.ACTION_DOWN && e.actionMasked != MotionEvent.ACTION_MOVE)) return false
        if (dots.touch((e.x - box.left) / box.width(), (e.y - box.top) / box.height())) {
            host.say("${dots.reached}")
            if (dots.done) { doneAt = SystemClock.uptimeMillis(); host.sound.play(Sound.Fx.GOOD) } else host.sound.play(Sound.Fx.TAP)
            return true
        }
        return false
    }
}
