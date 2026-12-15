package com.crayzoo.coloring.kids.games

import android.graphics.Canvas
import android.graphics.RectF
import android.os.SystemClock
import android.view.MotionEvent
import com.crayzoo.coloring.kids.Ui
import com.crayzoo.coloring.kids.art.Art
import com.crayzoo.coloring.kids.engine.Lang
import kotlin.math.sin

/** Piano, xylophone and drums. Each tap plays a note; after a little song, the stars come. */
class MusicView(host: Host) : GameView(host) {
    private val kind = host.def.id // piano, xylophone, drums
    private val keys = ArrayList<RectF>()
    private val hitAt = HashMap<Int, Long>()
    private var notes = 0
    private val goal = 24
    private val rainbow = intArrayOf(
        0xFFF44336.toInt(), 0xFFFF9800.toInt(), 0xFFFFD600.toInt(), 0xFF4CAF50.toInt(),
        0xFF00BCD4.toInt(), 0xFF2196F3.toInt(), 0xFF9C27B0.toInt(), 0xFFFF6FB0.toInt(),
    )
    private val names = if (host.lang == Lang.FR) listOf("Do", "Ré", "Mi", "Fa", "Sol", "La", "Si", "Do") else listOf("C", "D", "E", "F", "G", "A", "B", "C")

    init { prompt = "♪ ♫ ♪" }

    override fun restart() { notes = 0; invalidate() }

    override fun layoutGame() {
        keys.clear()
        val stage = RectF(area.left + area.width() * 0.2f, area.top, area.right, area.bottom)
        when (kind) {
            "drums" -> {
                val cols = 3; val rows = 2
                val cw = stage.width() / cols; val ch = stage.height() / rows
                for (i in 0 until 6) {
                    val cx = stage.left + cw * (i % cols + 0.5f); val cy = stage.top + ch * (i / cols + 0.5f)
                    val r = minOf(cw, ch) * 0.44f
                    keys += RectF(cx - r, cy - r, cx + r, cy + r)
                }
            }
            "xylophone" -> {
                val bw = stage.width() / 8
                for (i in 0 until 8) {
                    val h = stage.height() * (0.95f - i * 0.055f)
                    keys += RectF(stage.left + i * bw + bw * 0.08f, stage.centerY() - h / 2, stage.left + (i + 1) * bw - bw * 0.08f, stage.centerY() + h / 2)
                }
            }
            else -> {
                val kw = stage.width() / 8
                for (i in 0 until 8) keys += RectF(stage.left + i * kw + kw * 0.04f, stage.top + stage.height() * 0.1f, stage.left + (i + 1) * kw - kw * 0.04f, stage.bottom)
            }
        }
    }

    override val animating get() = true

    override fun drawGame(c: Canvas) {
        val now = SystemClock.uptimeMillis()
        // Leo dances on the left while music plays.
        val last = hitAt.values.maxOrNull() ?: 0L
        val dance = if (now - last < 400) sin(now / 70f) * 0.06f else 0f
        val ls = area.width() * 0.18f
        val lr = RectF(area.left, area.centerY() - ls / 2, area.left + ls, area.centerY() + ls / 2)
        c.save(); c.rotate(dance * 180 / Math.PI.toFloat(), lr.centerX(), lr.bottom)
        Art.lion.draw(c, lr)
        c.restore()
        keys.forEachIndexed { i, r ->
            val t = ((now - (hitAt[i] ?: 0L)) / 250f).coerceIn(0f, 1f)
            val press = 1f - t
            val color = rainbow[i % rainbow.size]
            when (kind) {
                "drums" -> {
                    val rr = RectF(r).apply { inset(r.width() * 0.04f * press, r.height() * 0.04f * press) }
                    paint.color = Ui.shade(color, 0.6f); c.drawOval(rr.left, rr.top + rr.height() * 0.08f, rr.right, rr.bottom + rr.height() * 0.06f, paint)
                    paint.color = color; c.drawOval(rr, paint)
                    paint.color = Ui.lighten(color, 0.6f); c.drawOval(RectF(rr).apply { inset(rr.width() * 0.12f, rr.height() * 0.12f) }, paint)
                    paint.color = color; paint.alpha = 140; c.drawCircle(rr.centerX(), rr.centerY(), rr.width() * 0.12f, paint); paint.alpha = 255
                }
                "xylophone" -> {
                    Ui.candy(c, RectF(r).apply { offset(0f, r.height() * 0.03f * press) }, color, r.width() * 0.3f, press > 0.5f)
                    paint.color = 0xFFDDDDDD.toInt()
                    c.drawCircle(r.centerX(), r.top + r.width() * 0.4f, r.width() * 0.1f, paint)
                    c.drawCircle(r.centerX(), r.bottom - r.width() * 0.4f, r.width() * 0.1f, paint)
                    Ui.label(c, names[i], r.centerX(), r.centerY(), r.width() * 0.34f)
                }
                else -> {
                    Ui.candy(c, r, if (press > 0.3f) Ui.lighten(color, 0.4f) else Ui.WHITE, r.width() * 0.2f, press > 0.3f)
                    paint.color = color
                    c.drawCircle(r.centerX(), r.bottom - r.width() * 0.6f, r.width() * 0.3f, paint)
                    Ui.label(c, names[i], r.centerX(), r.bottom - r.width() * 0.6f, r.width() * 0.3f)
                }
            }
            // Musical notes float up from a played key.
            if (t < 1f) Ui.label(c, "♪", r.centerX() + r.width() * 0.2f, r.top - r.height() * 0.15f * t, r.width() * 0.35f, color, Ui.WHITE)
        }
        if (kind == "piano") {
            // Black keys, just for looks.
            paint.color = Ui.INK
            for (i in listOf(0, 1, 3, 4, 5)) {
                val a = keys[i]; val b = keys[i + 1]
                val w = a.width() * 0.5f
                c.drawRoundRect(a.right - w / 2 + (b.left - a.right) / 2, a.top, a.right + w / 2 + (b.left - a.right) / 2, a.top + a.height() * 0.45f, w * 0.2f, w * 0.2f, paint)
            }
        }
    }

    override fun touchGame(e: MotionEvent): Boolean {
        val action = e.actionMasked
        if (action != MotionEvent.ACTION_DOWN && action != MotionEvent.ACTION_POINTER_DOWN) return false
        val idx = e.actionIndex
        val x = e.getX(idx); val y = e.getY(idx)
        val i = keys.indexOfFirst { if (kind == "drums") kotlin.math.hypot(it.centerX() - x, it.centerY() - y) < it.width() / 2 else it.contains(x, y) }
        if (i < 0) return false
        hitAt[i] = SystemClock.uptimeMillis()
        when (kind) {
            "drums" -> host.sound.drum(i)
            "xylophone" -> host.sound.xylo(i)
            else -> host.sound.piano(i)
        }
        notes++
        if (notes == goal) postDelayed({ win() }, 500)
        return true
    }
}
