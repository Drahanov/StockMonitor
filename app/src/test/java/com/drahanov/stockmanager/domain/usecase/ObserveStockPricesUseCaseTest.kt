package com.drahanov.stockmanager.domain.usecase

import com.drahanov.stockmanager.domain.model.StockItem
import com.drahanov.stockmanager.domain.repository.StockRepository
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever

class ObserveStockPricesUseCaseTest {

    @Mock
    private lateinit var repository: StockRepository

    private lateinit var useCase: ObserveStockPricesUseCase

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        useCase = ObserveStockPricesUseCase(repository)
    }

    @Test
    fun testObserveStockPrices_callsRepository() = runTest {
        val stocks = listOf(
            StockItem("AAPL", 150.0),
            StockItem("GOOG", 100.0)
        )
        whenever(repository.observeStockPrices()).thenReturn(flowOf(stocks))

        val results = mutableListOf<List<StockItem>>()
        useCase().collect { stockList ->
            results.add(stockList)
            if (results.size >= 1) return@collect
        }

        assertEquals(1, results.size)
        assertEquals(2, results[0].size)
    }
}
