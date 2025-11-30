package com.drahanov.stockmanager.data.remote.websocket

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString

class PriceWebSocketListener : WebSocketListener() {
    private val _events = MutableSharedFlow<WebSocketEvent>(extraBufferCapacity = 64) //just in case collector is busy. this way we won't loose data
    val events: SharedFlow<WebSocketEvent> = _events

    override fun onOpen(webSocket: WebSocket, response: okhttp3.Response) {
        runCatching {
            _events.tryEmit(WebSocketEvent.Connected)
        }
    }

    override fun onMessage(webSocket: WebSocket, text: String) {
        runCatching {
            _events.tryEmit(WebSocketEvent.MessageReceived(text))
        }
    }

    override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
        runCatching {
            _events.tryEmit(WebSocketEvent.MessageReceived(bytes.utf8()))
        }
    }

    override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
        webSocket.close(1000, null)
    }

    override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
        runCatching {
            _events.tryEmit(WebSocketEvent.Closed)
        }
    }

    override fun onFailure(webSocket: WebSocket, t: Throwable, response: okhttp3.Response?) {
        runCatching {
            _events.tryEmit(WebSocketEvent.Error(t.message ?: "Unknown error"))
        }
    }
}