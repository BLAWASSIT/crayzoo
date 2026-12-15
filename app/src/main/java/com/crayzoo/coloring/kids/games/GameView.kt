package com.crayzoo.coloring.kids.games

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import com.crayzoo.coloring.kids.Prefs
import com.crayzoo.coloring.kids.R
import com.crayzoo.coloring.kids.Sound
import com.crayzoo.coloring.kids.Ui
import com.crayzoo.coloring.kids.art.Art
import com.crayzoo.coloring.kids.engine.ActivityDef
import com.crayzoo.coloring.kids.engine.Lang
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** What a game needs from the screen that hosts it. */
interface Host {
    val context: Context
    val prefs: Prefs
    val sound: Sound
    val lang: Lang
    val def: ActivityDef
    /** Debug builds only: start with the screen half played, for store screenshots. */
    val demo: Boolean
    fun say(text: String)
    /** Called once when the child finishes; the host records progress. */
    fun completed()
    fun goHome()
}

/**
 * Base for every activity screen: background, back button, prompt bar, and the
 * celebration shown when the child finishes. Subclasses draw inside [area].
 */
@SuppressLint("ViewConstructor")
abstract class GameView(protected val host: Host) : View(host.context) {

    /** Text in the top bar (also spoken by [ask]). */
    protected var prompt: String = ""
    /** Where the game draws, below the top bar. */
    protected val area = RectF()
    protected val top = RectF()
    private val back = RectF()

    private var celebrateAt = 0L
    private val replay = RectF()
    private val home = RectF()
    private var confetti: List<FloatArray> = emptyList()

    protected val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    protected val rnd = Random(SystemClock.uptimeMillis())

    val celebrating get() = celebrateAt != 0L

    protected fun str(id: Int, vararg args: Any): String = context.getString(id, *args)

