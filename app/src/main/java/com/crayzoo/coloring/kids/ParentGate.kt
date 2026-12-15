package com.crayzoo.coloring.kids

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.random.Random

/**
 * A grown-ups check before purchases, videos and settings: a multiplication that
 * young children can't read or solve. A wrong answer just closes the gate.
 */
object ParentGate {
    fun show(activity: Activity, onPass: () -> Unit) {
        val a = Random.nextInt(3, 10); val b = Random.nextInt(3, 10)
        val answer = a * b
        val options = (listOf(answer) + generateSequence { Random.nextInt(9, 82) }.filter { it != answer }.distinct().take(2)).shuffled()
        val dp = activity.resources.displayMetrics.density
        val box = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((24 * dp).toInt(), (16 * dp).toInt(), (24 * dp).toInt(), (8 * dp).toInt())
        }
        box.addView(TextView(activity).apply {
            text = activity.getString(R.string.gate_question, a, b)
            textSize = 20f; gravity = Gravity.CENTER; setTypeface(typeface, Typeface.BOLD)
        })
        val row = LinearLayout(activity).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        box.addView(row)
        val dialog = AlertDialog.Builder(activity)
            .setTitle(R.string.gate_title)
            .setView(box)
            .setNegativeButton(R.string.close, null)
            .create()
        for (o in options) row.addView(Button(activity).apply {
            text = o.toString(); textSize = 22f
            setOnClickListener { dialog.dismiss(); if (o == answer) onPass() }
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins((6 * dp).toInt(), (12 * dp).toInt(), (6 * dp).toInt(), 0) })
        dialog.show()
    }
}
