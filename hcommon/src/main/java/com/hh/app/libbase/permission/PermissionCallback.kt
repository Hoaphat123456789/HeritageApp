package com.hh.app.libbase.permission

/**
 * Interface for simplified permission handling with consolidated callbacks
 */
interface PermissionCallback {
    /**
     * Called when all requested permissions are granted
     */
    fun onPermissionGranted() {}
    
    /**
     * Called when at least one of the requested permissions is denied
     * @param deniedPermissions List of denied permissions that can be requested again
     * @param permanentlyDeniedPermissions List of permanently denied permissions that require app settings
     */
    fun onPermissionDenied(
        deniedPermissions: List<String>,
        permanentlyDeniedPermissions: List<String>
    ) {}
    
    /**
     * Called when an error occurs during permission handling
     */
    fun onPermissionError(error: String) {}
}

/**
 * Builder pattern for creating PermissionCallback instances
 */
class PermissionCallbackBuilder {
    private var onGranted: (() -> Unit)? = null
    private var onDenied: ((List<String>, List<String>) -> Unit)? = null
    private var onError: ((String) -> Unit)? = null
    
    /**
     * Set the callback for when all permissions are granted
     */
    fun onGranted(callback: () -> Unit): PermissionCallbackBuilder {
        onGranted = callback
        return this
    }
    
    /**
     * Set the callback for when at least one permission is denied
     */
    fun onDenied(callback: (List<String>, List<String>) -> Unit): PermissionCallbackBuilder {
        onDenied = callback
        return this
    }
    
    /**
     * Set the callback for when an error occurs
     */
    fun onError(callback: (String) -> Unit): PermissionCallbackBuilder {
        onError = callback
        return this
    }
    
    /**
     * Build the PermissionCallback
     */
    fun build(): PermissionCallback {
        return object : PermissionCallback {
            override fun onPermissionGranted() {
                onGranted?.invoke()
            }
            
            override fun onPermissionDenied(
                deniedPermissions: List<String>,
                permanentlyDeniedPermissions: List<String>
            ) {
                onDenied?.invoke(deniedPermissions, permanentlyDeniedPermissions)
            }
            
            override fun onPermissionError(error: String) {
                onError?.invoke(error)
            }
        }
    }
} 