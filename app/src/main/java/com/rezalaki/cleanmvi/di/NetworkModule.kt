package com.rezalaki.cleanmvi.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.rezalaki.cleanmvi.BuildConfig
import com.rezalaki.cleanmvi.data.remote.ApiResultLimitInterceptor
import com.rezalaki.cleanmvi.data.remote.ApiService
import com.rezalaki.cleanmvi.util.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit


@Module
@InstallIn(SingletonComponent::class)
class NetworkModule {

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .create()
    }

    @Provides
    @Singleton
    fun provideClient(): OkHttpClient {
        val httpClient = OkHttpClient.Builder()
            .writeTimeout(Constants.TIME_OUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(Constants.TIME_OUT_SECONDS, TimeUnit.SECONDS)
            .connectTimeout(Constants.TIME_OUT_SECONDS, TimeUnit.SECONDS)

        if (BuildConfig.DEBUG) {
            httpClient.apply {
                //addNetworkInterceptor(ApiResultLimitInterceptor())

                val loggerInterceptor = HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                }
                addNetworkInterceptor(loggerInterceptor)
            }
        }

        return httpClient.build()
    }


    @Provides
    @Singleton
    fun provideRetrofit(gson: Gson, client: OkHttpClient): ApiService {
        return Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }

}