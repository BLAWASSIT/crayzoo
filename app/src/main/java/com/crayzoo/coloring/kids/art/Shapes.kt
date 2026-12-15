package com.crayzoo.coloring.kids.art

import android.graphics.Matrix
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Path helpers in the 100 x 100 picture box. */
object Shapes {
    fun circle(cx: Float, cy: Float, r: Float) = Path().apply { addCircle(cx, cy, r, Path.Direction.CW) }

    fun poly(vararg xy: Float) = Path().apply {
        moveTo(xy[0], xy[1])
        var i = 2
        while (i < xy.size) { lineTo(xy[i], xy[i + 1]); i += 2 }
        close()
    }

    fun rotOval(cx: Float, cy: Float, rx: Float, ry: Float, deg: Float) = Path().apply {
        addOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), Path.Direction.CW)
        transform(Matrix().apply { setRotate(deg, cx, cy) })
    }

    fun star(cx: Float, cy: Float, outer: Float, inner: Float, points: Int = 5) = Path().apply {
        for (i in 0 until points * 2) {
            val a = (-90.0 + i * 180.0 / points) * PI / 180
            val r = if (i % 2 == 0) outer else inner
            val x = cx + r * cos(a).toFloat(); val y = cy + r * sin(a).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }

    /** A heart filling the box (l, t, r, b). */
    fun heart(l: Float, t: Float, r: Float, b: Float) = Path().apply {
        val w = r - l; val h = b - t
        fun X(f: Float) = l + w * f
        fun Y(f: Float) = t + h * f
        moveTo(X(.5f), Y(1f))
        cubicTo(X(.05f), Y(.68f), X(-.02f), Y(.2f), X(.27f), Y(.05f))
        cubicTo(X(.4f), Y(0f), X(.5f), Y(.1f), X(.5f), Y(.2f))
        cubicTo(X(.5f), Y(.1f), X(.6f), Y(0f), X(.73f), Y(.05f))
        cubicTo(X(1.02f), Y(.2f), X(.95f), Y(.68f), X(.5f), Y(1f))
        close()
    }

    fun union(vararg ps: Path) = Path(ps[0]).apply { for (i in 1 until ps.size) op(ps[i], Path.Op.UNION) }
    fun intersect(a: Path, b: Path) = Path(a).apply { op(b, Path.Op.INTERSECT) }
    fun minus(a: Path, b: Path) = Path(a).apply { op(b, Path.Op.DIFFERENCE) }
    fun rect(l: Float, t: Float, r: Float, b: Float, radius: Float = 0f) =
        Path().apply { addRoundRect(RectF(l, t, r, b), radius, radius, Path.Direction.CW) }

    /** A soft cloud made of overlapping circles. */
    fun cloud(cx: Float, cy: Float, s: Float) = union(
        circle(cx - 8 * s, cy + 2 * s, 7 * s), circle(cx, cy - 3 * s, 9 * s),
        circle(cx + 9 * s, cy + 2 * s, 7 * s), rect(cx - 12 * s, cy + 1 * s, cx + 13 * s, cy + 9 * s, 4 * s),
    )
}
