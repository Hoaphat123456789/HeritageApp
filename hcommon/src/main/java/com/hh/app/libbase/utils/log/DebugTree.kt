package com.hh.app.libbase.utils.log

import timber.log.Timber

class DebugTree : Timber.DebugTree() {
    override fun createStackElementTag(element: StackTraceElement): String? {
    val className = super.createStackElementTag(element)?.split("$")?.get(0)
    return "Timber\uD83D\uDC49\uD83D\uDC49($className.kt:${element.lineNumber})#${element.methodName}"
    }
}