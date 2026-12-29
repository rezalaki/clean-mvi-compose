package com.rezalaki.cleanmvi.di

import com.rezalaki.cleanmvi.data.FakeApiService
import com.rezalaki.cleanmvi.data.remote.ApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [NetworkModule::class]
)
object FakeNetworkModule {

    @Provides
    @Singleton
    fun provideFakeApiService(): ApiService = FakeApiService()

}