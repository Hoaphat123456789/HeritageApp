package com.hh.app.libbase.permission

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment

/**
 * Sealed class representing various permission states
 */
sealed class PermissionState {
    object Granted : PermissionState()
    object Denied : PermissionState()
    object PermanentlyDenied : PermissionState()
    data class Error(val message: String) : PermissionState()
}

/**
 * Class that handles all permission-related operations following Android official guidelines
 */
class PermissionHandler private constructor(
    private val fragment: Fragment?,
    private val activity: androidx.fragment.app.FragmentActivity?,
) {
    // Callbacks
    private var permissionDetailCallback: ((Map<String, PermissionState>) -> Unit)? = null
    private var permissionSimpleCallback: PermissionCallback? = null

    // Context helper
    private val context: Context
        get() = fragment?.requireContext() ?: activity!!

    // Activity helper for startActivity
    private val activityForStart: androidx.fragment.app.FragmentActivity
        get() = fragment?.requireActivity() ?: activity!!

    // Permission launcher using ActivityResultContracts
    private val permissionLauncher: ActivityResultLauncher<Array<String>> = when {
        fragment != null -> fragment.registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            handlePermissionResult(permissions)
        }

        activity != null -> activity.registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            handlePermissionResult(permissions)
        }

        else -> throw IllegalStateException("Either fragment or activity must be provided")
    }

    // Constructor for Fragment (keep backward compatibility)
    constructor(fragment: Fragment) : this(fragment, null)

    // Constructor for Activity
    constructor(activity: androidx.fragment.app.FragmentActivity) : this(null, activity)

    /**
     * Handle permission result following Android guidelines
     */
    private fun handlePermissionResult(permissionsResult: Map<String, Boolean>) {
        val permissionStates = mutableMapOf<String, PermissionState>()
        val deniedPermissions = mutableListOf<String>()
        val permanentlyDeniedPermissions = mutableListOf<String>()

        permissionsResult.forEach { (permission, isGranted) ->
            if (isGranted) {
                permissionStates[permission] = PermissionState.Granted
            } else {
                // Check if permanently denied
                val shouldShowRationale = when {
                    fragment != null -> fragment.shouldShowRequestPermissionRationale(permission)
                    activity != null -> ActivityCompat.shouldShowRequestPermissionRationale(
                        activity,
                        permission
                    )

                    else -> false
                }

                if (shouldShowRationale) {
                    // User denied but can show rationale = temporarily denied
                    permissionStates[permission] = PermissionState.Denied
                    deniedPermissions.add(permission)
                } else {
                    // Cannot show rationale = permanently denied (user selected "Don't ask again")
                    permissionStates[permission] = PermissionState.PermanentlyDenied
                    permanentlyDeniedPermissions.add(permission)
                }
            }
        }

        // Handle callbacks
        permissionDetailCallback?.invoke(permissionStates)
        permissionSimpleCallback?.let { callback ->
            if (deniedPermissions.isEmpty() && permanentlyDeniedPermissions.isEmpty()) {
                callback.onPermissionGranted()
            } else {
                callback.onPermissionDenied(deniedPermissions, permanentlyDeniedPermissions)
            }
        }
    }

    /**
     * Check if permission is granted
     */
    fun checkPermission(permission: String): Boolean {
        return ActivityCompat.checkSelfPermission(
            context,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Check if all permissions are granted
     */
    fun checkPermissions(permissions: Array<String>): Boolean {
        return permissions.all { checkPermission(it) }
    }

    /**
     * Check if should show rationale for permission
     */
    fun shouldShowRationale(permission: String): Boolean {
        return when {
            fragment != null -> fragment.shouldShowRequestPermissionRationale(permission)
            activity != null -> ActivityCompat.shouldShowRequestPermissionRationale(
                activity,
                permission
            )

            else -> false
        }
    }

    /**
     * Check if permission is permanently denied
     * Note: This only works accurately after a permission has been requested and denied
     */
    fun isPermanentlyDenied(permission: String): Boolean {
        return !checkPermission(permission) && !shouldShowRationale(permission)
    }

    /**
     * Request permissions with detailed callback - follows official Android flow
     */
    fun requestPermissions(
        permissions: Array<String>,
        rationaleTitle: String? = null,
        rationaleMessage: String? = null,
        showRationaleDialog: Boolean = true,
        callback: (Map<String, PermissionState>) -> Unit,
    ) {
        this.permissionDetailCallback = callback
        this.permissionSimpleCallback = null
        handlePermissionRequest(permissions, rationaleTitle, rationaleMessage, showRationaleDialog)
    }

    /**
     * Request permissions with simple callback - follows official Android flow
     */
    fun requestPermissions(
        permissions: Array<String>,
        rationaleTitle: String? = null,
        rationaleMessage: String? = null,
        showRationaleDialog: Boolean = true,
        callback: PermissionCallback,
    ) {
        this.permissionSimpleCallback = callback
        this.permissionDetailCallback = null
        handlePermissionRequest(permissions, rationaleTitle, rationaleMessage, showRationaleDialog)
    }

    /**
     * Internal method implementing the official Android permission flow
     */
    private fun handlePermissionRequest(
        permissions: Array<String>,
        rationaleTitle: String? = null,
        rationaleMessage: String? = null,
        showRationaleDialog: Boolean = true,
    ) {
        // Step 1: Filter permissions that need to be requested
        val permissionsToRequest = permissions.filter { !checkPermission(it) }.toTypedArray()

        // If all permissions are already granted
        if (permissionsToRequest.isEmpty()) {
            val grantedMap = permissions.associateWith { PermissionState.Granted }
            permissionDetailCallback?.invoke(grantedMap)
            permissionSimpleCallback?.onPermissionGranted()
            return
        }

        // Handle Android 13+ special cases
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            handleAndroid13Permissions(
                permissionsToRequest,
                rationaleTitle,
                rationaleMessage,
                showRationaleDialog
            )
        } else {
            processPermissionRequest(
                permissionsToRequest,
                rationaleTitle,
                rationaleMessage,
                showRationaleDialog
            )
        }
    }

    /**
     * Handle Android 13+ permission special cases
     */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun handleAndroid13Permissions(
        permissions: Array<String>,
        rationaleTitle: String? = null,
        rationaleMessage: String? = null,
        showRationaleDialog: Boolean = true,
    ) {
        // For now, use same flow but can be extended for special handling
        processPermissionRequest(permissions, rationaleTitle, rationaleMessage, showRationaleDialog)
    }

    /**
     * Process permission request following official Android flow:
     * 1. Check if already granted
     * 2. Check if should show rationale
     * 3. Request permission
     */
    private fun processPermissionRequest(
        permissions: Array<String>,
        rationaleTitle: String? = null,
        rationaleMessage: String? = null,
        showRationaleDialog: Boolean = true,
    ) {
        // Check if any permissions need rationale
        val shouldShowRationale = permissions.any { shouldShowRationale(it) }

        if (shouldShowRationale && rationaleTitle != null && rationaleMessage != null && showRationaleDialog) {
            // Show rationale dialog first
            showRationaleDialog(
                rationaleTitle,
                rationaleMessage,
                onPositive = { launchPermissionRequest(permissions) },
                onNegative = {
                    // User declined rationale
                    val deniedMap = permissions.associateWith { PermissionState.Denied }
                    permissionDetailCallback?.invoke(deniedMap)
                    permissionSimpleCallback?.onPermissionDenied(permissions.toList(), emptyList())
                }
            )
        } else {
            // Request permissions directly
            launchPermissionRequest(permissions)
        }
    }

    /**
     * Launch permission request using ActivityResultLauncher
     */
    private fun launchPermissionRequest(permissions: Array<String>) {
        permissionLauncher.launch(permissions)
    }

    /**
     * Show rationale dialog explaining why permission is needed
     */
    private fun showRationaleDialog(
        title: String,
        message: String,
        onPositive: () -> Unit,
        onNegative: () -> Unit,
    ) {
        val dialog = AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(android.R.string.ok) { _, _ -> onPositive() }
            .setNegativeButton(android.R.string.cancel) { dialog, _ ->
                dialog.dismiss()
                onNegative()
            }
            .setCancelable(false)
            .create()

        dialog.show()
    }

    /**
     * Show settings dialog for permanently denied permissions
     */
    fun showSettingsDialog(
        title: String,
        message: String,
        onPositive: (() -> Unit)? = null,
        onNegative: (() -> Unit)? = null,
    ) {
        val dialog = AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Settings") { _, _ ->
                openAppSettings()
                onPositive?.invoke()
            }
            .setNegativeButton(android.R.string.cancel) { dialog, _ ->
                dialog.dismiss()
                onNegative?.invoke()
            }
            .create()

        dialog.show()
    }

    /**
     * Open app settings screen
     */
    fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        val uri = Uri.fromParts("package", activityForStart.packageName, null)
        intent.data = uri
        activityForStart.startActivity(intent)
    }

    /**
     * Open notification settings (Android 8.0+)
     */
    fun openNotificationSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            intent.putExtra(Settings.EXTRA_APP_PACKAGE, activityForStart.packageName)
            activityForStart.startActivity(intent)
        } else {
            openAppSettings()
        }
    }

    /**
     * Show system settings dialog (like GPS settings)
     */
    fun showSystemSettingsDialog(
        title: String,
        message: String,
        settingsIntent: Intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS),
    ) {
        val dialog = AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Settings") { _, _ ->
                activityForStart.startActivity(settingsIntent)
            }
            .setNegativeButton(android.R.string.cancel) { dialog, _ ->
                dialog.dismiss()
            }
            .create()

        dialog.show()
    }

    companion object {
        /**
         * Factory method for Fragment
         */
        fun from(fragment: Fragment): PermissionHandler {
            return PermissionHandler(fragment)
        }

        /**
         * Factory method for Activity
         */
        fun from(activity: androidx.fragment.app.FragmentActivity): PermissionHandler {
            return PermissionHandler(activity)
        }

        /**
         * Quick permission check without creating PermissionHandler instance
         */
        fun checkPermission(context: Context, permission: String): Boolean {
            return ActivityCompat.checkSelfPermission(
                context,
                permission
            ) == PackageManager.PERMISSION_GRANTED
        }

        /**
         * Quick multiple permissions check
         */
        fun checkPermissions(context: Context, permissions: Array<String>): Boolean {
            return permissions.all {
                ActivityCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
        }
    }
} 