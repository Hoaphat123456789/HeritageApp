package com.hh.heritageapp.di

import com.hh.app.libbase.common.network.OkHttpBuilderCustomizer
import okhttp3.CertificatePinner
import okhttp3.OkHttpClient
import javax.inject.Inject
class AppOkHttpCustomizer @Inject constructor(
    private val tokenProvider: TokenProvider,
    private val unauthorizedInterceptor: UnauthorizedInterceptor,
) : OkHttpBuilderCustomizer {
    override fun customize(builder: OkHttpClient.Builder): OkHttpClient.Builder {
        return builder
            .addInterceptor { chain ->
                val token = tokenProvider.getToken()
                val request = if (token.isNotEmpty()) {
                    chain.request().newBuilder()
                        .addHeader("Authorization", "Bearer $token")
                        .build()
                } else {
                    chain.request()
                }
                chain.proceed(request)
            }
            .addInterceptor(unauthorizedInterceptor)
            .certificatePinner(buildCertificatePinner())
    }
    private fun buildCertificatePinner(): CertificatePinner {
        return CertificatePinner.Builder()
            .add("api.myapp.com", "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
            .add("other.myapp.com", "sha256/BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB=")
            .build()
    }
}