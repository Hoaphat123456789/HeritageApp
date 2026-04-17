package com.hh.app.libbase.common.network

import okhttp3.OkHttpClient

interface OkHttpBuilderCustomizer {
    fun customize(builder: OkHttpClient.Builder): OkHttpClient.Builder
}
