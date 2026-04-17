package com.hh.app.libbase.di

import com.hh.app.libbase.local.SharedPrefHelper
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface LocalizationEntryPoint {
    fun sharedPrefHelper(): SharedPrefHelper
}
