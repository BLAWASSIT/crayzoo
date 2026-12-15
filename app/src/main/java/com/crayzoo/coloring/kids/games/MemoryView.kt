package com.crayzoo.coloring.kids.games

import android.graphics.Canvas
import android.graphics.RectF
import android.os.SystemClock
import android.view.MotionEvent
import com.crayzoo.coloring.kids.R
import com.crayzoo.coloring.kids.Sound
import com.crayzoo.coloring.kids.Ui
import com.crayzoo.coloring.kids.art.Art
import com.crayzoo.coloring.kids.engine.Memory

/** Find the pairs: 4 pairs to start, then 6. */
class MemoryView(host: Host) : GameView(host) {
    private lateinit var game: Memory
    private val cards = ArrayList<RectF>()
    private var missA = -1
    private var missB = -1
    private var missAt = 0L
    private val flipAt = HashMap<Int, Long>()

    init { restart() }

    override fun restart() {
        val pairs = if (host.prefs.level(host.def.id) == 0) 4 else 6
        game = Memory(pairs, rnd)
        missA = -1; missB = -1; flipAt.clear()
        layoutGame()
        ask(str(R.string.ask_memory))
    }

    override fun layoutGame() {
        if (!::game.isInitialized || area.width() <= 0f) return
        val n = game.cards.size
        val cols = n / 2; val rows = 2
        val gap = area.height() * 0.04f
        val ch = (area.height() - gap) / rows
        val cw = minOf(ch * 0.8f, (area.width() - gap * (cols - 1)) / cols)
        val total = cw * cols + gap * (cols - 1)
        cards.clear()
        for (i in 0 until n) {
            val col = i % cols; val row = i / cols
            val x = area.centerX() - total / 2 + col * (cw + gap)
            val y = area.top + row * (ch + gap)
            cards += RectF(x, y, x + cw, y + ch - gap * 0.3f)
        }
    }

    override val animating get() = true

    override fun drawGame(c: Canvas) {
        val now = SystemClock.uptimeMillis()
        if (missA >= 0 && now - missAt > 900) { missA = -1; missB = -1 }
        for (i in cards.indices) {
            val r = cards[i]
            val up = game.faceUp(i) || i == missA || i == missB
            // Flip animation: squash horizontally, then grow back.
            val t = ((now - (flipAt[i] ?: 0L)) / 220f).coerceIn(0f, 1f)
            val sx = if (t < 1f) kotlin.math.abs(1f - 2f * t) else 1f
            val showFront = if (t < 0.5f) !up else up
            c.save(); c.scale(sx.coerceAtLeast(0.02f), 1f, r.centerX(), r.centerY())
            if (showFront) {
                Ui.candy(c, r, if (game.matched[i]) 0xFFCFF5DF.toInt() else Ui.CREAM, r.width() * 0.14f)
                Art.of(game.cards[i]).draw(c, RectF(r).apply { inset(r.width() * 0.12f, r.height() * 0.15f) })
            } else {
                Ui.candy(c, r, Ui.categoryColor(host.def.category), r.width() * 0.14f)
                paint.color = 0x55FFFFFF
                c.drawPath(Ui.starPath(r.centerX(), r.centerY(), r.width() * 0.28f), paint)
            }
            c.restore()
        }
    }

    override fun touchGame(e: MotionEvent): Boolean {
        if (e.actionMasked != MotionEvent.ACTION_DOWN || missA >= 0) return false
        val i = cards.indexOfFirst { it.contains(e.x, e.y) }
        if (i < 0) return false
        val first = game.first
        when (game.flip(i)) {
            Memory.Result.FIRST -> { flipAt[i] = SystemClock.uptimeMillis(); host.sound.play(Sound.Fx.FLIP) }
            Memory.Result.MATCH -> {
                flipAt[i] = SystemClock.uptimeMillis(); host.sound.play(Sound.Fx.GOOD)
                host.say(game.cards[i].name(host.lang))
                if (game.done) postDelayed({ win() }, 600)
            }
            Memory.Result.MISS -> {
                flipAt[i] = SystemClock.uptimeMillis()
                missA = first ?: -1; missB = i; missAt = SystemClock.uptimeMillis()
                host.sound.play(Sound.Fx.FLIP)
            }
            Memory.Result.IGNORED -> return false
        }
        return true
    }
}
