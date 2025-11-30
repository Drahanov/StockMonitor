package com.drahanov.stockmanager.domain.repository

import com.drahanov.stockmanager.data.model.ConnectionState
import com.drahanov.stockmanager.domain.model.StockItem
import kotlinx.coroutines.flow.Flow

interface StockRepository {
    fun observeStockPrices(): Flow<List<StockItem>>
    fun observeConnectionState(): Flow<ConnectionState>
    fun startPriceFeed()
    fun stopPriceFeed()
}