package com.hh.app.libbase.permission

import android.Manifest
import android.os.Build
import androidx.fragment.app.Fragment

/**
 * Extension functions for working with permissions
 */

/**
 * Check if all permissions in the array are granted
 * @return true if all permissions are granted, false otherwise
 */
fun Fragment.checkPermissions(permissions: Array<String>): Boolean {
    return PermissionHandler.from(this).checkPermissions(permissions)
}

/**
 * Check if a single permission is granted
 * @return true if permission is granted, false otherwise
 */
fun Fragment.hasPermission(permission: String): Boolean {
    return PermissionHandler.from(this).checkPermission(permission)
}

/**
 * Request permissions with simplified callback
 * @param permissions Array of permissions to request
 * @param rationaleTitle Dialog title for rationale
 * @param rationaleMessage Dialog message for rationale
 * @param showRationaleDialog If true, will show rationale dialog when needed
 * @param callback Permission callback
 */
fun Fragment.requestPermissions(
    permissions: Array<String>,
    rationaleTitle: String,
    rationaleMessage: String,
    showRationaleDialog: Boolean = true,
    callback: PermissionCallback
) {
   PermissionHandler.from(this).requestPermissions(
       permissions, rationaleTitle, rationaleMessage, showRationaleDialog, callback
   )
}

/**
 * Request permissions with detailed callback returning PermissionState map
 * @param permissions Array of permissions to request
 * @param rationaleTitle Dialog title for rationale
 * @param rationaleMessage Dialog message for rationale
 * @param showRationaleDialog If true, will show rationale dialog when needed
 * @param callback Detailed callback receiving map of permission to state
 */
fun Fragment.requestPermissionsDetailed(
    permissions: Array<String>,
    rationaleTitle: String,
    rationaleMessage: String,
    showRationaleDialog: Boolean = true,
    callback: (Map<String, PermissionState>) -> Unit
) {
    PermissionHandler.from(this).requestPermissions(
        permissions, rationaleTitle, rationaleMessage, showRationaleDialog, callback
    )
}

/**
 * Request notification permission (Android 13+)
 * On older Android versions, the callback will immediately receive granted status
 */
fun Fragment.requestNotificationPermission(
    rationaleTitle: String,
    rationaleMessage: String,
    callback: PermissionCallback
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        requestPermissions(
            permissions = arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            rationaleTitle = rationaleTitle,
            rationaleMessage = rationaleMessage,
            callback = callback
        )
    } else {
        // Pre-Android 13 doesn't need notification permission
        callback.onPermissionGranted()
    }
}

/**
 * Request media permissions based on type
 * @param mediaTypes List of media types to request access for
 */
fun Fragment.requestMediaPermissions(
    mediaTypes: List<MediaType>,
    rationaleTitle: String,
    rationaleMessage: String,
    callback: PermissionCallback
) {
    val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        // Use granular permissions on Android 13+
        mediaTypes.map { mediaType ->
            when (mediaType) {
                MediaType.IMAGES -> Manifest.permission.READ_MEDIA_IMAGES
                MediaType.VIDEO -> Manifest.permission.READ_MEDIA_VIDEO
                MediaType.AUDIO -> Manifest.permission.READ_MEDIA_AUDIO
            }
        }.toTypedArray()
    } else {
        // Use storage permission on older versions
        arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
    
    requestPermissions(
        permissions = permissions,
        rationaleTitle = rationaleTitle,
        rationaleMessage = rationaleMessage,
        callback = callback
    )
}

/**
 * Show settings dialog when permissions are permanently denied
 * @param title Dialog title
 * @param message Dialog message
 * @param onPositive Callback when user chooses to go to settings
 * @param onNegative Callback when user cancels
 */
fun Fragment.showSettingsPermissionDialog(
    title: String,
    message: String,
    onPositive: (() -> Unit)? = null,
    onNegative: (() -> Unit)? = null
) {
    PermissionHandler.from(this).showSettingsDialog(title, message, onPositive, onNegative)
}

/**
 * Show system settings dialog (e.g. for location)
 * @param title Dialog title
 * @param message Dialog message
 */
fun Fragment.showSystemSettingsDialog(
    title: String,
    message: String
) {
    PermissionHandler.from(this).showSystemSettingsDialog(title, message)
}

/**
 * Open app settings screen
 */
fun Fragment.openAppSettings() {
    PermissionHandler.from(this).openAppSettings()
}

/**
 * Open notification settings screen (Android 8.0+)
 * For older versions, opens app settings
 */
fun Fragment.openNotificationSettings() {
    PermissionHandler.from(this).openNotificationSettings()
}

/**
 * Create a PermissionCallback with a builder pattern
 */
fun permissionCallback(init: PermissionCallbackBuilder.() -> Unit): PermissionCallback {
    return PermissionCallbackBuilder().apply(init).build()
}


/**
 * Media types for requesting granular media permissions
 */
enum class MediaType {
    IMAGES,
    VIDEO,
    AUDIO
} 