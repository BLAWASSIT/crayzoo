package com.crayzoo.coloring.kids.games

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import com.crayzoo.coloring.kids.R
import com.crayzoo.coloring.kids.Sound
import com.crayzoo.coloring.kids.Ui
import com.crayzoo.coloring.kids.engine.PixelBoard
import com.crayzoo.coloring.kids.engine.PixelPictures

/** Pixel art by numbers: each square shows the crayon number it needs. */
class PixelArtView(host: Host) : GameView(host) {
    private lateinit var board: PixelBoard
    private lateinit var crayons: Crayons
    private val grid = RectF()
    private var cell = 0f
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = 0x22000000 }

    init { restart() }

    override fun restart() {
        val pic = PixelPictures.all[host.prefs.plays(host.def.id) % PixelPictures.all.size]
        board = PixelBoard(pic)
        crayons = Crayons(pic.palette.map { Ui.kid(it) }.toIntArray(), numbers = true)
        layoutGame()
        ask(str(R.string.ask_pixel))
        if (host.demo) for (y in 0 until pic.rows.size) for (x in 0 until pic.cols) if (y < 6) board.paint(x, y, pic.cell(x, y))
    }

    override fun layoutGame() {
        if (!::board.isInitialized || area.width() <= 0f) return
        val s = area.height()
        cell = s / board.picture.rows.size
        val left = area.centerX() - s / 2 - s * 0.12f
        grid.set(left, area.top, left + cell * board.picture.cols, area.top + s)
        crayons.layout(RectF(grid.right + s * 0.08f, area.top, grid.right + s * 0.34f, area.top + s * 0.2f * crayons.colors.size), 1)
    }

    override fun drawGame(c: Canvas) {
        paint.color = Ui.WHITE
        c.drawRoundRect(RectF(grid).apply { inset(-cell * 0.2f, -cell * 0.2f) }, cell * 0.3f, cell * 0.3f, paint)
        val p = board.picture
        line.strokeWidth = cell * 0.04f
        for (y in 0 until p.rows.size) for (x in 0 until p.cols) {
            val want = p.cell(x, y)
            val r = RectF(grid.left + x * cell, grid.top + y * cell, grid.left + (x + 1) * cell, grid.top + (y + 1) * cell)
            if (want == 0) continue
            if (board.isFilled(x, y)) {
                paint.color = Ui.kid(p.palette[want - 1]); c.drawRect(r, paint)
            } else {
                paint.color = 0xFFF1EEF7.toInt(); c.drawRect(r, paint)
                Ui.label(c, "$want", r.centerX(), r.centerY(), cell * 0.5f, Ui.INK, Ui.WHITE)
            }
            c.drawRect(r, line)
        }
        crayons.draw(c)
    }

    override fun touchGame(e: MotionEvent): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_DOWN) {
            val k = crayons.hit(e.x, e.y)
            if (k >= 0) { crayons.selected = k; host.sound.play(Sound.Fx.TAP); return true }
        }
        if (e.actionMasked != MotionEvent.ACTION_DOWN && e.actionMasked != MotionEvent.ACTION_MOVE) return false
        val x = ((e.x - grid.left) / cell).toInt(); val y = ((e.y - grid.top) / cell).toInt()
        if (e.x < grid.left || e.y < grid.top || x >= board.picture.cols || y >= board.picture.rows.size) return false
        if (board.paint(x, y, crayons.selected + 1)) {
            host.sound.play(Sound.Fx.PAINT)
            if (board.done) postDelayed({ win() }, 400)
            return true
        }
        if (e.actionMasked == MotionEvent.ACTION_DOWN && board.picture.cell(x, y) != 0 && !board.isFilled(x, y)) host.sound.play(Sound.Fx.OOPS)
        return false
    }
}
