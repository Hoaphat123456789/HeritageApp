package com.hh.app.libbase.common.extension

import java.util.Locale

fun String.capitalize(): String =
    replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }

fun String.capitalizeEachWord(): String =
    split(" ").joinToString(" ") { it.capitalize() }

fun String.replaceIllegalFileNameChar(): String =
    replace(Regex("[^a-zA-Z0-9.\\-]"), "_")

fun String.containsIllegalCharacter(isPassword: Boolean): Boolean =
    if (isPassword) contains(Regex("[^a-zA-Z0-9]"))
    else contains(Regex("[^a-zA-Z0-9`~!@#\$%^&*()_+\\-=\\[\\]{}|;':\",./<>?]"))

fun String.toBearerToken(): String =
    if (startsWith("Bearer ")) this else "Bearer $this"

fun String.toAssetPath(): String = "file:///android_asset/$this"

fun Double.bucketTotalRamGb(): String = when {
    this < 1.0 -> "<1"
    this <= 2.0 -> "1-2"
    this <= 3.0 -> "2-3"
    this <= 4.0 -> "3-4"
    this <= 6.0 -> "4-6"
    this <= 100.0 -> "6-100"
    else -> ">100"
}

fun Long.bucketAvailRamMb(): String = when {
    this < 150 -> "<150"
    this <= 300 -> "150-300"
    this < 400 -> "301-399"
    this <= 450 -> "400-450"
    this <= 600 -> "450-600"
    this <= 1000 -> "600-1000"
    this <= 20000 -> "1000-20000"
    else -> ">20000"
}
