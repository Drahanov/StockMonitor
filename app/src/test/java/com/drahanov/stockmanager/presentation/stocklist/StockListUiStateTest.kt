package com.drahanov.stockmanager.presentation.stocklist

import com.drahanov.stockmanager.data.model.ConnectionState
import com.drahanov.stockmanager.domain.model.StockItem
import org.junit.Test
import org.junit.Assert.*

class StockListUiStateTest {

    @Test
    fun testUiState_initialState() {
        // When
        val state = StockListUiState()

        // Then
        assertTrue(state.stocks.isEmpty())
        assertTrue(state.connectionState is ConnectionState.Disconnected)
        assertFalse(state.isFeedRunning)
        assertFalse(state.isLoading)
    }

    @Test
    fun testUiState_isLoading_whenFeedRunningAndNoStocks() {
        // When
        val state = StockListUiState(
            stocks = emptyList(),
            connectionState = ConnectionState.Connected,
            isFeedRunning = true,
            isLoading = true
        )

        // Then
        assertTrue(state.isLoading)
        assertTrue(state.stocks.isEmpty())
        assertTrue(state.isFeedRunning)
    }

    @Test
    fun testUiState_notLoading_whenStocksExist() {
        // When
        val stocks = listOf(
            StockItem("AAPL", 150.0),
            StockItem("GOOG", 100.0)
        )
        val state = StockListUiState(
            stocks = stocks,
            connectionState = ConnectionState.Connected,
            isFeedRunning = true,
            isLoading = false
        )

        // Then
        assertFalse(state.isLoading)
        assertEquals(2, state.stocks.size)
    }

    @Test
    fun testUiState_connectionStateTracking() {
        // When
        val connectedState = StockListUiState(connectionState = ConnectionState.Connected)
        val reconnectingState = StockListUiState(connectionState = ConnectionState.Reconnecting)
        val errorState = StockListUiState(connectionState = ConnectionState.Error("Test error"))

        // Then
        assertTrue(connectedState.connectionState is ConnectionState.Connected)
        assertTrue(reconnectingState.connectionState is ConnectionState.Reconnecting)
        assertTrue(errorState.connectionState is ConnectionState.Error)
    }
}
