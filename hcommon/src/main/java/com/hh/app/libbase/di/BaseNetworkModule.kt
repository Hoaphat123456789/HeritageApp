package com.hh.app.libbase.di

import com.google.gson.Gson
import com.hh.app.libbase.BuildConfig
import com.hh.app.libbase.common.BaseConfig
import com.hh.app.libbase.common.Constant.DEFAULT_CONNECT_TIMEOUT
import com.hh.app.libbase.common.Constant.DEFAULT_READ_TIMEOUT
import com.hh.app.libbase.common.Constant.DEFAULT_WRITE_TIMEOUT
import com.hh.app.libbase.common.network.OkHttpBuilderCustomizer
import com.hh.app.libbase.common.network.qualifier.BaseMainService
import com.hh.app.libbase.common.network.qualifier.BaseOtherService
import dagger.BindsOptionalOf
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.Optional
import java.util.concurrent.TimeUnit
import javax.inject.Singleton


@InstallIn(SingletonComponent::class)
@Module(includes = [BaseNetworkModule.OptionalBindings::class])
class BaseNetworkModule {


    @Module
    @InstallIn(SingletonComponent::class)
    abstract class OptionalBindings {
        @BindsOptionalOf
        abstract fun optionalOkHttpCustomizer(): OkHttpBuilderCustomizer
    }

    @Singleton
    @Provides
    @BaseMainService
    fun provideBaseUrlMainService(baseConfig: BaseConfig) = baseConfig.baseMainServiceUrl

    @Singleton
    @Provides
    @BaseOtherService
    fun provideBaseUrlOtherService(baseConfig: BaseConfig) = baseConfig.baseOtherServiceUrl

    @Provides
    @Singleton
    @BaseMainService
    fun provideRetrofit(
        @BaseMainService baseUrl: String,
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
    ): Retrofit {
        return Retrofit.Builder()
            .addConverterFactory(gsonConverterFactory)
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .build()
    }

    @Provides
    @Singleton
    @BaseOtherService
    fun provideRetrofitOtherService(
        @BaseOtherService baseUrl: String,
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
    ): Retrofit {
        return Retrofit.Builder()
            .addConverterFactory(gsonConverterFactory)
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .build()
    }

    @Provides
    @Singleton
    fun provideOKHttpClient(
        httpLoggingInterceptor: HttpLoggingInterceptor,
        customizer: Optional<OkHttpBuilderCustomizer>,
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .readTimeout(DEFAULT_READ_TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(DEFAULT_WRITE_TIMEOUT, TimeUnit.SECONDS)
            .connectTimeout(DEFAULT_CONNECT_TIMEOUT, TimeUnit.SECONDS)
            .addInterceptor(httpLoggingInterceptor)
        return customizer
            .map { it.customize(builder) }
            .orElse(builder)
            .build()
    }

    @Provides
    @Singleton
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    @Provides
    @Singleton
    fun provideGsonConverterFactory(): GsonConverterFactory {
        return GsonConverterFactory.create(Gson())
    }
}