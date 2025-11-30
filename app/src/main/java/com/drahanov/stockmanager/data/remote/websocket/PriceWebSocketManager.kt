package com.drahanov.stockmanager.data.remote.websocket

import com.drahanov.stockmanager.BuildConfig
import com.drahanov.stockmanager.data.model.ConnectionState
import com.drahanov.stockmanager.data.model.StockPriceDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.WebSocket
import java.io.Closeable
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * Manages WebSocket connection for real-time stock price updates.
 * Handles automatic reconnection with exponential backoff and price simulation.
 * Lifecycle: @Singleton, cleanup via Closeable interface.
 */
class PriceWebSocketManager @Inject constructor(
    private val httpClient: OkHttpClient,
    private val simulator: PriceSimulator,
    private val scope: CoroutineScope
) : Closeable {
    companion object {
        const val BACKOFF_DEFAULT_DELAY = 1000L
        const val BACKOFF_STEP = 2
        const val BACKOFF_MAX_DELAY = 8000L
        const val BACKOFF_RESET = 10000L
        const val DATA_SIMULATION_DELAY = 2000L
    }

    private val json = Json
    private val _pricesFlow = MutableStateFlow<List<StockPriceDto>>(emptyList())
    val pricesFlow: StateFlow<List<StockPriceDto>> = _pricesFlow.asStateFlow()

    private val _connectionStateFlow = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionStateFlow: StateFlow<ConnectionState> = _connectionStateFlow.asStateFlow()

    private var webSocket: WebSocket? = null
    private var webSocketListener: PriceWebSocketListener? = null
    private var simulationJob: Job? = null
    private var reconnectJob: Job? = null
    private var eventListenerJob: Job? = null
    private var stabilityCheckJob: Job? = null
    private val currentPrices = ConcurrentHashMap<String, StockPriceDto>()

    private var backoffDelayMs = BACKOFF_DEFAULT_DELAY
    private var connectionStartTimeMs = 0L
    private var isUserDisconnected = false
    private var hasResetBackoff = false

    fun connect() {
        webSocket?.close(1000, "Replacing connection")
        eventListenerJob?.cancel()

        val request = Request.Builder()
            .url(BuildConfig.WEB_SOCKET_URL)
            .build()

        val listener = PriceWebSocketListener()
        this.webSocketListener = listener

        webSocket = httpClient.newWebSocket(request, listener)
        setupEventListener()
    }

    private fun setupEventListener() {
        eventListenerJob?.cancel()
        eventListenerJob = scope.launch {
            try {
                webSocketListener?.events?.collect { event ->
                    when (event) {
                        WebSocketEvent.Connected -> onConnected()
                        is WebSocketEvent.MessageReceived -> onMessageReceived(event.text)
                        WebSocketEvent.Closed -> onConnectionClosed()
                        is WebSocketEvent.Error -> onError(event.error)
                    }
                }
            } catch (e: Exception) {
                if (e !is kotlinx.coroutines.CancellationException) {
                    onError("Event listener error: ${e.message}")
                }
            }
        }
    }

    private fun onConnected() {
        isUserDisconnected = false
        connectionStartTimeMs = System.currentTimeMillis()
        hasResetBackoff = false
        _connectionStateFlow.value = ConnectionState.Connected
        startSimulation()
        startConnectionStabilityCheck()
    }

    private fun startSimulation() {
        simulationJob?.cancel()
        simulationJob = scope.launch {
            while (true) {
                val allPrices = simulator.generateAllPrices()
                try {
                    webSocket?.send(json.encodeToString(allPrices))
                } catch (e: Exception) {
                    onError("Failed to send message: ${e.message}")
                }
                delay(DATA_SIMULATION_DELAY)
            }
        }
    }

    private fun startConnectionStabilityCheck() {
        stabilityCheckJob?.cancel()
        stabilityCheckJob = scope.launch {
            while (true) {
                delay(BACKOFF_RESET)
                if (!hasResetBackoff) {
                    val elapsedSeconds = (System.currentTimeMillis() - connectionStartTimeMs) / 1000
                    if (elapsedSeconds >= BACKOFF_RESET / 1000) { // 10 SEC
                        backoffDelayMs = BACKOFF_DEFAULT_DELAY // Reset backoff after 10s stable
                        hasResetBackoff = true
                    }
                }
            }
        }
    }

    private fun onMessageReceived(message: String) {
        try {
            val prices = json.decodeFromString<List<StockPriceDto>>(message)
            synchronized(currentPrices) {
                prices.forEach { price ->
                    currentPrices[price.symbol] = price
                }
                _pricesFlow.value = currentPrices.values.toList()
            }
        } catch (e: Exception) {
            onError("Failed to parse message: ${e.message}")
        }
    }

    private fun onConnectionClosed() {
        if (!isUserDisconnected) {
            startReconnection()
        } else {
            _connectionStateFlow.value = ConnectionState.Disconnected
            simulationJob?.cancel()
        }
    }

    private fun onError(error: String) {
        if (!isUserDisconnected) {
            _connectionStateFlow.value = ConnectionState.Error(error)
            simulationJob?.cancel()
            startReconnection()
        }
    }

    private fun startReconnection() {
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            _connectionStateFlow.value = ConnectionState.Reconnecting
            delay(backoffDelayMs)
            // Increase backoff, but cap at 8s
            if (backoffDelayMs < BACKOFF_MAX_DELAY) {
                backoffDelayMs *= BACKOFF_STEP
                if (backoffDelayMs > BACKOFF_MAX_DELAY) {
                    backoffDelayMs = BACKOFF_MAX_DELAY
                }
            }
            connect()
        }
    }

    fun disconnect() {
        isUserDisconnected = true
        eventListenerJob?.cancel()
        simulationJob?.cancel()
        reconnectJob?.cancel()
        stabilityCheckJob?.cancel()
        webSocket?.close(1000, "User disconnected")
        _connectionStateFlow.value = ConnectionState.Disconnected
    }

    override fun close() {
        disconnect()
    }
}