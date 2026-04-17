package com.hh.heritageapp.di

import com.hh.app.libbase.common.BaseConfig
import javax.inject.Inject

class AppConfig @Inject constructor() : BaseConfig {
    override var baseMainServiceUrl = "https://heritageguessr.com/api/"
    override var baseOtherServiceUrl = "https://heritageguessr.com/api/"
}