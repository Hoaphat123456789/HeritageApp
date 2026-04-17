package com.hh.app.libbase.common.extension

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.widget.Toast
import timber.log.Timber

fun Context.getCurrentSdkVersion(): Int = Build.VERSION.SDK_INT

fun Context.isNetworkAvailable(): Boolean = runCatching {
    val connectivityManager =
        getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
    val network = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
    (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN))
}.getOrElse {
    Timber.e(it)
    false
}

private var lastToastTime = 0L
private var lastToast: Toast? = null
private const val TOAST_INTERVAL = 1500L

fun Context.showToastOnce(message: String, duration: Int = Toast.LENGTH_SHORT) {
    val now = System.currentTimeMillis()
    if (now - lastToastTime < TOAST_INTERVAL) return
    lastToast?.cancel()
    lastToast = Toast.makeText(this, message, duration).apply { show() }
    lastToastTime = now
}

fun Context.getWidthScreenPx(): Int =
    resources.displayMetrics.widthPixels

fun Context.getHeightScreenPx(): Int =
    resources.displayMetrics.heightPixels

fun Context.getWidthScreenDp(): Float =
    resources.displayMetrics.widthPixels.pxToDp(this)

fun Context.getHeightScreenDp(): Float =
    resources.displayMetrics.heightPixels.pxToDp(this)
