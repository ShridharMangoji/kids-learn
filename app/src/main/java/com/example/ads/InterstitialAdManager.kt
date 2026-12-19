package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

/**
 * Manages preloading and showing AdMob Interstitial Ads strictly at natural
 * lesson exit breaks (never mid-lesson) with frequency capping and cooldowns.
 */
class InterstitialAdManager(private val context: Context) {

    private var interstitialAd: InterstitialAd? = null
    private var isLoadingAd = false
    var isShowingAd = false
        private set
    private var lastShownTime: Long = 0L
    private var transitionsSinceLastAd: Int = 0

    fun loadAd() {
        if (isLoadingAd || interstitialAd != null) return

        isLoadingAd = true
        val request = AdRequest.Builder().build()

        InterstitialAd.load(
            context,
            AdConfig.INTERSTITIAL_AD_UNIT_ID,
            request,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    isLoadingAd = false
                    Log.d(TAG, "Interstitial Ad loaded.")
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    interstitialAd = null
                    isLoadingAd = false
                    Log.d(TAG, "Interstitial Ad failed to load: ${loadAdError.message}")
                }
            }
        )
    }

    /**
     * Call at natural transition points (e.g., returning to Home from a lesson).
     * Respects minimum transition count and cooldown timer so kids learn uninterrupted.
     */
    fun maybeShowAtNaturalBreak(
        activity: Activity,
        isAppOpenAdShowing: Boolean = false,
        onComplete: () -> Unit = {}
    ) {
        transitionsSinceLastAd++

        if (isShowingAd || isAppOpenAdShowing) {
            onComplete()
            return
        }

        val now = System.currentTimeMillis()
        val cooldownPassed = lastShownTime == 0L || (now - lastShownTime) >= AdConfig.FULLSCREEN_AD_COOLDOWN_MS
        val enoughTransitions = transitionsSinceLastAd >= AdConfig.INTERSTITIAL_MIN_TRANSITIONS

        val ad = interstitialAd
        if (ad == null || !cooldownPassed || !enoughTransitions) {
            if (ad == null) loadAd()
            onComplete()
            return
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                isShowingAd = false
                lastShownTime = System.currentTimeMillis()
                transitionsSinceLastAd = 0
                loadAd()
                onComplete()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                isShowingAd = false
                Log.d(TAG, "Interstitial Ad failed to show: ${adError.message}")
                loadAd()
                onComplete()
            }

            override fun onAdShowedFullScreenContent() {
                lastShownTime = System.currentTimeMillis()
                transitionsSinceLastAd = 0
                Log.d(TAG, "Interstitial Ad shown.")
            }
        }

        isShowingAd = true
        ad.show(activity)
    }

    companion object {
        private const val TAG = "InterstitialAdManager"
    }
}
