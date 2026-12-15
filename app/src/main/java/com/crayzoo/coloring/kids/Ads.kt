package com.crayzoo.coloring.kids

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.common.RequestConfiguration
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAd
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.rewarded.OnUserEarnedRewardListener
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardItem
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAd
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdEventCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.crayzoo.coloring.kids.engine.AdPacing
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Everything about ads: the consent form (required in the EU/UK), starting the SDK,
 * and keeping one interstitial and one rewarded ad ready.
 *
 * Crayzoo is for children, so every request is child-directed, rated G, and never
 * personalized (Google Play Families policy). The advertising ID permission is removed
 * in the manifest.
 */
object Ads {
    private const val TAG = "CrayzooAds"
    private val main = Handler(Looper.getMainLooper())
    private val initStarted = AtomicBoolean(false)
    @Volatile private var ready = false

    private var interstitial: InterstitialAd? = null
    private var rewarded: RewardedAd? = null
    private var loadingInterstitial = false
    private var loadingRewarded = false

    /** When this app session started; no interstitial in the first minutes. */
    val sessionStart = System.currentTimeMillis()

    private lateinit var consent: ConsentInformation

    /** Call from the first activity's onCreate. Shows the consent form if the user needs one. */
    fun start(activity: Activity) {
        consent = UserMessagingPlatform.getConsentInformation(activity)
        val params = ConsentRequestParameters.Builder().setTagForUnderAgeOfConsent(true).build()
        consent.requestConsentInfoUpdate(
            activity, params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { error ->
                    if (error != null) Log.w(TAG, "Consent form: ${error.message}")
                    if (consent.canRequestAds()) initSdk(activity)
                }
            },
            { error ->
                Log.w(TAG, "Consent info: ${error.message}")
                if (consent.canRequestAds()) initSdk(activity)
            },
        )
        // Consent from a previous session lets ads start right away.
        if (consent.canRequestAds()) initSdk(activity)
    }

    val privacyOptionsRequired: Boolean
        get() = ::consent.isInitialized &&
            consent.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { error ->
            if (error != null) Log.w(TAG, "Privacy options: ${error.message}")
        }
    }

    private fun initSdk(activity: Activity) {
        if (initStarted.getAndSet(true)) return
        val appId = activity.packageManager
            .getApplicationInfo(activity.packageName, android.content.pm.PackageManager.GET_META_DATA)
            .metaData.getString("com.google.android.gms.ads.APPLICATION_ID")!!
        val appContext = activity.applicationContext
        Thread {
            // The SDK must be started off the main thread.
            val kidSafe = RequestConfiguration.Builder()
                .setTagForChildDirectedTreatment(RequestConfiguration.TagForChildDirectedTreatment.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE)
                .setTagForUnderAgeOfConsent(RequestConfiguration.TagForUnderAgeOfConsent.TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE)
                .setMaxAdContentRating(RequestConfiguration.MaxAdContentRating.MAX_AD_CONTENT_RATING_G)
                .setPublisherPrivacyPersonalizationState(RequestConfiguration.PublisherPrivacyPersonalizationState.DISABLED)
                .build()
            val config = InitializationConfig.Builder(appId).setRequestConfiguration(kidSafe).build()
            MobileAds.initialize(appContext, config) {
                ready = true
                main.post { preload() }
            }
        }.start()
    }

    /** Loads whichever ads are missing. Safe to call often. */
    fun preload() {
        if (!ready) return
        if (rewarded == null && !loadingRewarded) {
            loadingRewarded = true
            RewardedAd.load(AdRequest.Builder(BuildConfig.REWARDED_ID).build(), object : AdLoadCallback<RewardedAd> {
                override fun onAdLoaded(ad: RewardedAd) {
                    main.post { rewarded = ad; loadingRewarded = false }
                }
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.w(TAG, "Rewarded failed: $adError")
                    main.post { loadingRewarded = false }
                }
            })
        }
        if (interstitial == null && !loadingInterstitial) {
            loadingInterstitial = true
            InterstitialAd.load(AdRequest.Builder(BuildConfig.INTERSTITIAL_ID).build(), object : AdLoadCallback<InterstitialAd> {
                override fun onAdLoaded(ad: InterstitialAd) {
                    main.post { interstitial = ad; loadingInterstitial = false }
                }
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.w(TAG, "Interstitial failed: $adError")
                    main.post { loadingInterstitial = false }
                }
            })
        }
    }

    val rewardedReady: Boolean get() = rewarded != null

    /**
     * Shows a rewarded video. [onReward] runs on the main thread only if the user
     * watched it; [onClosed] always runs when the ad is gone (or could not show).
     */
    fun showRewarded(activity: Activity, onReward: () -> Unit, onClosed: () -> Unit): Boolean {
        val ad = rewarded ?: run { preload(); return false }
        rewarded = null
        ad.adEventCallback = object : RewardedAdEventCallback {
            override fun onAdDismissedFullScreenContent() { main.post { onClosed(); preload() } }
            override fun onAdFailedToShowFullScreenContent(fullScreenContentError: FullScreenContentError) {
                Log.w(TAG, "Rewarded show failed: $fullScreenContentError")
                main.post { onClosed(); preload() }
            }
        }
        ad.show(activity, object : OnUserEarnedRewardListener {
            override fun onUserEarnedReward(reward: RewardItem) { main.post(onReward) }
        })
        return true
    }

    /**
     * Shows an interstitial between activities when [AdPacing] allows it and one is ready,
     * then runs [then] (always exactly once).
     */
    fun maybeShowInterstitial(activity: Activity, prefs: Prefs, then: () -> Unit) {
        val now = System.currentTimeMillis()
        val due = AdPacing.interstitialDue(prefs.adsRemoved, prefs.completions, now, prefs.lastAdMs, sessionStart)
        val ad = interstitial
        if (!due || ad == null) { preload(); then(); return }
        interstitial = null
        prefs.lastAdMs = now
        var done = false
        val finish = { if (!done) { done = true; then(); preload() } }
        ad.adEventCallback = object : InterstitialAdEventCallback {
            override fun onAdDismissedFullScreenContent() { main.post(finish) }
            override fun onAdFailedToShowFullScreenContent(fullScreenContentError: FullScreenContentError) {
                main.post(finish)
            }
        }
        ad.show(activity)
    }
}
