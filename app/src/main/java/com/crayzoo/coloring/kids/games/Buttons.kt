package com.crayzoo.coloring.kids.games

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.crayzoo.coloring.kids.Ui

/** Icon buttons shared by the creative screens. */
object Buttons {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }

    fun done(c: Canvas, r: RectF) {
        Ui.candy(c, r, 0xFF4CC38A.toInt(), r.height() * 0.3f)
        p.color = Ui.WHITE; p.style = Paint.Style.STROKE; p.strokeWidth = r.width() * 0.12f
        c.drawPath(Path().apply {
            moveTo(r.left + r.width() * 0.27f, r.top + r.height() * 0.5f)
            lineTo(r.left + r.width() * 0.44f, r.top + r.height() * 0.66f)
            lineTo(r.left + r.width() * 0.74f, r.top + r.height() * 0.34f)
        }, p)
    }

    fun clear(c: Canvas, r: RectF) {
        Ui.candy(c, r, 0xFFFF9A3C.toInt(), r.height() * 0.3f)
        p.color = Ui.WHITE; p.style = Paint.Style.FILL
        val w = r.width(); val x = r.left; val y = r.top
        c.drawRoundRect(x + w * 0.3f, y + w * 0.36f, x + w * 0.7f, y + w * 0.78f, w * 0.06f, w * 0.06f, p)
        c.drawRoundRect(x + w * 0.24f, y + w * 0.26f, x + w * 0.76f, y + w * 0.33f, w * 0.03f, w * 0.03f, p)
        c.drawRoundRect(x + w * 0.42f, y + w * 0.2f, x + w * 0.58f, y + w * 0.27f, w * 0.03f, w * 0.03f, p)
    }
}
