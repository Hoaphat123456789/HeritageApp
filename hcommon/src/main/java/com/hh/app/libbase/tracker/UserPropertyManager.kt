package com.hh.app.libbase.tracker

import com.hh.app.libbase.local.AppCommonPrefs
import com.hh.app.libbase.local.LocalStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manager class để quản lý user properties state và persistence
 * Dùng để store/retrieve counters, timestamps và user data
 */
@Singleton
class UserPropertyManager @Inject constructor(
    private val localStore: LocalStore,
    private val appCommonPrefs: AppCommonPrefs
) {
    
    companion object {
        private const val TAG = "UserPropertyManager"
        
        // Prefix for user property keys in LocalStore
        private const val USER_PROP_PREFIX = "user_prop_"
        
        // Default values
        private const val DEFAULT_INT_VALUE = 0
        private const val DEFAULT_LONG_VALUE = 0L
        private const val DEFAULT_STRING_VALUE = ""
    }
    
    // ========================================
    // 📊 AD COUNTERS MANAGEMENT
    // ========================================
    
    /**
     * Get current interstitial ads count
     */
    suspend fun getInterAdsCount(): Int {
        return getIntProperty(UserPropertyConstants.INTER_ADS)
    }
    
    /**
     * Increment interstitial ads count
     */
    suspend fun incrementInterAdsCount(): Int {
        val newCount = getInterAdsCount() + 1
        setIntProperty(UserPropertyConstants.INTER_ADS, newCount)
        return newCount
    }
    
    /**
     * Get current rewarded ads count
     */
    suspend fun getRewardedAdsCount(): Int {
        return getIntProperty(UserPropertyConstants.REWARDED_ADS)
    }
    
    /**
     * Increment rewarded ads count
     */
    suspend fun incrementRewardedAdsCount(): Int {
        val newCount = getRewardedAdsCount() + 1
        setIntProperty(UserPropertyConstants.REWARDED_ADS, newCount)
        return newCount
    }
    
    /**
     * Get current native ads count
     */
    suspend fun getNativeAdsCount(): Int {
        return getIntProperty(UserPropertyConstants.NATIVE_ADS)
    }
    
    /**
     * Increment native ads count
     */
    suspend fun incrementNativeAdsCount(): Int {
        val newCount = getNativeAdsCount() + 1
        setIntProperty(UserPropertyConstants.NATIVE_ADS, newCount)
        return newCount
    }
    
    /**
     * Get current banner ads count
     */
    suspend fun getBannerAdsCount(): Int {
        return getIntProperty(UserPropertyConstants.BANNER_ADS)
    }
    
    /**
     * Increment banner ads count
     */
    suspend fun incrementBannerAdsCount(): Int {
        val newCount = getBannerAdsCount() + 1
        setIntProperty(UserPropertyConstants.BANNER_ADS, newCount)
        return newCount
    }
    
    // ========================================
    // ⏰ TIME MANAGEMENT
    // ========================================
    
    /**
     * Get created timestamp
     */
    suspend fun getCreatedTimestamp(): Long {
        return getLongProperty(UserPropertyConstants.CREATED_TIMESTAMP)
    }
    
    /**
     * Set created timestamp (chỉ gọi 1 lần)
     */
    suspend fun setCreatedTimestamp(timestamp: Long = System.currentTimeMillis()) {
        // Chỉ set nếu chưa có giá trị (first time)
        val current = getCreatedTimestamp()
        if (current == DEFAULT_LONG_VALUE) {
            setLongProperty(UserPropertyConstants.CREATED_TIMESTAMP, timestamp)
        }
    }
    
    /**
     * Get total online time in seconds
     */
    suspend fun getOnlineTime(): Long {
        return getLongProperty(UserPropertyConstants.ONLINE_TIME)
    }
    
    /**
     * Update online time
     */
    suspend fun updateOnlineTime(additionalSeconds: Long) {
        val currentTime = getOnlineTime()
        val newTime = currentTime + additionalSeconds
        setLongProperty(UserPropertyConstants.ONLINE_TIME, newTime)
    }

    /**
     * Calculate and update online time based on created timestamp
     * Gọi mỗi lần app launch để cập nhật online time
     */
    suspend fun updateOnlineTimeFromCreated() {
        val createdTimestamp = getCreatedTimestamp()
        if (createdTimestamp > 0) {
            val currentTime = System.currentTimeMillis()
            val totalOnlineTimeSeconds = (currentTime - createdTimestamp) / 1000
            setLongProperty(UserPropertyConstants.ONLINE_TIME, totalOnlineTimeSeconds)
        }
    }
    
    /**
     * Set absolute online time
     */
    suspend fun setOnlineTime(totalSeconds: Long) {
        setLongProperty(UserPropertyConstants.ONLINE_TIME, totalSeconds)
    }
    
    // ========================================
    // 👤 USER IDENTITY MANAGEMENT
    // ========================================
    
    /**
     * Get app user ID
     */
    suspend fun getAppUserId(): String {
        return getStringProperty(UserPropertyConstants.USER_ID)
    }
    
    /**
     * Set app user ID
     */
    suspend fun setAppUserId(userId: String) {
        setStringProperty(UserPropertyConstants.USER_ID, userId)
    }
    
    /**
     * Get AppsFlyer ID
     */
    suspend fun getAppsFlyerId(): String {
        return getStringProperty(UserPropertyConstants.APPSFLYER_ID)
    }
    
    /**
     * Set AppsFlyer ID
     */
    suspend fun setAppsFlyerId(appsflyerId: String) {
        setStringProperty(UserPropertyConstants.APPSFLYER_ID, appsflyerId)
    }
    
    // ========================================
    // 📱 SESSION MANAGEMENT
    // ========================================
    
    /**
     * Get total sessions count
     */
    suspend fun getTotalSessions(): Int {
        return getIntProperty(UserPropertyConstants.TOTAL_SESSIONS)
    }
    
    /**
     * Increment session count
     */
    suspend fun incrementSessionCount(): Int {
        val newCount = getTotalSessions() + 1
        setIntProperty(UserPropertyConstants.TOTAL_SESSIONS, newCount)
        
        // Update last session date
        setLongProperty(UserPropertyConstants.LAST_SESSION_DATE, System.currentTimeMillis())
        
        return newCount
    }
    
    /**
     * Initialize first session (call only once from tutorial completion)
     */
    suspend fun initializeFirstSession() {
        val currentTime = System.currentTimeMillis()
        
        setCreatedTimestamp(currentTime)
        setLongProperty(UserPropertyConstants.FIRST_SESSION_DATE, currentTime)
        setIntProperty(UserPropertyConstants.TOTAL_SESSIONS, 1)
    }
    
    /**
     * Check if this is first time user (tutorial not completed)
     */
    suspend fun isFirstTimeUser(): Boolean {
        return appCommonPrefs.isFirstTimeUser().first()
    }
    
    /**
     * Mark tutorial as completed
     */
    suspend fun markTutorialCompleted() {
        appCommonPrefs.markTutorialCompleted()
    }
    
    // ========================================
    // 🔧 UTILITY METHODS
    // ========================================
    

    
    /**
     * Get all ad counters as map
     */
    suspend fun getAllAdCounters(): Map<String, Int> {
        return mapOf(
            UserPropertyConstants.INTER_ADS to getInterAdsCount(),
            UserPropertyConstants.REWARDED_ADS to getRewardedAdsCount(),
            UserPropertyConstants.NATIVE_ADS to getNativeAdsCount(),
            UserPropertyConstants.BANNER_ADS to getBannerAdsCount()
        )
    }
    
    /**
     * Reset all ad counters (for testing)
     */
    suspend fun resetAllAdCounters() {
        UserPropertyConstants.getAdCounterProperties().forEach { property ->
            setIntProperty(property, 0)
        }
    }
    
    /**
     * Reset all user properties (for testing/logout)
     */
    suspend fun resetAllUserProperties() {
        UserPropertyConstants.getCoreIdentityProperties().forEach { property ->
            clearProperty(property)
        }
        UserPropertyConstants.getAdCounterProperties().forEach { property ->
            setIntProperty(property, 0)
        }
        UserPropertyConstants.getTimeBasedProperties().forEach { property ->
            setLongProperty(property, 0L)
        }
    }
    
    // ========================================
    // 🗄️ PRIVATE STORAGE METHODS
    // ========================================
    
    private suspend fun getIntProperty(key: String): Int {
        return localStore.getIntValue(USER_PROP_PREFIX + key).first()
    }
    
    private suspend fun setIntProperty(key: String, value: Int) {
        localStore.setIntValue(USER_PROP_PREFIX + key, value)
    }
    
    private suspend fun getLongProperty(key: String): Long {
        return localStore.getLongValue(USER_PROP_PREFIX + key).first()
    }
    
    private suspend fun setLongProperty(key: String, value: Long) {
        localStore.setLongValue(USER_PROP_PREFIX + key, value)
    }
    
    private suspend fun getStringProperty(key: String): String {
        return localStore.getStringValue(USER_PROP_PREFIX + key).first()
    }
    
    private suspend fun setStringProperty(key: String, value: String) {
        localStore.setStringValue(USER_PROP_PREFIX + key, value)
    }
    
    private suspend fun clearProperty(key: String) {
        localStore.clearValue(USER_PROP_PREFIX + key)
    }
    
    // ========================================
    // 🔄 FLOW OBSERVERS (for reactive updates)
    // ========================================
    
    /**
     * Observe ad counters changes
     */
    fun observeAdCounters(): Flow<Map<String, Int>> {
        return combine(
            localStore.getIntValue(USER_PROP_PREFIX + UserPropertyConstants.INTER_ADS),
            localStore.getIntValue(USER_PROP_PREFIX + UserPropertyConstants.REWARDED_ADS),
            localStore.getIntValue(USER_PROP_PREFIX + UserPropertyConstants.NATIVE_ADS),
            localStore.getIntValue(USER_PROP_PREFIX + UserPropertyConstants.BANNER_ADS)
        ) { interAds, rewardedAds, nativeAds, bannerAds ->
            mapOf(
                UserPropertyConstants.INTER_ADS to interAds,
                UserPropertyConstants.REWARDED_ADS to rewardedAds,
                UserPropertyConstants.NATIVE_ADS to nativeAds,
                UserPropertyConstants.BANNER_ADS to bannerAds
            )
        }
    }
    
    /**
     * Observe specific ad counter changes
     */
    fun observeInterAdsCount(): Flow<Int> {
        return localStore.getIntValue(USER_PROP_PREFIX + UserPropertyConstants.INTER_ADS)
    }
    
    fun observeRewardedAdsCount(): Flow<Int> {
        return localStore.getIntValue(USER_PROP_PREFIX + UserPropertyConstants.REWARDED_ADS)
    }
    
    fun observeNativeAdsCount(): Flow<Int> {
        return localStore.getIntValue(USER_PROP_PREFIX + UserPropertyConstants.NATIVE_ADS)
    }
    
    fun observeBannerAdsCount(): Flow<Int> {
        return localStore.getIntValue(USER_PROP_PREFIX + UserPropertyConstants.BANNER_ADS)
    }
    
    /**
     * Observe online time changes
     */
    fun observeOnlineTime(): Flow<Long> {
        return localStore.getLongValue(USER_PROP_PREFIX + UserPropertyConstants.ONLINE_TIME)
    }
    
    /**
     * Observe total sessions changes
     */
    fun observeTotalSessions(): Flow<Int> {
        return localStore.getIntValue(USER_PROP_PREFIX + UserPropertyConstants.TOTAL_SESSIONS)
    }
} 