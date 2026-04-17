package com.hh.app.libbase.di

import android.content.Context
import com.hh.app.libbase.common.manager.AppErrorManager
import com.hh.app.libbase.common.manager.IErrorManager
import com.hh.app.libbase.local.LocalStore
import com.hh.app.libbase.local.LocalStoreImpl
import com.hh.app.libbase.local.AppCommonPrefs
import com.hh.app.libbase.local.AppCommonPrefsImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
class CommonModule {

    @Singleton
    @Provides
    fun provideAppErrorManager(appErrorManager: AppErrorManager): IErrorManager {
        return appErrorManager
    }
    
    @Singleton
    @Provides
    fun provideLocalStore(@ApplicationContext context: Context): LocalStore {
        return LocalStoreImpl(context)
    }
    
    @Singleton
    @Provides
    fun provideAppCommonPrefs(localStore: LocalStore): AppCommonPrefs {
        return AppCommonPrefsImpl(localStore)
    }
}