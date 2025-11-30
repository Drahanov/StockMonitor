package com.drahanov.stockmanager.data.repository

import com.drahanov.stockmanager.data.model.ConnectionState
import com.drahanov.stockmanager.data.model.StockPriceDto
import com.drahanov.stockmanager.data.remote.websocket.PriceWebSocketManager
import com.drahanov.stockmanager.domain.model.StockItem
import com.drahanov.stockmanager.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.scan
import javax.inject.Inject

class StockRepositoryImpl @Inject constructor(
    private val wsManager: PriceWebSocketManager
) : StockRepository {

    private data class PriceUpdate(
        val previous: List<StockPriceDto> = emptyList(),
        val current: List<StockPriceDto> = emptyList()
    )

    override fun observeStockPrices(): Flow<List<StockItem>> {
        return wsManager.pricesFlow
            .scan(PriceUpdate()) { acc, currentDtos ->
                PriceUpdate(previous = acc.current, current = currentDtos)
            }
            .map { update ->
                update.current.map { currentDto ->
                    val previousDto = update.previous.find { it.symbol == currentDto.symbol }
                    StockItem(
                        symbol = currentDto.symbol,
                        currentPrice = currentDto.price,
                        previousPrice = previousDto?.price ?: currentDto.price
                    )
                }.sortedByDescending { it.currentPrice }
            }
    }

    override fun observeConnectionState(): Flow<ConnectionState> {
        return wsManager.connectionStateFlow
    }

    override fun startPriceFeed() {
        wsManager.connect()
    }

    override fun stopPriceFeed() {
        wsManager.disconnect()
    }
}