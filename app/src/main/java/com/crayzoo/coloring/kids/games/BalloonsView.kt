package com.crayzoo.coloring.kids.games

import android.graphics.Canvas
import android.graphics.RectF
import android.os.SystemClock
import android.view.MotionEvent
import com.crayzoo.coloring.kids.R
import com.crayzoo.coloring.kids.Sound
import com.crayzoo.coloring.kids.Ui
import com.crayzoo.coloring.kids.engine.KidColor
import kotlin.math.sin

/** Balloons float up; pop the ones asked for (a color, or a number). */
class BalloonsView(host: Host) : GameView(host) {
    private val numbers = host.def.variant == "numbers"
    private class Balloon(var x: Float, var y: Float, val color: KidColor, val number: Int, val speed: Float, val phase: Float) {
        var poppedAt = 0L
    }

    private val balloons = ArrayList<Balloon>()
    private var target: KidColor = KidColor.RED
    private var targetNumber = 1
    private var popped = 0
    private val goal = 8
    private var lastFrame = 0L
    private var lastSpawn = 0L

    init { restart() }

    override fun restart() {
        balloons.clear(); popped = 0
        newTarget()
    }

    private fun newTarget() {
        if (numbers) {
            targetNumber = rnd.nextInt(1, 11)
            ask(str(R.string.ask_pop_number, targetNumber.toString()))
        } else {
            target = KidColor.entries.random(rnd)
            ask(str(R.string.ask_pop_color, target.name(host.lang).lowercase()))
        }
    }

    override val animating get() = true

    private val size get() = area.height() * 0.36f

    private fun spawn() {
        // At least one in three balloons is a right answer, so the child never waits long.
        val right = rnd.nextInt(3) == 0
        val color = if (!numbers && right) target else KidColor.entries.random(rnd)
        val number = if (numbers && right) targetNumber else rnd.nextInt(1, 11)
        val x = area.left + size / 2 + rnd.nextFloat() * (area.width() - size)
        balloons += Balloon(x, height + size, color, number, 0.10f + rnd.nextFloat() * 0.07f, rnd.nextFloat() * 6f)
    }

    override fun drawGame(c: Canvas) {
        val now = SystemClock.uptimeMillis()
        val dt = if (lastFrame == 0L) 0f else ((now - lastFrame) / 1000f).coerceAtMost(0.05f)
        lastFrame = now
        if (!celebrating && now - lastSpawn > 750) { spawn(); lastSpawn = now }
        val it = balloons.iterator()
        while (it.hasNext()) {
            val b = it.next()
            if (b.poppedAt != 0L) {
                val t = (now - b.poppedAt) / 250f
                if (t >= 1f) { it.remove(); continue }
                // A burst of little stars.
                paint.color = Ui.kid(b.color)
                for (k in 0 until 8) {
                    val a = k * Math.PI / 4
                    c.drawPath(Ui.starPath(b.x + Math.cos(a).toFloat() * size * 0.5f * t, b.y - size * 0.2f + Math.sin(a).toFloat() * size * 0.5f * t, size * 0.08f * (1 - t)), paint)
                }
                continue
            }
            b.y -= b.speed * height * dt
            if (b.y < -size) { it.remove(); continue }
            val x = b.x + sin(now / 600f + b.phase) * size * 0.08f
            val r = RectF(x - size * 0.4f, b.y - size * 0.6f, x + size * 0.4f, b.y + size * 0.6f)
            Visuals.balloon(c, Ui.kid(b.color), r)
            if (numbers) Ui.label(c, "${b.number}", r.centerX(), r.top + r.height() * 0.36f, size * 0.36f)
        }
        // Progress: a row of little balloons at the bottom.
        val pr = size * 0.18f
        for (i in 0 until goal) {
            val cx = area.centerX() + (i - (goal - 1) / 2f) * pr * 2.6f
            paint.color = if (i < popped) Ui.GOLD else 0x44FFFFFF
            c.drawPath(Ui.starPath(cx, area.bottom - pr, pr), paint)
        }
    }

    override fun touchGame(e: MotionEvent): Boolean {
        if (e.actionMasked != MotionEvent.ACTION_DOWN) return false
        val now = SystemClock.uptimeMillis()
        for (b in balloons.asReversed()) {
            if (b.poppedAt != 0L) continue
            val x = b.x + sin(now / 600f + b.phase) * size * 0.08f
            if (kotlin.math.abs(e.x - x) < size * 0.45f && e.y > b.y - size * 0.6f && e.y < b.y + size * 0.2f) {
                val right = if (numbers) b.number == targetNumber else b.color == target
                if (right) {
                    b.poppedAt = now
                    host.sound.play(Sound.Fx.POP)
                    popped++
                    if (popped >= goal) win() else if (numbers) newTarget()
                } else host.sound.play(Sound.Fx.OOPS)
                return true
            }
        }
        return false
    }
}
