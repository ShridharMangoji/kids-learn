package com.example.ads

/**
 * Centralized Google AdMob & Play Store configuration for Kids Learn.
 *
 * Package Name: com.ShriTechKit.kidslearn
 */
object AdConfig {
    const val PLAY_STORE_PACKAGE_NAME = "com.ShriTechKit.kidslearn"
    const val PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=$PLAY_STORE_PACKAGE_NAME"

    // Google AdMob IDs
    const val ADMOB_APP_ID = "ca-app-pub-6160291948538914~1465494322"
    const val BANNER_AD_UNIT_ID = "ca-app-pub-6160291948538914/5452327445"
    const val APP_OPEN_AD_UNIT_ID = "ca-app-pub-6160291948538914/2503243824"
    const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-6160291948538914/6769278546"

    // Child-friendly pacing rules to never disrupt active learning
    const val APP_OPEN_EXPIRY_HOURS = 4L
    const val FULLSCREEN_AD_COOLDOWN_MS = 90_000L // 90s minimum gap between fullscreen ads
    const val INTERSTITIAL_MIN_TRANSITIONS = 3 // Show at most once every 3 completed lesson exits
}
