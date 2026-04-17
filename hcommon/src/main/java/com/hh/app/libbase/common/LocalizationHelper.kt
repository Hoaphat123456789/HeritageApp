package com.hh.app.libbase.common

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import com.hh.app.libbase.di.LocalizationEntryPoint
import dagger.hilt.android.EntryPointAccessors
import java.util.Locale

object LocalizationHelper {

    fun wrapWithSavedLanguage(context: Context): ContextWrapper {
        val language = EntryPointAccessors
            .fromApplication(context.applicationContext, LocalizationEntryPoint::class.java)
            .sharedPrefHelper()
            .getString(Constant.KEY_SELECTED_LANGUAGE) ?: ""
        return wrap(context, language)
    }

    fun wrap(context: Context, isoCode: String): ContextWrapper {
        val locale = if (isoCode.isNotBlank()) Locale(isoCode) else Locale.getDefault()
        Locale.setDefault(locale)
        val config = context.resources.configuration
        config.setLocale(locale)
        val contextWrap = context.createConfigurationContext(config)
        return ContextWrapper(contextWrap)
    }

    /**
     * viewmodel.setLocaleShare(isoCode)
     * update Screen language
     */
    fun setLocale(context: Context, isoCode: String) {
        val locale = if (isoCode.isNotBlank()) Locale(isoCode) else Locale.getDefault()
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        context.resources.updateConfiguration(config, context.resources.displayMetrics)
    }
}