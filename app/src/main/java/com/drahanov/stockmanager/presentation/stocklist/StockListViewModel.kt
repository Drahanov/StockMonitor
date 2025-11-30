package com.drahanov.stockmanager.presentation.stocklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drahanov.stockmanager.domain.usecase.GetConnectionStateUseCase
import com.drahanov.stockmanager.domain.usecase.ObserveStockPricesUseCase
import com.drahanov.stockmanager.domain.usecase.StartPriceFeedUseCase
import com.drahanov.stockmanager.domain.usecase.StopPriceFeedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject


@HiltViewModel
class StockListViewModel @Inject constructor(
    private val observeStockPricesUseCase: ObserveStockPricesUseCase,
    private val getConnectionStateUseCase: GetConnectionStateUseCase,
    private val startPriceFeedUseCase: StartPriceFeedUseCase,
    private val stopPriceFeedUseCase: StopPriceFeedUseCase
) : ViewModel() {

    private val _isFeedRunning = MutableStateFlow(false)

    val uiState: StateFlow<StockListUiState> = combine(
        observeStockPricesUseCase(),
        getConnectionStateUseCase(),
        _isFeedRunning
    ) { stocks, connectionState, isFeedRunning ->
        val sortedStocks = stocks.sortedByDescending { it.currentPrice }
        StockListUiState(
            stocks = sortedStocks,
            connectionState = connectionState,
            isFeedRunning = isFeedRunning,
            isLoading = isFeedRunning && sortedStocks.isEmpty()
        )
    }.stateIn(
        scope = viewModelScope,
        started = WhileSubscribed(5000),
        initialValue = StockListUiState()
    )

    init {
        startFeed()
    }


    fun startFeed() {
        _isFeedRunning.value = true
        startPriceFeedUseCase()
    }

    fun stopFeed() {
        stopPriceFeedUseCase()
        _isFeedRunning.value = false
    }

    fun toggleFeed() {
        if (_isFeedRunning.value) {
            stopFeed()
        } else {
            startFeed()
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopPriceFeedUseCase()
    }
}
