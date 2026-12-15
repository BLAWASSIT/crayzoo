package com.crayzoo.coloring.kids.engine

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class P(val x: Float, val y: Float)

/** A glyph to trace: strokes in a 0..1 box, each drawn from its first point to its last. */
data class Glyph(val label: String, val strokes: List<List<P>>)

/** Stroke shapes for letters, digits and simple shapes, as a child is taught to write them. */
object Glyphs {
    private fun l(vararg xy: Float): List<P> = xy.toList().chunked(2).map { P(it[0], it[1]) }

    /** An arc from angle [a0] to [a1] in degrees (0 = right, 90 = down), clockwise when a1 > a0. */
    private fun arc(cx: Float, cy: Float, rx: Float, ry: Float, a0: Float, a1: Float, steps: Int = 18): List<P> =
        (0..steps).map {
            val a = (a0 + (a1 - a0) * it / steps) * PI.toFloat() / 180f
            P(cx + rx * cos(a), cy + ry * sin(a))
        }

    val letters: List<Glyph> = listOf(
        Glyph("A", listOf(l(.5f, .1f, .15f, .9f), l(.5f, .1f, .85f, .9f), l(.3f, .6f, .7f, .6f))),
        Glyph("B", listOf(l(.25f, .1f, .25f, .9f), l(.25f, .1f, .55f, .1f) + arc(.55f, .3f, .2f, .2f, -90f, 90f) + l(.25f, .5f),
            l(.25f, .5f, .58f, .5f) + arc(.58f, .7f, .22f, .2f, -90f, 90f) + l(.25f, .9f))),
        Glyph("C", listOf(arc(.55f, .5f, .35f, .4f, -40f, -320f))),
        Glyph("D", listOf(l(.25f, .1f, .25f, .9f), l(.25f, .1f, .45f, .1f) + arc(.45f, .5f, .35f, .4f, -90f, 90f) + l(.25f, .9f))),
        Glyph("E", listOf(l(.7f, .1f, .28f, .1f, .28f, .9f, .7f, .9f), l(.28f, .5f, .62f, .5f))),
        Glyph("F", listOf(l(.7f, .1f, .3f, .1f, .3f, .9f), l(.3f, .5f, .62f, .5f))),
        Glyph("G", listOf(arc(.52f, .5f, .35f, .4f, -40f, -360f) + l(.87f, .5f, .87f, .85f), l(.6f, .55f, .87f, .55f))),
        Glyph("H", listOf(l(.25f, .1f, .25f, .9f), l(.75f, .1f, .75f, .9f), l(.25f, .5f, .75f, .5f))),
        Glyph("I", listOf(l(.5f, .1f, .5f, .9f), l(.3f, .1f, .7f, .1f), l(.3f, .9f, .7f, .9f))),
        Glyph("J", listOf(l(.65f, .1f, .65f, .65f) + arc(.45f, .65f, .2f, .25f, 0f, 180f))),
        Glyph("K", listOf(l(.28f, .1f, .28f, .9f), l(.75f, .1f, .28f, .55f), l(.42f, .45f, .78f, .9f))),
        Glyph("L", listOf(l(.3f, .1f, .3f, .9f, .75f, .9f))),
        Glyph("M", listOf(l(.18f, .9f, .18f, .1f, .5f, .6f, .82f, .1f, .82f, .9f))),
        Glyph("N", listOf(l(.22f, .9f, .22f, .1f, .78f, .9f, .78f, .1f))),
        Glyph("O", listOf(arc(.5f, .5f, .35f, .4f, -90f, -450f))),
        Glyph("P", listOf(l(.28f, .1f, .28f, .9f), l(.28f, .1f, .55f, .1f) + arc(.55f, .3f, .2f, .2f, -90f, 90f) + l(.28f, .5f))),
        Glyph("Q", listOf(arc(.5f, .5f, .35f, .4f, -90f, -450f), l(.58f, .68f, .85f, .95f))),
        Glyph("R", listOf(l(.28f, .1f, .28f, .9f), l(.28f, .1f, .55f, .1f) + arc(.55f, .3f, .2f, .2f, -90f, 90f) + l(.28f, .5f),
            l(.45f, .5f, .75f, .9f))),
        Glyph("S", listOf(arc(.5f, .3f, .25f, .2f, -20f, -270f) + arc(.5f, .7f, .27f, .2f, -90f, 160f))),
        Glyph("T", listOf(l(.2f, .1f, .8f, .1f), l(.5f, .1f, .5f, .9f))),
        Glyph("U", listOf(l(.25f, .1f, .25f, .6f) + arc(.5f, .6f, .25f, .3f, 180f, 0f) + l(.75f, .1f))),
        Glyph("V", listOf(l(.18f, .1f, .5f, .9f, .82f, .1f))),
        Glyph("W", listOf(l(.1f, .1f, .3f, .9f, .5f, .35f, .7f, .9f, .9f, .1f))),
        Glyph("X", listOf(l(.22f, .1f, .78f, .9f), l(.78f, .1f, .22f, .9f))),
        Glyph("Y", listOf(l(.2f, .1f, .5f, .5f, .8f, .1f), l(.5f, .5f, .5f, .9f))),
        Glyph("Z", listOf(l(.22f, .1f, .78f, .1f, .22f, .9f, .78f, .9f))),
    )

