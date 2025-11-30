package com.drahanov.stockmanager.data.repository

import com.drahanov.stockmanager.data.model.ConnectionState
import com.drahanov.stockmanager.data.model.StockPriceDto
import com.drahanov.stockmanager.domain.model.StockItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.Assert.*

class StockRepositoryImplTest {

    @Test
    fun testStockPriceDto_creation() {
        val currentTime = System.currentTimeMillis()
        val dto = StockPriceDto("AAPL", 150.5, currentTime)
        assertEquals("AAPL", dto.symbol)
        assertEquals(150.5, dto.price, 0.01)
        assertEquals(currentTime, dto.timestamp)
    }

    @Test
    fun testStateFlow_storesValues() {
        val stateFlow: MutableStateFlow<ConnectionState> = MutableStateFlow(ConnectionState.Disconnected)

        assertEquals(ConnectionState.Disconnected, stateFlow.value)

        stateFlow.value = ConnectionState.Reconnecting
        assertEquals(ConnectionState.Reconnecting, stateFlow.value)

        stateFlow.value = ConnectionState.Connected
        assertEquals(ConnectionState.Connected, stateFlow.value)
    }

    @Test
    fun testPriceFlow_storesMultiplePrices() {
        val currentTime = System.currentTimeMillis()
        val priceFlow = MutableStateFlow<List<StockPriceDto>>(emptyList())

        assertEquals(0, priceFlow.value.size)

        priceFlow.value = listOf(
            StockPriceDto("AAPL", 150.0, currentTime),
            StockPriceDto("GOOG", 100.0, currentTime)
        )

        assertEquals(2, priceFlow.value.size)

        priceFlow.value = listOf(
            StockPriceDto("AAPL", 155.0, currentTime),
            StockPriceDto("GOOG", 105.0, currentTime)
        )

        assertEquals(2, priceFlow.value.size)
        assertEquals(155.0, priceFlow.value[0].price, 0.01)
        assertEquals(105.0, priceFlow.value[1].price, 0.01)
    }

    @Test
    fun testPriceComparisonAndSorting() {
        val prices = listOf(
            StockPriceDto("AAPL", 100.0, 0L),
            StockPriceDto("GOOG", 150.0, 0L),
            StockPriceDto("TSLA", 50.0, 0L)
        )

        val sorted = prices.sortedByDescending { it.price }

        assertEquals(3, sorted.size)
        assertEquals("GOOG", sorted[0].symbol)
        assertEquals("AAPL", sorted[1].symbol)
        assertEquals("TSLA", sorted[2].symbol)
    }
}