    protected fun ask(text: String) { prompt = text; host.say(text); invalidate() }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val bar = h * 0.15f
        top.set(0f, 0f, w.toFloat(), bar)
        back.set(bar * 0.15f, bar * 0.12f, bar * 0.91f, bar * 0.88f)
        area.set(w * 0.03f, bar + h * 0.02f, w * 0.97f, h * 0.97f)
        layoutGame()
    }

    /** Called when [area] is known or changed. */
    protected open fun layoutGame() {}

    abstract fun drawGame(c: Canvas)
    abstract fun touchGame(e: MotionEvent): Boolean

    /** Starts the activity again (after "play again"). */
    abstract fun restart()

    /** Override to use another background color. */
    protected open val backgroundColor: Int get() = Ui.SKY

    /** Keep drawing every frame while true (animations). */
    protected open val animating: Boolean get() = false

    override fun onDraw(c: Canvas) {
        Ui.background(c, width.toFloat(), height.toFloat(), backgroundColor)
        drawGame(c)
        drawTopBar(c)
        if (celebrating) drawCelebration(c)
        if (animating || celebrating) postInvalidateOnAnimation()
    }

    private fun drawTopBar(c: Canvas) {
        Ui.backButton(c, back.centerX(), back.centerY(), back.width() / 2)
        if (prompt.isNotEmpty()) {
            val maxW = width - top.height() * 2.4f
            val size = Ui.fitSize(prompt, top.height() * 0.42f, maxW)
            Ui.label(c, prompt, width / 2f, top.centerY(), size)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_DOWN && back.contains(e.x, e.y)) {
            host.sound.play(Sound.Fx.TAP); host.goHome(); return true
        }
        if (celebrating) {
            if (e.actionMasked == MotionEvent.ACTION_UP && SystemClock.uptimeMillis() - celebrateAt > 600) {
                if (replay.contains(e.x, e.y)) { celebrateAt = 0L; host.sound.play(Sound.Fx.TAP); restart(); invalidate() }
                else if (home.contains(e.x, e.y)) { host.sound.play(Sound.Fx.TAP); host.goHome() }
            }
            return true
        }
        val used = touchGame(e)
        if (used) invalidate()
        return true
    }

    /** Shows the celebration and records the finished activity. */
    protected fun win() {
        if (celebrating) return
        celebrateAt = SystemClock.uptimeMillis()
        confetti = List(70) {
            floatArrayOf(rnd.nextFloat() * width, -rnd.nextFloat() * height * 0.6f, 0.5f + rnd.nextFloat(),
                rnd.nextInt(CONFETTI.size).toFloat(), rnd.nextFloat() * 6f)
        }
        host.sound.play(Sound.Fx.WIN)
        host.say(listOf(str(R.string.great_job), str(R.string.well_done), str(R.string.super_word)).random(rnd))
        host.completed()
        invalidate()
    }

    private fun drawCelebration(c: Canvas) {
        val t = (SystemClock.uptimeMillis() - celebrateAt) / 1000f
        paint.shader = null
        paint.color = 0x88000000.toInt()
        paint.alpha = (0x88 * (t * 3f).coerceAtMost(1f)).toInt()
        c.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        // Confetti falls behind the card.
        for (p in confetti) {
            val y = p[1] + t * height * 0.45f * p[2]
            val x = p[0] + sin(t * 3 + p[4]) * 20f
            paint.color = CONFETTI[p[3].toInt()]
            c.save(); c.rotate(t * 200 * p[2] + p[4] * 60, x, y % (height * 1.2f))
            c.drawRoundRect(x - 9f, y % (height * 1.2f) - 5f, x + 9f, y % (height * 1.2f) + 5f, 3f, 3f, paint)
            c.restore()
        }
        val pop = easeOutBack((t * 2.2f).coerceAtMost(1f))
        val cw = height * 0.95f; val ch = height * 0.72f
        val cx = width / 2f; val cy = height / 2f
        c.save(); c.scale(pop, pop, cx, cy)
        val card = RectF(cx - cw / 2, cy - ch / 2, cx + cw / 2, cy + ch / 2)
        Ui.candy(c, card, Ui.CREAM, ch * 0.12f)
        // Three stars, popping in one after the other.
        for (i in 0 until 3) {
            val st = ((t - 0.25f - i * 0.18f) * 4f).coerceIn(0f, 1f)
            if (st <= 0f) continue
            val sx = cx + (i - 1) * cw * 0.2f
            val sy = card.top + ch * (if (i == 1) 0.16f else 0.22f)
            val r = ch * 0.1f * easeOutBack(st)
            paint.color = Ui.shade(Ui.GOLD, 0.8f)
            c.drawPath(Ui.starPath(sx, sy + r * 0.12f, r), paint)
            paint.color = Ui.GOLD
            c.drawPath(Ui.starPath(sx, sy, r), paint)
        }
        val bob = sin(t * 4f) * ch * 0.015f
        val lion = RectF(cx - ch * 0.22f, card.top + ch * 0.3f + bob, cx + ch * 0.22f, card.top + ch * 0.74f + bob)
        Art.lion.draw(c, lion)
        val bw = cw * 0.36f; val bh = ch * 0.17f
        val by = card.bottom - bh * 0.75f
        replay.set(cx - bw - cw * 0.03f, by - bh / 2, cx - cw * 0.03f, by + bh / 2)
        home.set(cx + cw * 0.03f, by - bh / 2, cx + bw + cw * 0.03f, by + bh / 2)
        Ui.candy(c, replay, 0xFF3FA9F5.toInt())
        Ui.candy(c, home, 0xFF4CC38A.toInt())
        drawReplayIcon(c, replay.centerX(), replay.centerY(), bh * 0.3f)
        drawPlayIcon(c, home.centerX(), home.centerY(), bh * 0.3f)
        c.restore()
        // Map the buttons back to screen coordinates for touches.
        scaleRect(replay, pop, cx, cy); scaleRect(home, pop, cx, cy)
    }

    private fun scaleRect(r: RectF, s: Float, cx: Float, cy: Float) {
        r.set(cx + (r.left - cx) * s, cy + (r.top - cy) * s, cx + (r.right - cx) * s, cy + (r.bottom - cy) * s)
    }

    private fun drawReplayIcon(c: Canvas, x: Float, y: Float, r: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Ui.WHITE; style = Paint.Style.STROKE; strokeWidth = r * 0.32f; strokeCap = Paint.Cap.ROUND }
        c.drawArc(x - r, y - r, x + r, y + r, -60f, 290f, false, p)
        p.style = Paint.Style.FILL
        val a = Math.toRadians(-60.0)
        val ax = x + r * cos(a).toFloat(); val ay = y + r * sin(a).toFloat()
        c.drawPath(android.graphics.Path().apply { moveTo(ax + r * 0.5f, ay - r * 0.1f); lineTo(ax - r * 0.25f, ay - r * 0.55f); lineTo(ax - r * 0.15f, ay + r * 0.45f); close() }, p)
    }

    /** "Next": an arrow into the grid of games. */
    private fun drawPlayIcon(c: Canvas, x: Float, y: Float, r: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Ui.WHITE }
        for (i in 0..1) for (j in 0..1) {
            val s = r * 0.8f
            c.drawRoundRect(x - s * 1.1f + i * s * 1.2f, y - s * 1.1f + j * s * 1.2f, x - s * 0.1f + i * s * 1.2f, y - s * 0.1f + j * s * 1.2f, s * 0.2f, s * 0.2f, p)
        }
    }

    companion object {
        val CONFETTI = intArrayOf(0xFFFF6FB0.toInt(), 0xFFFFC93C.toInt(), 0xFF3FA9F5.toInt(), 0xFF4CC38A.toInt(), 0xFFB06CFF.toInt(), 0xFFFF9A3C.toInt())

        fun easeOutBack(t: Float): Float {
            val c1 = 1.70158f; val c3 = c1 + 1
            val u = t - 1
            return 1 + c3 * u * u * u + c1 * u * u
        }

        /** A gentle left-right shake for wrong taps: offset in px at time [t] seconds. */
        fun wiggle(t: Float, amp: Float): Float = if (t > 0.4f) 0f else sin(t * 2 * PI.toFloat() * 7) * amp * (1 - t / 0.4f)

        fun dist(x0: Float, y0: Float, x1: Float, y1: Float) = abs(x0 - x1) + abs(y0 - y1)
    }
}