    val digits: List<Glyph> = listOf(
        Glyph("0", listOf(arc(.5f, .5f, .28f, .4f, -90f, -450f))),
        Glyph("1", listOf(l(.32f, .28f, .55f, .1f, .55f, .9f))),
        Glyph("2", listOf(arc(.5f, .33f, .25f, .23f, -160f, 30f) + l(.25f, .9f, .78f, .9f))),
        Glyph("3", listOf(arc(.48f, .3f, .24f, .2f, -160f, 90f) + arc(.48f, .7f, .27f, .2f, -90f, 160f))),
        Glyph("4", listOf(l(.6f, .9f, .6f, .1f, .2f, .65f, .82f, .65f))),
        Glyph("5", listOf(l(.72f, .1f, .32f, .1f, .3f, .45f) + arc(.5f, .65f, .26f, .25f, -130f, 150f))),
        Glyph("6", listOf(arc(.5f, .5f, .3f, .4f, -50f, -180f) + arc(.5f, .68f, .27f, .22f, 180f, 540f))),
        Glyph("7", listOf(l(.22f, .1f, .78f, .1f, .4f, .9f))),
        Glyph("8", listOf(arc(.5f, .3f, .22f, .2f, 90f, -270f) + arc(.5f, .7f, .26f, .2f, -90f, 270f))),
        Glyph("9", listOf(arc(.48f, .32f, .25f, .22f, 0f, -360f) + l(.73f, .32f, .6f, .9f))),
    )

    private fun star(): List<P> = (0..10).map {
        val a = (-90f + it * 36f) * PI.toFloat() / 180f
        val r = if (it % 2 == 0) .42f else .18f
        P(.5f + r * cos(a), .52f + r * sin(a))
    }

    /** From the bottom tip, up the left side, over both lobes, and back to the tip. */
    private fun heart(): List<P> =
        l(.5f, .88f, .16f, .5f) + arc(.32f, .35f, .18f, .18f, 150f, 360f) + arc(.68f, .35f, .18f, .18f, 180f, 390f) + l(.5f, .88f)

    val shapes: List<Glyph> = listOf(
        Glyph("circle", listOf(arc(.5f, .5f, .38f, .38f, -90f, 270f))),
        Glyph("square", listOf(l(.15f, .15f, .85f, .15f, .85f, .85f, .15f, .85f, .15f, .15f))),
        Glyph("triangle", listOf(l(.5f, .1f, .88f, .85f, .12f, .85f, .5f, .1f))),
        Glyph("star", listOf(star())),
        Glyph("heart", listOf(heart())),
        Glyph("rectangle", listOf(l(.08f, .28f, .92f, .28f, .92f, .72f, .08f, .72f, .08f, .28f))),
    )

