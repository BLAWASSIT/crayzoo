package com.crayzoo.coloring.kids.games

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.view.MotionEvent
import com.crayzoo.coloring.kids.R
import com.crayzoo.coloring.kids.Sound
import com.crayzoo.coloring.kids.Ui
import com.crayzoo.coloring.kids.art.Art
import kotlin.math.hypot

/** Drag the pieces of a picture back into place. 4 pieces first, then 6, then 9. */
class JigsawView(host: Host) : GameView(host) {
    private val pages = listOf("lion", "house", "rocket", "fish", "butterfly", "flower", "car", "cupcake")
    private var bitmap: Bitmap? = null
    private var cols = 2
    private var rows = 2
    private val board = RectF()
    private class Piece(val col: Int, val row: Int, var x: Float, var y: Float, var placed: Boolean)
    private val pieces = ArrayList<Piece>()
    private var drag: Piece? = null
    private var dx = 0f
    private var dy = 0f
    private val ghost = Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = 60 }
    private val border = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = Ui.WHITE }

    init { ask(str(R.string.ask_jigsaw)) }

    override fun restart() { setup(); invalidate() }

    override fun layoutGame() {
        val s = area.height()
        board.set(area.left + area.width() * 0.06f, area.top, area.left + area.width() * 0.06f + s, area.bottom)
        setup()
    }

    private fun setup() {
        if (board.width() <= 0f) return
        val level = host.prefs.level(host.def.id)
        cols = listOf(2, 3, 3)[level]; rows = listOf(2, 2, 3)[level]
        val size = board.width().toInt()
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(0xFFFFF8E7.toInt())
        Art.page(pages[host.prefs.plays(host.def.id) % pages.size]).draw(c, RectF(size * 0.05f, size * 0.05f, size * 0.95f, size * 0.95f))
        bitmap?.recycle()
        bitmap = bmp
        // Scatter the pieces on the right side.
        pieces.clear()
        val pw = board.width() / cols; val ph = board.height() / rows
        val tray = RectF(board.right + area.width() * 0.05f, area.top, area.right - pw, area.bottom - ph)
        for (r in 0 until rows) for (col in 0 until cols) {
            pieces += Piece(col, r, tray.left + rnd.nextFloat() * tray.width().coerceAtLeast(1f), tray.top + rnd.nextFloat() * tray.height().coerceAtLeast(1f), false)
        }
        pieces.shuffle(rnd)
    }

    override fun drawGame(c: Canvas) {
        val bmp = bitmap ?: return
        paint.color = 0x33FFFFFF
        c.drawRoundRect(board, board.width() * 0.03f, board.width() * 0.03f, paint)
        c.drawBitmap(bmp, null, board, ghost)
        val pw = board.width() / cols; val ph = board.height() / rows
        border.strokeWidth = pw * 0.02f
        for (r in 1 until rows) c.drawLine(board.left, board.top + r * ph, board.right, board.top + r * ph, border)
        for (col in 1 until cols) c.drawLine(board.left + col * pw, board.top, board.left + col * pw, board.bottom, border)
        val src = Rect()
        for (p in pieces.sortedBy { if (it === drag) 2 else if (it.placed) 0 else 1 }) {
            src.set((p.col * bmp.width / cols), (p.row * bmp.height / rows), ((p.col + 1) * bmp.width / cols), ((p.row + 1) * bmp.height / rows))
            val dst = RectF(p.x, p.y, p.x + pw, p.y + ph)
            if (!p.placed) {
                paint.color = 0x55000000
                c.drawRoundRect(dst.left + pw * 0.03f, dst.top + ph * 0.05f, dst.right + pw * 0.03f, dst.bottom + ph * 0.05f, pw * 0.06f, pw * 0.06f, paint)
            }
            c.drawBitmap(bmp, src, dst, null)
            border.strokeWidth = pw * 0.025f
            c.drawRect(dst, border)
        }
    }

    override fun touchGame(e: MotionEvent): Boolean {
        val pw = board.width() / cols; val ph = board.height() / rows
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                drag = pieces.lastOrNull { !it.placed && e.x in it.x..it.x + pw && e.y in it.y..it.y + ph }
                drag?.let { dx = e.x - it.x; dy = e.y - it.y; host.sound.play(Sound.Fx.TAP) }
                return drag != null
            }
            MotionEvent.ACTION_MOVE -> {
                val p = drag ?: return false
                p.x = e.x - dx; p.y = e.y - dy
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                val p = drag ?: return false
                drag = null
                val tx = board.left + p.col * pw; val ty = board.top + p.row * ph
                if (hypot(p.x - tx, p.y - ty) < pw * 0.35f) {
                    p.x = tx; p.y = ty; p.placed = true
                    host.sound.play(Sound.Fx.GOOD)
                    if (pieces.all { it.placed }) postDelayed({ win() }, 400)
                }
                return true
            }
        }
        return false
    }
}
