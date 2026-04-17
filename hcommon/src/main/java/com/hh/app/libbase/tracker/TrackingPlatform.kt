package com.hh.app.libbase.tracker

/**
 * Enum defining available tracking platforms and common combinations
 */
enum class TrackingPlatform {
    FIREBASE,
    APPSFLYER,
    BYTEBREW;

    companion object {
        /**
         * All platforms
         */
        val all = setOf(FIREBASE, APPSFLYER, BYTEBREW)

        /**
         * Analytics platforms (Firebase + Bytebrew)
         */
        val firebaseBytebrew = setOf(FIREBASE, BYTEBREW)

        /**
         * Attribution platforms (Firebase + AppsFlyer)
         */
        val firebaseAppsflyer = setOf(FIREBASE, APPSFLYER)

        /**
         * Game analytics (Bytebrew only)
         */
        val bytebrew = setOf(BYTEBREW)

        /**
         * Standard analytics (Firebase only)
         */
        val firebase = setOf(FIREBASE)

        /**
         * Marketing attribution (AppsFlyer only)
         */
        val appsflyer = setOf(APPSFLYER)
    }
} 