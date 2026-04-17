package com.hh.app.libbase.utils

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Environment
import android.provider.OpenableColumns
import android.provider.Settings
import androidx.activity.result.ActivityResultLauncher
import com.hh.app.libbase.common.extension.replaceIllegalFileNameChar
import java.io.File
import java.io.FileOutputStream
import androidx.core.net.toUri

object Utils {
    fun openSettings(activity: Activity, startSettingsLauncher: ActivityResultLauncher<Intent>) {
        val uri = Uri.fromParts("package", activity.packageName, null)
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri)
        startSettingsLauncher.launch(intent)
    }

    fun openApp(url: String, context: Context) {
        val browse = Intent(Intent.ACTION_VIEW, url.toUri())
        context.startActivity(browse)
    }

    fun onSelectFromGalleryResult(activity: Activity, listUri: List<Uri>) =
        listUri.map {
            activity.saveAndGetFilePath(it)
        }

    private fun Activity.saveAndGetFilePath(dataUri: Uri): String? {
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)

        var currentPhotoPath = getFileNameFromUri(this, dataUri)?.let {
            "$storageDir/$it"
        } ?: return null

        // Allow user pick the same file
        var num = 0
        var file = File(currentPhotoPath)
        val fileExtension = file.extension
        while (file.exists()) {
            currentPhotoPath = "${currentPhotoPath.substringBeforeLast(".")}${num++}.$fileExtension"
            file = File(currentPhotoPath)
        }

        currentPhotoPath.let {
            val inputStream = contentResolver.openInputStream(dataUri)
            inputStream?.copyTo(FileOutputStream(currentPhotoPath))
        }
        return currentPhotoPath
    }

    private fun getFileNameFromUri(context: Context, uri: Uri): String? {
        var fileName: String? = null
        when (uri.scheme) {
            ContentResolver.SCHEME_FILE -> {
                uri.path?.let {
                    val file = File(it)
                    fileName = file.name
                }
            }
            ContentResolver.SCHEME_CONTENT -> {
                val returnCursor = context.contentResolver.query(uri, null, null, null, null)
                if (returnCursor != null && returnCursor.moveToFirst()) {
                    val nameIndex = returnCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    fileName = returnCursor.getString(nameIndex)
                    returnCursor.close()
                }
            }
        }
        return fileName?.replaceIllegalFileNameChar()
    }

    fun getAppInfo(context: Context, pkgName: String) =
        try {
            context.packageManager.getPackageInfo(
                pkgName,
                PackageManager.GET_ACTIVITIES
            )
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }
     @SuppressLint("HardwareIds")
     fun getAndroidDeviceId(context: Context): String {
        return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    }
}