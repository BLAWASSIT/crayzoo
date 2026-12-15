package com.crayzoo.coloring.kids

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.crayzoo.coloring.kids.engine.ActivityDef
import com.crayzoo.coloring.kids.engine.Catalog
import com.crayzoo.coloring.kids.engine.Unlocks

/** The home grid. Starts consent and ads, and holds the Remove ads purchase. */
class MainActivity : Activity(), HomeView.Listener {
    private val app get() = application as CrayzooApp
    private lateinit var home: HomeView
    private lateinit var billing: Billing

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        home = HomeView(this, app.prefs, this)
        setContentView(home)
        app.sound // build the sounds early
        billing = Billing(this, app.prefs) { home.invalidate() }
        billing.connect()
        Ads.start(this)
        // Debug builds: open an activity straight away (used by the emulator smoke test).
        if (BuildConfig.DEBUG) intent.getStringExtra("open")?.let { id ->
            Catalog.byId(id)?.let {
                startActivity(Intent(this, PlayActivity::class.java).putExtra(PlayActivity.EXTRA_ID, id)
                    .putExtra(PlayActivity.EXTRA_DEMO, intent.getBooleanExtra("demo", false)))
            }
        }
    }

    override fun onResume() {
        super.onResume()
        goImmersive()
        home.invalidate()
    }

    override fun onDestroy() {
        billing.close()
        super.onDestroy()
    }

    override fun open(def: ActivityDef) {
        app.sound.play(Sound.Fx.TAP)
        startActivity(Intent(this, PlayActivity::class.java).putExtra(PlayActivity.EXTRA_ID, def.id))
        Ads.preload()
    }

    override fun lockedTap() = app.sound.play(Sound.Fx.OOPS)

    override fun giftAvailable(): Boolean =
        Unlocks.openCount(app.prefs.completions, app.prefs.gifted) < Catalog.all.size && Ads.rewardedReady

    override fun gift() {
        ParentGate.show(this) {
            AlertDialog.Builder(this)
                .setTitle(R.string.gift_title)
                .setMessage(R.string.gift_body)
                .setPositiveButton(R.string.gift_ok) { _, _ ->
                    val shown = Ads.showRewarded(this,
                        onReward = { app.prefs.gifted += 3; toast(R.string.gift_thanks) },
                        onClosed = { home.invalidate() })
                    if (!shown) toast(R.string.gift_none)
                }
                .setNegativeButton(R.string.close, null)
                .show()
        }
    }

    override fun parents() {
        ParentGate.show(this) { showParents() }
    }

    private fun showParents() {
        val prefs = app.prefs
        val items = ArrayList<Pair<String, () -> Unit>>()
        if (!prefs.adsRemoved) {
            val label = billing.price?.let { getString(R.string.remove_ads_price, it) } ?: getString(R.string.remove_ads)
            items += label to { if (!billing.buyRemoveAds(this)) toast(R.string.store_not_ready) }
        }
        items += getString(if (prefs.sound) R.string.sound_on else R.string.sound_off) to { prefs.sound = !prefs.sound }
        if (Ads.privacyOptionsRequired) items += getString(R.string.privacy_options) to { Ads.showPrivacyOptions(this) }
        AlertDialog.Builder(this)
            .setTitle(if (prefs.adsRemoved) getString(R.string.ads_removed) else getString(R.string.parents))
            .setItems(items.map { it.first }.toTypedArray()) { _, i -> items[i].second() }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    private fun toast(id: Int) = Toast.makeText(this, id, Toast.LENGTH_LONG).show()
}
