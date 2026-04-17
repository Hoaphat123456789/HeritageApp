package com.hh.app.libbase.tracker

/**
 * Convenience extension functions for common tracking platform combinations.
 * All methods now require explicit platform specification.
 */

// ========================================
// COMMON PLATFORM COMBINATIONS
// ========================================

/**
 * Track to all platforms (Firebase + AppsFlyer + ByteBrew)
 */
fun ITrackingProvider.logEventToAll(eventName: String, params: Map<String, Any>? = null) {
    logEvent(eventName, params, TrackingPlatform.all)
}

/**
 * Track to analytics platforms (Firebase + Bytebrew) - Most common for game analytics
 */
fun ITrackingProvider.logEventToAnalytics(eventName: String, params: Map<String, Any>? = null) {
    logEvent(eventName, params, TrackingPlatform.firebaseBytebrew)
}

/**
 * Track to attribution platforms (Firebase + AppsFlyer) - For marketing campaigns
 */
fun ITrackingProvider.logEventToAttribution(eventName: String, params: Map<String, Any>? = null) {
    logEvent(eventName, params, TrackingPlatform.firebaseAppsflyer)
}

// ========================================
// SINGLE PLATFORM SHORTCUTS
// ========================================

/**
 * Track to Firebase only - Standard app analytics
 */
fun ITrackingProvider.logEventToFirebase(eventName: String, params: Map<String, Any>? = null) {
    logEvent(eventName, params, TrackingPlatform.firebase)
}

/**
 * Track to AppsFlyer only - Marketing attribution
 */
fun ITrackingProvider.logEventToAppsFlyer(eventName: String, params: Map<String, Any>? = null) {
    logEvent(eventName, params, TrackingPlatform.appsflyer)
}

/**
 * Track to Bytebrew only - Game analytics
 */
fun ITrackingProvider.logEventToBytebrew(eventName: String, params: Map<String, Any>? = null) {
    logEvent(eventName, params, TrackingPlatform.bytebrew)
}

// ========================================
// CONVENIENCE OVERLOADS - Single Parameter
// ========================================

/**
 * Single parameter convenience methods
 */
fun ITrackingProvider.logEventToAll(eventName: String, key: String, value: Any) {
    logEvent(eventName, mapOf(key to value), TrackingPlatform.all)
}

fun ITrackingProvider.logEventToAnalytics(eventName: String, key: String, value: Any) {
    logEvent(eventName, mapOf(key to value), TrackingPlatform.firebaseBytebrew)
}

fun ITrackingProvider.logEventToAttribution(eventName: String, key: String, value: Any) {
    logEvent(eventName, mapOf(key to value), TrackingPlatform.firebaseAppsflyer)
}

fun ITrackingProvider.logEventToFirebase(eventName: String, key: String, value: Any) {
    logEvent(eventName, mapOf(key to value), TrackingPlatform.firebase)
}

fun ITrackingProvider.logEventToAppsFlyer(eventName: String, key: String, value: Any) {
    logEvent(eventName, mapOf(key to value), TrackingPlatform.appsflyer)
}

fun ITrackingProvider.logEventToBytebrew(eventName: String, key: String, value: Any) {
    logEvent(eventName, mapOf(key to value), TrackingPlatform.bytebrew)
}

// ========================================
// USER MANAGEMENT SHORTCUTS
// ========================================

/**
 * Set user ID on all platforms
 */
fun ITrackingProvider.setUserIdToAll(userId: String) {
    setUserId(userId, TrackingPlatform.all)
}

/**
 * Set user ID on analytics platforms only
 */
fun ITrackingProvider.setUserIdToAnalytics(userId: String) {
    setUserId(userId, TrackingPlatform.firebaseBytebrew)
}

/**
 * Set user property on all platforms
 */
fun ITrackingProvider.setUserPropertyToAll(key: String, value: String) {
    setUserProperty(key, value, TrackingPlatform.all)
}

/**
 * Set user property on analytics platforms only
 */
fun ITrackingProvider.setUserPropertyToAnalytics(key: String, value: String) {
    setUserProperty(key, value, TrackingPlatform.firebaseBytebrew)
}

// ========================================
// TRACKING CONTROL SHORTCUTS
// ========================================

/**
 * Enable/disable tracking on all platforms
 */
fun ITrackingProvider.setTrackingEnabledToAll(enabled: Boolean) {
    setTrackingEnabled(enabled, TrackingPlatform.all)
}

/**
 * Enable/disable tracking on analytics platforms only
 */
fun ITrackingProvider.setTrackingEnabledToAnalytics(enabled: Boolean) {
    setTrackingEnabled(enabled, TrackingPlatform.firebaseBytebrew)
} 