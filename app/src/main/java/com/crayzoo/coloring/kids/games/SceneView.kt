package com.crayzoo.coloring.kids.games

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.RectF
import android.graphics.Shader
import android.os.SystemClock
import android.view.MotionEvent
import com.crayzoo.coloring.kids.Sound
import com.crayzoo.coloring.kids.Ui
import com.crayzoo.coloring.kids.art.Art
import com.crayzoo.coloring.kids.art.Pic
import kotlin.math.sin

/** Pretend play: drag stickers from the tray onto a scene (aquarium, cake, dress-up). */
class SceneView(host: Host) : GameView(host) {
    private val variant = host.def.variant
    private val stickers: List<Pic> = when (variant) {
        "aquarium" -> listOf(Art.fish(), Art.fish(0xFF4CC9F0, 0xFF90E0EF, 0xFFFFFFFF), Art.fish(0xFFFF70A6, 0xFFFFAFCC, 0xFFFFE5EC), Art.starfish, Art.seaweed, Art.bubble, Art.rock)
        "cake" -> listOf(Art.candle, Art.cherry, Art.heart, Art.star, Art.flower, Art.crown)
        else -> listOf(Art.hat(), Art.hat(0xFFEF476F), Art.crown, Art.glasses, Art.bow, Art.flower, Art.star)
    }
    private class Placed(val pic: Pic, var x: Float, var y: Float, val size: Float, val bornAt: Long)
    private val placed = ArrayList<Placed>()
    private val tray = ArrayList<RectF>()
    private val stage = RectF()
    private val done = RectF()
    private val clear = RectF()
    private var drag: Placed? = null
    private var dx = 0f
    private var dy = 0f

    init { prompt = "★ ★ ★" }

    override fun restart() { placed.clear(); invalidate() }

    override fun layoutGame() {
        val trayH = area.height() * 0.24f
        stage.set(area.left + area.height() * 0.24f, area.top, area.right, area.bottom - trayH - area.height() * 0.03f)
        tray.clear()
        val n = stickers.size
        val w = minOf(trayH, (area.right - stage.left) / n)
        val x0 = stage.centerX() - w * n / 2
        for (i in 0 until n) tray += RectF(x0 + i * w + w * 0.06f, area.bottom - trayH, x0 + (i + 1) * w - w * 0.06f, area.bottom - trayH + w * 0.88f)
        val d = area.height() * 0.2f
        done.set(area.left, area.bottom - d, area.left + d, area.bottom)
        clear.set(area.left, area.bottom - d * 2.25f, area.left + d, area.bottom - d * 1.25f)
        if (host.demo && placed.isEmpty()) {
            val size = stage.height() * (if (variant == "dressup") 0.3f else 0.34f)
            val spots = when (variant) {
                "dressup" -> listOf(2 to (.5f to .18f), 3 to (.5f to .33f), 4 to (.5f to .62f))
                "cake" -> listOf(0 to (.38f to .14f), 0 to (.62f to .14f), 1 to (.5f to .32f), 2 to (.3f to .68f), 4 to (.7f to .68f))
                else -> listOf(0 to (.25f to .35f), 1 to (.62f to .5f), 2 to (.4f to .7f), 3 to (.85f to .82f), 4 to (.1f to .7f), 5 to (.75f to .2f), 6 to (.55f to .86f))
            }
            for ((i, xy) in spots) placed += Placed(stickers[i], stage.left + xy.first * stage.width(), stage.top + xy.second * stage.height(), size, 0L)
        }
    }

    override val animating get() = variant == "aquarium" || placed.any { SystemClock.uptimeMillis() - it.bornAt < 400 }

    override fun drawGame(c: Canvas) {
        drawStage(c)
        val now = SystemClock.uptimeMillis()
        c.save(); c.clipRect(stage)
        for (p in placed) {
            val pop = easeOutBack(((now - p.bornAt) / 300f).coerceIn(0f, 1f))
            val bob = if (variant == "aquarium") sin(now / 500f + p.x) * p.size * 0.04f else 0f
            val s = p.size * pop
            p.pic.draw(c, RectF(p.x - s / 2, p.y - s / 2 + bob, p.x + s / 2, p.y + s / 2 + bob))
        }
        c.restore()
        for (i in tray.indices) {
            Ui.candy(c, tray[i], Ui.CREAM, tray[i].width() * 0.2f)
            stickers[i].draw(c, RectF(tray[i]).apply { inset(tray[i].width() * 0.14f, tray[i].height() * 0.14f) })
        }
        Buttons.done(c, done)
        Buttons.clear(c, clear)
    }

