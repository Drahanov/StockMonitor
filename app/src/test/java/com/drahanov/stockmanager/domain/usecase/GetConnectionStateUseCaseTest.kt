package com.drahanov.stockmanager.domain.usecase

import com.drahanov.stockmanager.data.model.ConnectionState
import com.drahanov.stockmanager.domain.repository.StockRepository
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever

class GetConnectionStateUseCaseTest {

    @Mock
    private lateinit var repository: StockRepository

    private lateinit var useCase: GetConnectionStateUseCase

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        useCase = GetConnectionStateUseCase(repository)
    }

    @Test
    fun testGetConnectionState_returnsConnected() = runTest {
        whenever(repository.observeConnectionState()).thenReturn(
            flowOf(ConnectionState.Connected)
        )

        val states = mutableListOf<ConnectionState>()
        useCase().collect { state ->
            states.add(state)
            if (states.size >= 1) return@collect
        }

        assertEquals(1, states.size)
        assertTrue(states[0] is ConnectionState.Connected)
    }

    @Test
    fun testGetConnectionState_returnsDisconnected() = runTest {
        whenever(repository.observeConnectionState()).thenReturn(
            flowOf(ConnectionState.Disconnected)
        )

        val states = mutableListOf<ConnectionState>()
        useCase().collect { state ->
            states.add(state)
            if (states.size >= 1) return@collect
        }

        assertEquals(1, states.size)
        assertTrue(states[0] is ConnectionState.Disconnected)
    }
}
