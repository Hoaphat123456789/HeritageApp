# Permission System

## Các tính năng chính

- Hỗ trợ hiển thị rationale dialogs.
- Cung cấp các helper methods để điều hướng đến app settings.
- Định nghĩa sẵn các common permission groups.
- Cung cấp các extension functions.
- **Hỗ trợ đầy đủ Android 13+** với các granular media permissions và notification permission.

## Hỗ trợ Android 13+

1. **Notification Permission**:

2. **Granular Media Permissions**:
     - `READ_MEDIA_IMAGES`
     - `READ_MEDIA_VIDEO`
     - `READ_MEDIA_AUDIO`
   - Fall back về `READ_EXTERNAL_STORAGE` trên các phiên bản Android cũ hơn.

3. **Các Android 13 permissions khác**:
   - Hỗ trợ permission `NEARBY_WIFI_DEVICES`.
   - Hỗ trợ permission `BODY_SENSORS_BACKGROUND`.

## Demo

### Basic Permission Request

```kotlin
// Sử dụng extension function
requestPermissions(
    permissions = PermissionGroups.LOCATION,
    rationaleTitle = "Location Permission",
    rationaleMessage = "We need location permission to show your current position",
    callback = permissionCallback {
        onGranted {
            showUserLocation()
        }
        onDenied { deniedPermissions, permanentlyDeniedPermissions ->
            // Xử lý khi permission bị từ chối (denied)
            if (permanentlyDeniedPermissions.isNotEmpty()) {
                showSettingsPermissionDialog(
                    "Permission Required",
                    "Please grant location permission in settings"
                )
            }
        }
    }
)
```

### Request Notification Permission (Android 13+)

```kotlin
requestNotificationPermission(
    rationaleTitle = "Notification Permission",
    rationaleMessage = "We need notification permission to send you important updates",
    callback = permissionCallback {
        onGranted {
            enableNotifications()
        }
        onDenied { _, permanentlyDeniedPermissions ->
            if (permanentlyDeniedPermissions.isNotEmpty()) {
                // Hiển thị dialog để mở notification settings
                showSettingsPermissionDialog(
                    "Notification Permission Required",
                    "Please enable notifications in settings",
                    onPositive = {
                        openNotificationSettings() // Mở trực tiếp notification settings
                    }
                )
            }
        }
    }
)
```

### Request Media Permissions

```kotlin
requestMediaPermissions(
    mediaTypes = listOf(MediaType.IMAGES, MediaType.VIDEO),
    rationaleTitle = "Media Access",
    rationaleMessage = "We need access to your photos and videos to upload content",
    callback = permissionCallback {
        onGranted {
            openMediaPicker()
        }
    }
)
```

### Sử dụng PermissionHandler trực tiếp

```kotlin
val permissionHandler = PermissionHandler.from(this)

if (permissionHandler.checkPermissions(PermissionGroups.CAMERA)) {
    openCamera()
} else {
    // Request camera permission
    permissionHandler.requestPermissions(
        permissions = PermissionGroups.CAMERA,
        rationaleTitle = "Camera Permission",
        rationaleMessage = "We need camera permission to take photos",
        callback = object : PermissionCallback {
            override fun onPermissionGranted() {
                openCamera()
            }
            
            override fun onPermissionDenied(
                deniedPermissions: List<String>,
                permanentlyDeniedPermissions: List<String>
            ) {
                if (permanentlyDeniedPermissions.isNotEmpty()) {
                    permissionHandler.showSettingsDialog(
                        "Permission Required",
                        "Please grant camera permission in settings"
                    )
                } else {
                    showToast("Camera permission is required")
                }
            }
        }
    )
}
```

### Pre-defined Permission Groups

```kotlin
// Location permissions
PermissionGroups.LOCATION

// Storage permissions (tự động xử lý tương thích với Android 13+)
PermissionGroups.STORAGE

// Granular media access (Android 13+)
PermissionGroups.IMAGES
PermissionGroups.VIDEOS
PermissionGroups.AUDIO

// Notification permission (Android 13+)
PermissionGroups.NOTIFICATIONS

// Camera permission
PermissionGroups.CAMERA

// Microphone permission
PermissionGroups.MICROPHONE

```