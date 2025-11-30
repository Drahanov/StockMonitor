package com.drahanov.stockmanager.domain.usecase

import com.drahanov.stockmanager.domain.repository.StockRepository
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.verify

class StopPriceFeedUseCaseTest {

    @Mock
    private lateinit var repository: StockRepository

    private lateinit var useCase: StopPriceFeedUseCase

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        useCase = StopPriceFeedUseCase(repository)
    }

    @Test
    fun testStopPriceFeed_callsRepositoryDisconnect() {
        useCase()

        verify(repository).stopPriceFeed()
    }
}
