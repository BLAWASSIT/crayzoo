package com.crayzoo.coloring.kids

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.SystemClock
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.widget.OverScroller
import com.crayzoo.coloring.kids.art.Art
import com.crayzoo.coloring.kids.engine.ActivityDef
import com.crayzoo.coloring.kids.engine.Catalog
import com.crayzoo.coloring.kids.engine.Unlocks
import kotlin.math.abs
import kotlin.math.sin

/**
 * The home screen: a sideways-scrolling grid of big activity tiles (3 rows),
 * with Leo and the logo on top, and the gift and parents buttons.
 */
@SuppressLint("ViewConstructor")
class HomeView(context: Context, private val prefs: Prefs, private val listener: Listener) : View(context) {

    interface Listener {
        fun open(def: ActivityDef)
        fun lockedTap()
        fun parents()
        fun gift()
        fun giftAvailable(): Boolean
    }

    private val rows = 3
    private var tile = 0f
    private var gap = 0f
    private var gridTop = 0f
    private var scrollX = 0f
    private var maxScroll = 0f
    private val scroller = OverScroller(context)
    private var velocity: VelocityTracker? = null
    private var downX = 0f
    private var downY = 0f
    private var lastX = 0f
    private var dragging = false
    private var pressed = -1
    private var lockedAt = 0L
    private var lockedIndex = -1
    private val parentsBtn = RectF()
    private val giftBtn = RectF()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val cols get() = (Catalog.all.size + rows - 1) / rows

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val header = h * 0.2f
        gap = h * 0.025f
        tile = (h - header - gap * (rows + 1.5f)) / rows
        gridTop = header + gap * 0.5f
        maxScroll = (gap + cols * (tile + gap) - w).coerceAtLeast(0f)
        val b = header * 0.78f
        parentsBtn.set(w - b - gap, header * 0.11f, w - gap, header * 0.11f + b)
        giftBtn.set(parentsBtn.left - b * 1.15f - gap, header * 0.11f, parentsBtn.left - gap, header * 0.11f + b)
    }

    private fun tileRect(i: Int): RectF {
        val col = i / rows; val row = i % rows
        val x = gap * 2 + col * (tile + gap) - scrollX
        val y = gridTop + row * (tile + gap)
        return RectF(x, y, x + tile, y + tile)
    }

    override fun onDraw(c: Canvas) {
        if (scroller.computeScrollOffset()) { scrollX = scroller.currX.toFloat(); postInvalidateOnAnimation() }
        Ui.background(c, width.toFloat(), height.toFloat())
        val now = SystemClock.uptimeMillis()
        drawHeader(c, now)
        val open = Unlocks.openCount(prefs.completions, prefs.gifted)
        Catalog.all.forEachIndexed { i, d ->
            val r = tileRect(i)
            if (r.right < 0 || r.left > width) return@forEachIndexed
            if (i == lockedIndex && now - lockedAt < 500) r.offset(com.crayzoo.coloring.kids.games.GameView.wiggle((now - lockedAt) / 1000f, tile * 0.05f), 0f)
            val locked = i >= open
            val color = Ui.categoryColor(d.category)
            Ui.candy(c, r, if (locked) Ui.shade(color, 0.7f) else color, tile * 0.2f, pressed == i)
            val inner = RectF(r).apply { inset(tile * 0.05f, tile * 0.05f) }
            if (pressed == i) inner.offset(0f, tile * 0.04f)
            c.save()
            c.clipRect(inner)
            TileIcons.draw(c, d, inner)
            c.restore()
            if (locked) drawLock(c, r)
            else if (prefs.plays(d.id) > 0) {
                paint.color = Ui.shade(Ui.GOLD, 0.8f)
                c.drawPath(Ui.starPath(r.right - tile * 0.13f, r.top + tile * 0.15f, tile * 0.12f), paint)
                paint.color = Ui.GOLD
                c.drawPath(Ui.starPath(r.right - tile * 0.13f, r.top + tile * 0.13f, tile * 0.12f), paint)
            }
        }
        if (now - lockedAt < 500) postInvalidateOnAnimation()
        else postInvalidateDelayed(50)
    }

    private fun drawHeader(c: Canvas, now: Long) {
        val header = gridTop - gap * 0.5f
        val bob = sin(now / 400f) * header * 0.03f
        Art.lion.draw(c, RectF(gap, header * 0.06f + bob, gap + header * 0.92f, header * 0.98f + bob))
        val logo = context.getString(R.string.app_name)
        Ui.label(c, logo, gap + header * 0.95f + header * 1.25f, header * 0.52f, header * 0.5f, Ui.GOLD)
        if (listener.giftAvailable()) {
            Ui.candy(c, giftBtn, 0xFFFF6FB0.toInt(), giftBtn.height() * 0.3f)
            drawGift(c, giftBtn, now)
        }
        Ui.candy(c, parentsBtn, 0xFF5B3FD0.toInt(), parentsBtn.height() * 0.3f)
        drawLockIcon(c, parentsBtn.centerX(), parentsBtn.centerY(), parentsBtn.height() * 0.28f, Ui.WHITE)
    }

    private fun drawGift(c: Canvas, r: RectF, now: Long) {
        val s = r.height() * 0.5f
        val cx = r.centerX(); val cy = r.centerY() + s * 0.1f
        val wob = sin(now / 200f) * 4f
        c.save(); c.rotate(wob, cx, cy)
        paint.color = Ui.GOLD
        c.drawRoundRect(cx - s * 0.55f, cy - s * 0.25f, cx + s * 0.55f, cy + s * 0.5f, s * 0.1f, s * 0.1f, paint)
        paint.color = 0xFFFFE08A.toInt()
        c.drawRoundRect(cx - s * 0.62f, cy - s * 0.5f, cx + s * 0.62f, cy - s * 0.2f, s * 0.1f, s * 0.1f, paint)
        paint.color = 0xFFE63946.toInt()
        c.drawRect(cx - s * 0.1f, cy - s * 0.5f, cx + s * 0.1f, cy + s * 0.5f, paint)
        c.drawCircle(cx - s * 0.2f, cy - s * 0.6f, s * 0.16f, paint)
        c.drawCircle(cx + s * 0.2f, cy - s * 0.6f, s * 0.16f, paint)
        c.restore()
    }

    private fun drawLock(c: Canvas, r: RectF) {
        paint.color = 0x66000000
        c.drawRoundRect(r, tile * 0.2f, tile * 0.2f, paint)
        paint.color = Ui.WHITE
        c.drawCircle(r.centerX(), r.centerY(), tile * 0.2f, paint)
        drawLockIcon(c, r.centerX(), r.centerY(), tile * 0.12f, Ui.INK)
    }

    private fun drawLockIcon(c: Canvas, cx: Float, cy: Float, s: Float, color: Int) {
        paint.color = color
        c.drawRoundRect(cx - s, cy - s * 0.2f, cx + s, cy + s * 1.1f, s * 0.25f, s * 0.25f, paint)
        val st = Paint(paint).apply { style = Paint.Style.STROKE; strokeWidth = s * 0.32f }
        c.drawArc(cx - s * 0.62f, cy - s * 1.15f, cx + s * 0.62f, cy + s * 0.2f, 180f, 180f, false, st)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                scroller.forceFinished(true)
                velocity?.recycle(); velocity = VelocityTracker.obtain()
                downX = e.x; downY = e.y; lastX = e.x; dragging = false
                pressed = hitTile(e.x, e.y)
            }
            MotionEvent.ACTION_MOVE -> {
                if (!dragging && abs(e.x - downX) > tile * 0.08f) { dragging = true; pressed = -1 }
                if (dragging) scrollX = (scrollX - (e.x - lastX)).coerceIn(0f, maxScroll)
                lastX = e.x
            }
            MotionEvent.ACTION_UP -> {
                velocity?.let { v ->
                    v.addMovement(e); v.computeCurrentVelocity(1000)
                    if (dragging) scroller.fling(scrollX.toInt(), 0, -v.xVelocity.toInt(), 0, 0, maxScroll.toInt(), 0, 0)
                }
                if (!dragging) tap(e.x, e.y)
                pressed = -1
            }
            MotionEvent.ACTION_CANCEL -> { pressed = -1; dragging = false }
        }
        velocity?.addMovement(e)
        invalidate()
        return true
    }

    private fun hitTile(x: Float, y: Float): Int = Catalog.all.indices.firstOrNull { tileRect(it).contains(x, y) } ?: -1

    private fun tap(x: Float, y: Float) {
        if (parentsBtn.contains(x, y)) { listener.parents(); return }
        if (giftBtn.contains(x, y) && listener.giftAvailable()) { listener.gift(); return }
        val i = hitTile(x, y)
        if (i < 0) return
        if (Unlocks.isOpen(i, prefs.completions, prefs.gifted)) listener.open(Catalog.all[i])
        else { lockedIndex = i; lockedAt = SystemClock.uptimeMillis(); listener.lockedTap() }
    }
}
