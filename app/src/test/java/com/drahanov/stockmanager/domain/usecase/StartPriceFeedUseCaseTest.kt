package com.drahanov.stockmanager.domain.usecase

import com.drahanov.stockmanager.domain.repository.StockRepository
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.verify

class StartPriceFeedUseCaseTest {

    @Mock
    private lateinit var repository: StockRepository

    private lateinit var useCase: StartPriceFeedUseCase

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        useCase = StartPriceFeedUseCase(repository)
    }

    @Test
    fun testStartPriceFeed_callsRepositoryConnect() {
        useCase()

        verify(repository).startPriceFeed()
    }
}
