package com.crayzoo.coloring.kids

import android.app.Application
import com.crayzoo.coloring.kids.engine.Lang

/** Holds what every screen shares: saved progress, sounds and the voice. */
class CrayzooApp : Application() {
    val prefs by lazy { Prefs(this) }
    val sound by lazy { Sound(this, prefs) }
    val lang: Lang by lazy { if (getString(R.string.lang_code) == "fr") Lang.FR else Lang.EN }
    val voice by lazy { Voice(this, prefs, lang) }
}