    fun set(variant: String): List<Glyph> = when (variant) {
        "letters" -> letters
        "numbers" -> digits
        else -> shapes
    }

    /** Points every [step] along a polyline, so progress moves smoothly. */
    fun resample(stroke: List<P>, step: Float = 0.02f): List<P> {
        val out = arrayListOf(stroke.first())
        for (i in 1 until stroke.size) {
            val a = stroke[i - 1]; val b = stroke[i]
            val len = hypot(b.x - a.x, b.y - a.y)
            val n = (len / step).toInt().coerceAtLeast(1)
            for (k in 1..n) out += P(a.x + (b.x - a.x) * k / n, a.y + (b.y - a.y) * k / n)
        }
        return out
    }
}

/**
 * Tracks a finger following a glyph's strokes in order. The finger must stay within
 * [tolerance] (in the 0..1 box) of the next point to move forward.
 */
class TraceProgress(glyph: Glyph, private val tolerance: Float = 0.09f) {
    val strokes: List<List<P>> = glyph.strokes.map { Glyphs.resample(it) }
    var stroke = 0
        private set
    var index = 0
        private set

    val done get() = stroke >= strokes.size

    /** Where the child should put a finger next. */
    val nextPoint: P? get() = if (done) null else strokes[stroke][index]

    /** Feeds one finger position. Returns true if progress moved. */
    fun touch(x: Float, y: Float): Boolean {
        if (done) return false
        val pts = strokes[stroke]
        var moved = false
        // Allow skipping a few points ahead, so fast fingers are not punished.
        var look = index
        while (look < pts.size && look < index + 6) {
            if (hypot(pts[look].x - x, pts[look].y - y) <= tolerance) {
                index = look + 1
                moved = true
                look = index
            } else look++
        }
        if (index >= pts.size) { stroke++; index = 0 }
        return moved
    }

    /** Lifting the finger keeps progress: the child continues where they left. */
    fun fraction(s: Int): Float = when {
        s < stroke -> 1f
        s > stroke -> 0f
        else -> index.toFloat() / strokes[s].size
    }
}

/** Connect-the-dots: tap or slide through the numbered dots in order. */
class Dots(val points: List<P>, private val tolerance: Float = 0.07f) {
    var reached = 1 // dot 1 is the starting dot
        private set
    val done get() = reached >= points.size

    fun touch(x: Float, y: Float): Boolean {
        if (done) return false
        val p = points[reached]
        if (hypot(p.x - x, p.y - y) <= tolerance) { reached++; return true }
        return false
    }

    companion object {
        /** Dot pictures: outlines of things the child then sees completed and colored. */
        val pictures: List<Pair<String, List<P>>> = listOf(
            "star" to Glyphs.shapes[3].strokes[0].dropLast(1),
            "house" to listOf(P(.2f, .9f), P(.2f, .45f), P(.5f, .15f), P(.8f, .45f), P(.8f, .9f)),
            "fish" to listOf(P(.15f, .5f), P(.3f, .3f), P(.55f, .25f), P(.72f, .4f), P(.88f, .25f), P(.88f, .75f), P(.72f, .6f), P(.55f, .75f), P(.3f, .7f)),
            "rocket" to listOf(P(.5f, .08f), P(.64f, .3f), P(.64f, .65f), P(.78f, .85f), P(.5f, .78f), P(.22f, .85f), P(.36f, .65f), P(.36f, .3f)),
            "diamond" to listOf(P(.5f, .1f), P(.85f, .4f), P(.5f, .9f), P(.15f, .4f)),
        )
    }
}
