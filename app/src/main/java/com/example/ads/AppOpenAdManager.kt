package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import java.util.Date

/**
 * Manages loading, caching (with 4-hour expiry), and displaying AdMob App Open Ads
 * when Kids Learn moves to the foreground.
 */
class AppOpenAdManager(private val context: Context) {

    private var appOpenAd: AppOpenAd? = null
    private var isLoadingAd = false
    var isShowingAd = false
        private set
    private var loadTime: Long = 0L
    private var lastShownTime: Long = 0L

    fun loadAd() {
        if (isLoadingAd || isAdAvailable()) return

        isLoadingAd = true
        val request = AdRequest.Builder().build()

        AppOpenAd.load(
            context,
            AdConfig.APP_OPEN_AD_UNIT_ID,
            request,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                    isLoadingAd = false
                    loadTime = Date().time
                    Log.d(TAG, "App Open Ad loaded.")
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    isLoadingAd = false
                    Log.d(TAG, "App Open Ad failed to load: ${loadAdError.message}")
                }
            }
        )
    }

    private fun wasLoadTimeLessThanNHoursAgo(hours: Long): Boolean {
        val elapsedMs = Date().time - loadTime
        val msPerHour = 3_600_000L
        return elapsedMs < msPerHour * hours
    }

    fun isAdAvailable(): Boolean {
        return appOpenAd != null && wasLoadTimeLessThanNHoursAgo(AdConfig.APP_OPEN_EXPIRY_HOURS)
    }

    fun showAdIfAvailable(
        activity: Activity,
        isAnotherFullscreenAdShowing: Boolean = false,
        onComplete: () -> Unit = {}
    ) {
        if (isShowingAd || isAnotherFullscreenAdShowing) {
            return
        }

        val now = System.currentTimeMillis()
        if (lastShownTime > 0L && (now - lastShownTime) < AdConfig.FULLSCREEN_AD_COOLDOWN_MS) {
            onComplete()
            return
        }

        if (!isAdAvailable()) {
            onComplete()
            loadAd()
            return
        }

        appOpenAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                appOpenAd = null
                isShowingAd = false
                lastShownTime = System.currentTimeMillis()
                onComplete()
                loadAd()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                appOpenAd = null
                isShowingAd = false
                Log.d(TAG, "App Open Ad failed to show: ${adError.message}")
                onComplete()
                loadAd()
            }

            override fun onAdShowedFullScreenContent() {
                lastShownTime = System.currentTimeMillis()
                Log.d(TAG, "App Open Ad shown.")
            }
        }

        isShowingAd = true
        appOpenAd?.show(activity)
    }

    companion object {
        private const val TAG = "AppOpenAdManager"
    }
}
