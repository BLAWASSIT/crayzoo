package com.crayzoo.coloring.kids.games

import android.graphics.Canvas
import android.graphics.RectF
import android.os.SystemClock
import android.view.MotionEvent
import com.crayzoo.coloring.kids.R
import com.crayzoo.coloring.kids.Sound
import com.crayzoo.coloring.kids.Ui
import com.crayzoo.coloring.kids.engine.Ask
import com.crayzoo.coloring.kids.engine.Question
import com.crayzoo.coloring.kids.engine.QuizMaker
import com.crayzoo.coloring.kids.engine.Visual

/** All the "tap the right answer" games: counting, letters, shapes, colors, patterns. */
class QuizView(host: Host) : GameView(host) {
    private val variant = host.def.variant
    private val maker = QuizMaker(rnd, host.lang)
    private var questions: List<Question> = emptyList()
    private var index = 0
    private val q get() = questions[index]

    private val pictureBox = RectF()
    private val cards = ArrayList<RectF>()
    private val progress = RectF()

    private var wrong = -1
    private var wrongAt = 0L
    private var rightAt = 0L

    init { restart() }

    override fun restart() {
        questions = maker.round(variant, host.prefs.level(host.def.id))
        index = 0
        rightAt = 0L
        start()
    }

    private fun start() {
        wrong = -1
        layoutGame()
        ask(promptFor(q))
    }

    private fun promptFor(q: Question): String = when (q.ask) {
        Ask.HOW_MANY -> str(R.string.ask_how_many, q.thing!!.plural(host.lang))
        Ask.WHICH_MORE -> str(R.string.ask_which_more)
        Ask.HOW_MUCH -> str(R.string.ask_how_much)
        Ask.FIND_LETTER -> str(R.string.ask_find_letter, q.letter!!.toString())
        Ask.FIRST_LETTER -> str(R.string.ask_first_letter, q.thing!!.name(host.lang))
        Ask.ODD_ONE -> str(R.string.ask_odd_one)
        Ask.WHAT_NEXT -> str(R.string.ask_what_next)
        Ask.BIGGEST -> str(R.string.ask_biggest)
        Ask.FIND_SHAPE -> str(R.string.ask_find_shape, q.shape!!.name(host.lang).lowercase())
        Ask.FIND_COLOR -> str(R.string.ask_find_color, q.color!!.name(host.lang).lowercase())
        Ask.AFTER_NUMBER -> str(R.string.ask_after_number, (q.picture[0] as Visual.Num).n.toString())
    }

    override fun layoutGame() {
        if (questions.isEmpty() || area.width() <= 0f) return
        val hasPic = q.picture.isNotEmpty()
        val pTop = area.top + area.height() * 0.02f
        progress.set(area.centerX() - area.width() * 0.2f, area.bottom - area.height() * 0.05f, area.centerX() + area.width() * 0.2f, area.bottom)
        if (hasPic) pictureBox.set(area.left + area.width() * 0.08f, pTop, area.right - area.width() * 0.08f, pTop + area.height() * 0.44f)
        val cTop = if (hasPic) pictureBox.bottom + area.height() * 0.05f else area.top + area.height() * 0.12f
        val cBottom = area.bottom - area.height() * 0.09f
        val n = q.choices.size
        val h = cBottom - cTop
        val gap = area.width() * 0.03f
        val aspects = q.choices.map { Visuals.aspect(it) }
        var w = h
        val total = { ww: Float -> aspects.sum() * ww + gap * (n - 1) }
        if (total(w) > area.width() * 0.92f) w = (area.width() * 0.92f - gap * (n - 1)) / aspects.sum()
        val ch = minOf(h, w)
        var x = area.centerX() - total(w) / 2
        cards.clear()
        for (i in 0 until n) {
            val cw = w * aspects[i]
            cards += RectF(x, cTop + (h - ch) / 2, x + cw, cTop + (h - ch) / 2 + ch)
            x += cw + gap
        }
    }

    override val animating get() = SystemClock.uptimeMillis() - wrongAt < 500 || rightAt != 0L

    override fun drawGame(c: Canvas) {
        if (questions.isEmpty()) return
        val now = SystemClock.uptimeMillis()
        if (rightAt != 0L && now - rightAt > 750) {
            rightAt = 0L
            if (index + 1 >= questions.size) { index = questions.size - 1; win() } else { index++; start() }
        }
        if (q.picture.isNotEmpty()) {
            Ui.candy(c, pictureBox, Ui.CREAM, pictureBox.height() * 0.15f)
            val n = q.picture.size
            val weights = q.picture.map { if (it is Visual.Sign || it is Visual.Balloon || it is Visual.Num) 0.6f else 1.6f }
            val inner = RectF(pictureBox).apply { inset(pictureBox.width() * 0.03f, pictureBox.height() * 0.1f) }
            var x = inner.left
            val unit = inner.width() / weights.sum()
            for (i in 0 until n) {
                val w = unit * weights[i]
                val r = RectF(x, inner.top, x + w, inner.bottom)
                if (q.picture[i] is Visual.Num || q.picture[i] is Visual.Sign) Visuals.draw(c, q.picture[i], r.squareIn())
                else Visuals.draw(c, q.picture[i], RectF(r).apply { inset(w * 0.04f, 0f) })
                x += w
            }
        }
        val catColor = Ui.categoryColor(host.def.category)
        for (i in cards.indices) {
            val r = RectF(cards[i])
            if (i == wrong) r.offset(wiggle((now - wrongAt) / 1000f, r.width() * 0.06f), 0f)
            val isRight = rightAt != 0L && i == q.answer
            if (isRight) {
                val s = 1f + 0.08f * kotlin.math.sin(((now - rightAt) / 750f).coerceAtMost(1f) * Math.PI.toFloat())
                r.set(r.centerX() - r.width() * s / 2, r.centerY() - r.height() * s / 2, r.centerX() + r.width() * s / 2, r.centerY() + r.height() * s / 2)
            }
            val v = q.choices[i]
            val bg = when {
                isRight -> 0xFF4CC38A.toInt()
                v is Visual.Num || v is Visual.Letter -> catColor
                else -> Ui.CREAM
            }
            Ui.candy(c, r, bg, r.height() * 0.18f)
            Visuals.draw(c, v, RectF(r).apply { inset(r.width() * 0.1f, r.height() * 0.1f) })
        }
        // Progress dots.
        for (i in questions.indices) {
            val cx = progress.left + progress.width() * (i + 0.5f) / questions.size
            paint.color = if (i < index || (i == index && rightAt != 0L)) Ui.GOLD else 0x55FFFFFF
            c.drawPath(Ui.starPath(cx, progress.centerY(), progress.height() * 0.5f), paint)
        }
    }

    private fun RectF.squareIn(): RectF {
        val s = minOf(width(), height())
        return RectF(centerX() - s / 2, centerY() - s / 2, centerX() + s / 2, centerY() + s / 2)
    }

    override fun touchGame(e: MotionEvent): Boolean {
        if (e.actionMasked != MotionEvent.ACTION_DOWN || rightAt != 0L) return false
        val i = cards.indexOfFirst { it.contains(e.x, e.y) }
        if (i < 0) return false
        if (i == q.answer) {
            rightAt = SystemClock.uptimeMillis()
            host.sound.play(Sound.Fx.GOOD)
        } else {
            wrong = i; wrongAt = SystemClock.uptimeMillis()
            host.sound.play(Sound.Fx.OOPS)
        }
        return true
    }
}
