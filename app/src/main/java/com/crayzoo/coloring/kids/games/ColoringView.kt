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
import com.crayzoo.coloring.kids.art.Art
import com.crayzoo.coloring.kids.art.Pic
import kotlin.random.Random

/**
 * Coloring pages: pick a crayon, tap an area to fill it. In [byNumber] mode each area
 * shows the number of the crayon it needs, and only that crayon fills it.
 */
class ColoringView(host: Host, private val byNumber: Boolean) : GameView(host) {
    private val variant = host.def.variant
    private val pic: Pic = Art.page(variant)
    private val numberColors: IntArray = pic.parts.map { it.color }.distinct().toIntArray()
    private val crayons = if (byNumber) Crayons(numberColors, numbers = true) else Crayons(Crayons.BOX)
    private var colors = IntArray(pic.parts.size) { PAPER }
    private val page = RectF()
    private val done = RectF()
    private var wrongAt = 0L
    private var wrongPart = -1
    private val sparkle = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glitterSeeds = Random(7).let { r -> List(60) { floatArrayOf(r.nextFloat() * 100, r.nextFloat() * 100, 0.6f + r.nextFloat()) } }

    init {
        if (!byNumber) host.prefs.pageColors(variant)?.takeIf { it.size == colors.size }?.let { colors = it }
        ask(str(if (byNumber) R.string.ask_pixel else R.string.ask_color))
        if (host.demo) colors = IntArray(pic.parts.size) { i -> if (i % 4 == 3 && i > 2) PAPER else pic.parts[i].color }
    }

    override fun restart() {
        colors = IntArray(pic.parts.size) { PAPER }
        if (!byNumber) host.prefs.savePageColors(variant, null)
        invalidate()
    }

    override fun layoutGame() {
        val side = area.height()
        val paletteW = side * (if (byNumber) 0.22f else 0.36f)
        val left = area.left + (area.width() - side - paletteW) / 2 + side * 0.12f
        page.set(left, area.top, left + side, area.bottom)
        crayons.layout(RectF(page.right + side * 0.04f, area.top, page.right + side * 0.04f + paletteW, area.bottom), if (byNumber) 1 else 2)
        val d = side * 0.2f
        done.set(area.left, area.bottom - d, area.left + d, area.bottom)
    }

    override val animating get() = SystemClock.uptimeMillis() - wrongAt < 500 || colors.contains(Crayons.GLITTER)

    override fun drawGame(c: Canvas) {
        // White paper under the page.
        paint.color = Ui.WHITE
        paint.shader = null
        c.drawRoundRect(page, page.width() * 0.06f, page.width() * 0.06f, paint)
        val shake = if (wrongPart >= 0) wiggle((SystemClock.uptimeMillis() - wrongAt) / 1000f, page.width() * 0.012f) else 0f
        c.save(); c.translate(shake, 0f)
        val drawColors = IntArray(colors.size) { if (colors[it] == Crayons.GLITTER) Ui.GOLD else colors[it] }
        val t = SystemClock.uptimeMillis() / 1000f
        val inset = RectF(page).apply { inset(page.width() * 0.04f, page.height() * 0.04f) }
        pic.draw(c, inset, drawColors) { cv, i, path -> if (colors[i] == Crayons.GLITTER) glitter(cv, path, t) }
        if (byNumber) drawNumbers(c, inset)
        c.restore()
        crayons.draw(c)
        Ui.candy(c, done, 0xFF4CC38A.toInt(), done.height() * 0.3f)
        drawCheck(c, done)
    }

    private fun glitter(c: Canvas, path: Path, t: Float) {
        c.save(); c.clipPath(path)
        for (s in glitterSeeds) {
            val a = ((kotlin.math.sin(t * 3 * s[2] + s[0]) + 1) / 2 * 255).toInt()
            sparkle.color = Ui.WHITE; sparkle.alpha = a
            c.drawPath(Ui.starPath(s[0], s[1], 2.2f * s[2]), sparkle)
        }
        c.restore()
    }

    private fun drawNumbers(c: Canvas, dst: RectF) {
        val s = minOf(dst.width(), dst.height()) / 100f
        val ox = dst.centerX() - 50f * s; val oy = dst.centerY() - 50f * s
        val b = RectF()
        pic.parts.forEachIndexed { i, p ->
            if (colors[i] != PAPER) return@forEachIndexed
            p.path.computeBounds(b, true)
            if (b.width() < 5f || b.height() < 5f) return@forEachIndexed
            val n = numberColors.indexOf(p.color) + 1
            val size = (minOf(b.width(), b.height()) * 0.5f).coerceIn(4f, 11f) * s
            Ui.label(c, "$n", ox + b.centerX() * s, oy + b.centerY() * s, size, Ui.INK, Ui.WHITE)
        }
    }

    private fun drawCheck(c: Canvas, r: RectF) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Ui.WHITE; style = Paint.Style.STROKE; strokeWidth = r.width() * 0.12f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
        c.drawPath(Path().apply {
            moveTo(r.left + r.width() * 0.27f, r.top + r.height() * 0.5f)
            lineTo(r.left + r.width() * 0.44f, r.top + r.height() * 0.66f)
            lineTo(r.left + r.width() * 0.74f, r.top + r.height() * 0.34f)
        }, p)
    }

    override fun touchGame(e: MotionEvent): Boolean {
        if (e.actionMasked != MotionEvent.ACTION_DOWN) return false
        val k = crayons.hit(e.x, e.y)
        if (k >= 0) { crayons.selected = k; host.sound.play(Sound.Fx.TAP); return true }
        if (done.contains(e.x, e.y)) {
            if (colors.count { it != PAPER } >= minOf(3, colors.size) || byNumber && colors.none { it == PAPER }) win()
            else host.sound.play(Sound.Fx.OOPS)
            return true
        }
        val inset = RectF(page).apply { inset(page.width() * 0.04f, page.height() * 0.04f) }
        val part = pic.hit(inset, e.x, e.y)
        if (part < 0) return false
        val chosen = crayons.colors[crayons.selected]
        if (byNumber) {
            if (colors[part] != PAPER) return false
            if (pic.parts[part].color != chosen) { wrongAt = SystemClock.uptimeMillis(); wrongPart = part; host.sound.play(Sound.Fx.OOPS); return true }
            colors[part] = chosen
            host.sound.play(Sound.Fx.PAINT)
            if (colors.none { it == PAPER }) win()
        } else {
            colors[part] = if (chosen == Crayons.ERASER) PAPER else chosen
            host.sound.play(Sound.Fx.PAINT)
            host.prefs.savePageColors(variant, colors)
        }
        return true
    }

    companion object {
        /** Unpainted paper: looks white but is not the white crayon. */
        const val PAPER = 0xFFFEFEFE.toInt()
    }
}
