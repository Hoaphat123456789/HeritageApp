package com.hh.heritageapp.di

import com.hh.app.libbase.common.BaseConfig
import com.hh.app.libbase.common.network.OkHttpBuilderCustomizer
import com.hh.app.libbase.common.network.qualifier.BaseMainService
import com.hh.heritageapp.data.ApiService
import com.hh.heritageapp.data.repository.HeriRepository
import com.hh.heritageapp.data.repository.HeriRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    abstract fun bindBaseConfig(impl: AppConfig): BaseConfig

    @Binds
    abstract fun bindOkHttpCustomizer(impl: AppOkHttpCustomizer): OkHttpBuilderCustomizer

    @Binds
    @Singleton
    abstract fun bindHeriRepository(impl: HeriRepositoryImpl): HeriRepository

    companion object {
        @Provides
        @Singleton
        fun provideApiService(@BaseMainService retrofit: Retrofit): ApiService {
            return retrofit.create(ApiService::class.java)
        }
    }
}
