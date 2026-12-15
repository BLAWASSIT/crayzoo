package com.crayzoo.coloring.kids

import android.content.Context

/** Saved progress and settings. Nothing here leaves the device. */
class Prefs(context: Context) {
    private val sp = context.applicationContext.getSharedPreferences("crayzoo", Context.MODE_PRIVATE)

    /** Finished activities, counted every time (each one opens a new tile). */
    var completions: Int
        get() = sp.getInt("completions", 0)
        set(v) = sp.edit().putInt("completions", v).apply()

    /** Tiles opened by the rewarded-video gift. */
    var gifted: Int
        get() = sp.getInt("gifted", 0)
        set(v) = sp.edit().putInt("gifted", v).apply()

    var adsRemoved: Boolean
        get() = sp.getBoolean("ads_removed", false)
        set(v) = sp.edit().putBoolean("ads_removed", v).apply()

    var sound: Boolean
        get() = sp.getBoolean("sound", true)
        set(v) = sp.edit().putBoolean("sound", v).apply()

    var lastAdMs: Long
        get() = sp.getLong("last_ad_ms", 0L)
        set(v) = sp.edit().putLong("last_ad_ms", v).apply()

    fun plays(id: String): Int = sp.getInt("plays_$id", 0)

    /** Records a finished activity; returns true if it was the first time. */
    fun finish(id: String): Boolean {
        val first = plays(id) == 0
        sp.edit().putInt("plays_$id", plays(id) + 1).putInt("completions", completions + 1).apply()
        return first
    }

    /** Quiz difficulty grows every two finished rounds, up to level 2. */
    fun level(id: String): Int = (plays(id) / 2).coerceAtMost(2)

    /** Colors a child painted on a coloring page, so the page looks the same next time. */
    fun pageColors(variant: String): IntArray? =
        sp.getString("page_$variant", null)?.split(',')?.mapNotNull { it.toLongOrNull()?.toInt() }?.toIntArray()

    fun savePageColors(variant: String, colors: IntArray?) {
        if (colors == null) sp.edit().remove("page_$variant").apply()
        else sp.edit().putString("page_$variant", colors.joinToString(",") { (it.toLong() and 0xFFFFFFFFL).toString() }).apply()
    }
}
