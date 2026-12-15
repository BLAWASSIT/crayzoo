package com.crayzoo.coloring.kids

import android.app.Activity
import android.os.Bundle
import android.window.OnBackInvokedDispatcher
import android.os.Build
import com.crayzoo.coloring.kids.engine.ActivityDef
import com.crayzoo.coloring.kids.engine.Catalog
import com.crayzoo.coloring.kids.engine.Kind
import com.crayzoo.coloring.kids.engine.Lang
import com.crayzoo.coloring.kids.games.BalloonsView
import com.crayzoo.coloring.kids.games.ColoringView
import com.crayzoo.coloring.kids.games.DotsView
import com.crayzoo.coloring.kids.games.DrawView
import com.crayzoo.coloring.kids.games.GameView
import com.crayzoo.coloring.kids.games.Host
import com.crayzoo.coloring.kids.games.JigsawView
import com.crayzoo.coloring.kids.games.MazeView
import com.crayzoo.coloring.kids.games.MemoryView
import com.crayzoo.coloring.kids.games.MusicView
import com.crayzoo.coloring.kids.games.PixelArtView
import com.crayzoo.coloring.kids.games.QuizView
import com.crayzoo.coloring.kids.games.SceneView
import com.crayzoo.coloring.kids.games.TraceView

/** Runs one activity from the grid. Back goes home, with an interstitial when one is due. */
class PlayActivity : Activity(), Host {
    private val app get() = application as CrayzooApp
    override val context get() = this
    override val prefs get() = app.prefs
    override val sound get() = app.sound
    override val lang: Lang get() = app.lang
    override lateinit var def: ActivityDef
    private var leaving = false
    override val demo get() = BuildConfig.DEBUG && intent.getBooleanExtra(EXTRA_DEMO, false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        def = Catalog.byId(intent.getStringExtra(EXTRA_ID) ?: "") ?: Catalog.all[0]
        setContentView(viewFor(def))
        if (Build.VERSION.SDK_INT >= 33) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT) { goHome() }
        }
    }

    private fun viewFor(d: ActivityDef): GameView = when (d.kind) {
        Kind.COLORING -> ColoringView(this, byNumber = false)
        Kind.COLOR_BY_NUMBER -> ColoringView(this, byNumber = true)
        Kind.PIXEL_ART -> PixelArtView(this)
        Kind.DRAW -> DrawView(this)
        Kind.TRACE -> TraceView(this)
        Kind.DOTS -> DotsView(this)
        Kind.QUIZ -> QuizView(this)
        Kind.BALLOONS -> BalloonsView(this)
        Kind.MEMORY -> MemoryView(this)
        Kind.MUSIC -> MusicView(this)
        Kind.JIGSAW -> JigsawView(this)
        Kind.MAZE -> MazeView(this)
        Kind.SCENE -> SceneView(this)
    }

    override fun onResume() {
        super.onResume()
        goImmersive()
    }

    override fun say(text: String) = app.voice.say(text)

    override fun completed() {
        prefs.finish(def.id)
    }

    override fun goHome() {
        if (leaving) return
        leaving = true
        app.voice.stop()
        Ads.maybeShowInterstitial(this, prefs) { finish() }
    }

    @Deprecated("Needed below Android 13")
    override fun onBackPressed() = goHome()

    companion object {
        const val EXTRA_ID = "activity_id"
        const val EXTRA_DEMO = "demo"
    }
}
