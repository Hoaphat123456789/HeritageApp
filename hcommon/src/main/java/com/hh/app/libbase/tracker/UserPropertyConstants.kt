package com.hh.app.libbase.tracker

/**
 * Constants for User Properties used across all tracking platforms
 * Based on the requirements from the user properties table
 */
object UserPropertyConstants {
    
    // ========================================
    // CORE USER IDENTITY
    // ========================================
    
    /**
     * ID trong app của user (dù có uninstall tái lại vẫn không đổi, chỉ thay đổi khi đổi server)
     */
    const val USER_ID = "user_id"
    
    /**
     * ID appsflyer của user
     */
    const val APPSFLYER_ID = "appsflyer_id"
    
    // ========================================
    // TIME-BASED PROPERTIES
    // ========================================
    
    /**
     * Thời điểm user mở game lần đầu tiên (dù có uninstall tái lại vẫn không đổi)
     */
    const val CREATED_TIMESTAMP = "created_timestamp"
    
    /**
     * Tổng thời gian online của user tính từ first open đến hiện tại, đơn vị seconds
     */
    const val ONLINE_TIME = "online_time"
    
    // ========================================
    // AD INTERACTION COUNTERS
    // ========================================
    
    /**
     * Số inter ads user đã xem
     */
    const val INTER_ADS = "inter_ads"
    
    /**
     * Số rewarded ads user đã xem
     */
    const val REWARDED_ADS = "rewarded_ads"
    
    /**
     * Số native ads user đã xem
     */
    const val NATIVE_ADS = "native_ads"
    
    /**
     * Số banner ads user đã xem
     */
    const val BANNER_ADS = "banner_ads"
    
    // ========================================
    // APP-SPECIFIC PROPERTIES
    // ========================================
    
    /**
     * App version
     */
    const val APP_VERSION = "app_version"
    
    /**
     * Platform (android/ios)
     */
    const val PLATFORM = "platform"
    
    /**
     * User level in game/app
     */
    const val USER_LEVEL = "user_level"
    
    /**
     * User type (free/premium/vip)
     */
    const val USER_TYPE = "user_type"
    
    /**
     * First session date
     */
    const val FIRST_SESSION_DATE = "first_session_date"
    
    /**
     * Last session date
     */
    const val LAST_SESSION_DATE = "last_session_date"
    
    /**
     * Total sessions count
     */
    const val TOTAL_SESSIONS = "total_sessions"
    
    // ========================================
    // HELPER METHODS FOR TYPE CONVERSION
    // ========================================
    
    /**
     * Get all ad counter property names
     */
    fun getAdCounterProperties(): List<String> {
        return listOf(INTER_ADS, REWARDED_ADS, NATIVE_ADS, BANNER_ADS)
    }
    
    /**
     * Get all time-based property names
     */
    fun getTimeBasedProperties(): List<String> {
        return listOf(CREATED_TIMESTAMP, ONLINE_TIME, FIRST_SESSION_DATE, LAST_SESSION_DATE)
    }
    
    /**
     * Get all core identity property names
     */
    fun getCoreIdentityProperties(): List<String> {
        return listOf(USER_ID, APPSFLYER_ID)
    }
    
    /**
     * Validate if property is a counter (should be Int)
     */
    fun isCounterProperty(propertyName: String): Boolean {
        return propertyName in getAdCounterProperties() || propertyName == TOTAL_SESSIONS || propertyName == USER_LEVEL
    }
    
    /**
     * Validate if property is timestamp (should be Long)
     */
    fun isTimestampProperty(propertyName: String): Boolean {
        return propertyName in getTimeBasedProperties()
    }
} 