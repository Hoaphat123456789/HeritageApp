package com.hh.app.libbase.permission

import android.Manifest
import android.os.Build

/**
 * Utility class containing commonly used permission groups
 */
object PermissionGroups {
    /**
     * Permissions for accessing location (fine and coarse)
     */
    val LOCATION = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    /**
     * Permissions for accessing storage (optimized for Android version)
     * - For Android 13+: Uses the new granular media permissions
     * - For older versions: Uses the traditional storage permissions
     */
    val STORAGE = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_AUDIO
        )
    } else {
        arrayOf(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
    }

    /**
     * Permissions for camera
     */
    val CAMERA = arrayOf(
        Manifest.permission.CAMERA
    )

    /**
     * Permissions for microphone
     */
    val MICROPHONE = arrayOf(
        Manifest.permission.RECORD_AUDIO
    )

    /**
     * Permissions for contacts
     */
    val CONTACTS = arrayOf(
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.WRITE_CONTACTS
    )

    /**
     * Permissions for phone state
     */
    val PHONE = arrayOf(
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.CALL_PHONE
    )

    /**
     * Permissions for SMS
     */
    val SMS = arrayOf(
        Manifest.permission.SEND_SMS,
        Manifest.permission.RECEIVE_SMS,
        Manifest.permission.READ_SMS
    )

    /**
     * Permissions for calendar
     */
    val CALENDAR = arrayOf(
        Manifest.permission.READ_CALENDAR,
        Manifest.permission.WRITE_CALENDAR
    )
    
    /**
     * Permission for notifications (Android 13+)
     * Returns an empty array for older Android versions
     */
    val NOTIFICATIONS = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(Manifest.permission.POST_NOTIFICATIONS)
    } else {
        emptyArray()
    }
    
    /**
     * Permission for nearby WiFi devices without location (Android 13+)
     * Returns an empty array for older Android versions
     */
    val NEARBY_WIFI = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(Manifest.permission.NEARBY_WIFI_DEVICES)
    } else {
        emptyArray()
    }
    
    /**
     * Permission for body sensors in background (Android 13+)
     * Returns an empty array for older Android versions
     */
    val BODY_SENSORS_BACKGROUND = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(Manifest.permission.BODY_SENSORS_BACKGROUND)
    } else {
        emptyArray()
    }
    
    /**
     * Permissions for images only (Android 13+)
     * Falls back to READ_EXTERNAL_STORAGE for older versions
     */
    val IMAGES = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
    } else {
        arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
    
    /**
     * Permissions for videos only (Android 13+)
     * Falls back to READ_EXTERNAL_STORAGE for older versions
     */
    val VIDEOS = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(Manifest.permission.READ_MEDIA_VIDEO)
    } else {
        arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
    
    /**
     * Permissions for audio only (Android 13+)
     * Falls back to READ_EXTERNAL_STORAGE for older versions
     */
    val AUDIO = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(Manifest.permission.READ_MEDIA_AUDIO)
    } else {
        arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
} 