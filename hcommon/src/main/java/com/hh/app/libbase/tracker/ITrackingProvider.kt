package com.hh.app.libbase.tracker

/**
 * Pure platform-based tracking provider interface.
 *
 * All tracking methods require explicit platform specification.
 * AppTrackingHelper implements this to coordinate multiple SDKs based on platforms.
 * Individual SDKs don't implement this interface directly.
 */
interface ITrackingProvider {

    // ========================================
    // CORE TRACKING METHODS (Platform-Based)
    // ========================================

    /**
     * Log event to specific platforms
     * @param eventName Name of the event to track
     * @param params Event parameters as key-value pairs (nullable)
     * @param platforms Set of platforms to track to
     */
    fun logEvent(
        eventName: String,
        params: Map<String, Any>?,
        platforms: Set<TrackingPlatform> = TrackingPlatform.firebaseBytebrew,
    )

    /**
     * Set user property on specific platforms
     * @param key Property key
     * @param value Property value
     * @param platforms Set of platforms to update
     */
    fun setUserProperty(key: String, value: String, platforms: Set<TrackingPlatform>)

    /**
     * Set user ID on specific platforms
     * @param userId User identifier
     * @param platforms Set of platforms to update
     */
    fun setUserId(userId: String, platforms: Set<TrackingPlatform>)

    /**
     * Enable or disable tracking on specific platforms
     * @param enabled Whether tracking should be enabled
     * @param platforms Set of platforms to update
     */
    fun setTrackingEnabled(enabled: Boolean, platforms: Set<TrackingPlatform>)

    /**
     * Log event without parameters to specific platforms
     */
    fun logEvent(
        eventName: String,
        platforms: Set<TrackingPlatform> = TrackingPlatform.firebaseBytebrew,
    ) {
        logEvent(eventName, null, platforms)
    }

    /**
     * Set multiple user properties on specific platforms
     */
    fun setUserProperties(properties: Map<String, String>, platforms: Set<TrackingPlatform>) {
        properties.forEach { (key, value) ->
            setUserProperty(key, value, platforms)
        }
    }

    // ========================================
    // AD COUNTER TRACKING METHODS
    // ========================================

    /**
     * Increment interstitial ads count and sync to platforms
     * Called from AdManage module when interstitial ad is displayed
     */
    fun incrementInterAdsCount(platforms: Set<TrackingPlatform> = TrackingPlatform.firebaseBytebrew)

    /**
     * Increment rewarded ads count and sync to platforms
     * Called from AdManage module when rewarded ad is displayed
     */
    fun incrementRewardedAdsCount(platforms: Set<TrackingPlatform> = TrackingPlatform.firebaseBytebrew)

    /**
     * Increment native ads count and sync to platforms
     * Called from AdManage module when native ad is displayed
     */
    fun incrementNativeAdsCount(platforms: Set<TrackingPlatform> = TrackingPlatform.firebaseBytebrew)

    /**
     * Increment banner ads count and sync to platforms
     * Called from AdManage module when banner ad is displayed
     */
    fun incrementBannerAdsCount(platforms: Set<TrackingPlatform> = TrackingPlatform.firebaseBytebrew)

    fun logAdRevenueAppsFlyer(
        userId: String,
        currency: String,
        placement: String,
        adSource: String,
        adFormat: String,
        revenue: Long,
    )

    fun testCrashlytics(type: String)

    fun getRemoteConfigString(key: String): String
    fun getRemoteConfigBoolean(key: String): Boolean
}