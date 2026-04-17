package com.hh.app.libbase.local

import kotlinx.coroutines.flow.Flow

interface AppCommonPrefs {

    /**
     * Check if this is first time user (tutorial not completed)
     * @return true if first time user (need to show tutorial), false if tutorial completed
     */
    fun isFirstTimeUser(): Flow<Boolean>

    /**
     * Mark tutorial as completed (user is no longer first time user)
     */
    suspend fun markTutorialCompleted()
}