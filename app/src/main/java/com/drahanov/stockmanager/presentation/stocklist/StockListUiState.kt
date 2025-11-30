package com.drahanov.stockmanager.presentation.stocklist

import com.drahanov.stockmanager.data.model.ConnectionState
import com.drahanov.stockmanager.domain.model.StockItem

/**
 * Immutable UI state for the StockList screen.
 * Combines stock prices and connection state into a single state object.
 */
data class StockListUiState(
    val stocks: List<StockItem> = emptyList(),
    val connectionState: ConnectionState = ConnectionState.Disconnected,
    val isFeedRunning: Boolean = false,
    val isLoading: Boolean = false
)
