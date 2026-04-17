package com.hh.app.libbase.local

import kotlinx.coroutines.flow.map


private const val HAS_COMPLETED_TUTORIAL_KEY = "ZIPPER_HAS_COMPLETED_TUTORIAL"

class AppCommonPrefsImpl(private val localStore: LocalStore) : AppCommonPrefs {

    override fun isFirstTimeUser() = localStore.getBooleanValue(HAS_COMPLETED_TUTORIAL_KEY)
        .map { hasCompleted -> !hasCompleted } // Invert: if tutorial completed = not first time

    override suspend fun markTutorialCompleted() {
        localStore.setBooleanValue(HAS_COMPLETED_TUTORIAL_KEY, true)
    }
}