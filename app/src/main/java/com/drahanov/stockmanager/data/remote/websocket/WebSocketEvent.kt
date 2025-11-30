package com.drahanov.stockmanager.data.remote.websocket

sealed class WebSocketEvent {
    object Connected : WebSocketEvent()
    data class MessageReceived(val text: String) : WebSocketEvent()
    object Closed : WebSocketEvent()
    data class Error(val error: String) : WebSocketEvent()
}