    private fun drawStage(c: Canvas) {
        val r = stage.width() * 0.03f
        when (variant) {
            "aquarium" -> {
                paint.shader = LinearGradient(0f, stage.top, 0f, stage.bottom, 0xFF7FD8FF.toInt(), 0xFF1F7FD6.toInt(), Shader.TileMode.CLAMP)
                c.drawRoundRect(stage, r, r, paint); paint.shader = null
                paint.color = 0xFFF6D98B.toInt()
                c.drawRoundRect(RectF(stage.left, stage.bottom - stage.height() * 0.14f, stage.right, stage.bottom), r, r, paint)
                paint.color = 0x55FFFFFF
                val t = SystemClock.uptimeMillis() / 1000f
                for (k in 0 until 10) {
                    val x = stage.left + stage.width() * ((k * 0.137f + 0.05f) % 1f)
                    val y = stage.bottom - ((t * 0.12f + k * 0.21f) % 1f) * stage.height()
                    c.drawCircle(x, y, stage.height() * 0.012f * (1 + k % 3), paint)
                }
            }
            "cake" -> {
                paint.color = 0xFFFFE3EE.toInt(); c.drawRoundRect(stage, r, r, paint)
                paint.color = 0xFFE0E0E0.toInt()
                c.drawOval(RectF(stage.centerX() - stage.height() * 0.75f, stage.bottom - stage.height() * 0.2f, stage.centerX() + stage.height() * 0.75f, stage.bottom - stage.height() * 0.02f), paint)
                val h = stage.height()
                Ui.candy(c, RectF(stage.centerX() - h * 0.6f, stage.top + h * 0.5f, stage.centerX() + h * 0.6f, stage.bottom - h * 0.1f), 0xFFFF8FB8.toInt(), h * 0.08f)
                Ui.candy(c, RectF(stage.centerX() - h * 0.42f, stage.top + h * 0.22f, stage.centerX() + h * 0.42f, stage.top + h * 0.53f), 0xFFFFF1C9.toInt(), h * 0.08f)
            }
            else -> {
                paint.color = 0xFFFFE8A3.toInt(); c.drawRoundRect(stage, r, r, paint)
                paint.color = 0xFFFFC93C.toInt()
                c.drawRect(stage.left, stage.bottom - stage.height() * 0.12f, stage.right, stage.bottom, paint)
                val h = stage.height() * 0.95f
                Art.bear.draw(c, RectF(stage.centerX() - h / 2, stage.bottom - h, stage.centerX() + h / 2, stage.bottom))
            }
        }
    }

    override fun touchGame(e: MotionEvent): Boolean {
        val now = SystemClock.uptimeMillis()
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (done.contains(e.x, e.y)) { if (placed.size >= 3) win() else host.sound.play(Sound.Fx.OOPS); return true }
                if (clear.contains(e.x, e.y)) { placed.clear(); host.sound.play(Sound.Fx.PAINT); return true }
                val t = tray.indexOfFirst { it.contains(e.x, e.y) }
                if (t >= 0) {
                    val size = stage.height() * (if (variant == "dressup") 0.3f else 0.34f)
                    val p = Placed(stickers[t], e.x, e.y - size * 0.6f, size, now)
                    placed += p; drag = p; dx = 0f; dy = -size * 0.6f
                    host.sound.play(Sound.Fx.POP)
                    return true
                }
                drag = placed.lastOrNull { kotlin.math.abs(it.x - e.x) < it.size / 2 && kotlin.math.abs(it.y - e.y) < it.size / 2 }
                drag?.let { dx = it.x - e.x; dy = it.y - e.y; placed.remove(it); placed += it }
                return drag != null
            }
            MotionEvent.ACTION_MOVE -> {
                val p = drag ?: return false
                p.x = e.x + dx; p.y = e.y + dy
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                val p = drag ?: return false
                drag = null
                // Dropped outside the scene: the sticker goes away.
                if (!stage.contains(p.x, p.y)) { placed.remove(p); host.sound.play(Sound.Fx.FLIP) }
                return true
            }
        }
        return false
    }
}
