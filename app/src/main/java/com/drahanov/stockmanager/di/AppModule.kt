package com.drahanov.stockmanager.di

import com.drahanov.stockmanager.data.remote.websocket.PriceSimulator
import com.drahanov.stockmanager.data.remote.websocket.PriceWebSocketManager
import com.drahanov.stockmanager.data.repository.StockRepositoryImpl
import com.drahanov.stockmanager.domain.repository.StockRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient()
    }

    @Singleton
    @Provides
    fun providePriceSimulator(): PriceSimulator {
        return PriceSimulator()
    }

    @Singleton
    @Provides
    fun provideManagerCoroutineScope(): CoroutineScope {
        return CoroutineScope(Dispatchers.IO + SupervisorJob())
    }

    @Singleton
    @Provides
    fun providePriceWebSocketManager(
        httpClient: OkHttpClient,
        simulator: PriceSimulator,
        scope: CoroutineScope
    ): PriceWebSocketManager {
        return PriceWebSocketManager(httpClient, simulator, scope)
    }

    @Singleton
    @Provides
    fun provideStockRepository(wsManager: PriceWebSocketManager): StockRepository {
        return StockRepositoryImpl(wsManager)
    }
}