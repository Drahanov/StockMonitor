# Stock Manager

A real-time stock price tracking application for Android built with Jetpack Compose. The app displays live price updates for 25 stock symbols using WebSocket communication, with responsive UI state management and automatic reconnection handling.

## Overview

Stock Manager implements a modern Android architecture for real-time data streaming. The application connects to a WebSocket server, continuously sends mock price updates, receives echoed responses, and renders them in a scrollable list sorted by price. Core features include connection state management, exponential backoff reconnection, and reactive UI updates via Kotlin Flow.

## Architecture

**Pattern:** MVVM (Model-View-ViewModel) with reactive state management

**Layer Structure:**
- **Presentation:** Jetpack Compose UI components with ViewModel-driven state
- **Domain:** Use cases and repository interfaces defining business logic
- **Data:** Repository implementation, WebSocket management, and data models

**Key Dependencies:**
- Jetpack Compose for 100% declarative UI
- Kotlin Flow (StateFlow, SharedFlow) for reactive data streaming
- OkHttp3 for WebSocket communication
- Hilt for dependency injection
- Kotlinx Serialization for JSON encoding/decoding

## WebSocket Communication

The application uses OkHttp3's WebSocket API to establish persistent bidirectional communication with a remote echo server. Here's how it works:

### Connection Lifecycle

1. **Initialization (`PriceWebSocketManager.connect()`):** Creates a WebSocket request and establishes a connection to `wss://ws.postman-echo.com/raw`
2. **Event Listening:** A custom `WebSocketListener` emits connection events (Connected, MessageReceived, Closed, Error) via Kotlin SharedFlow
3. **Price Simulation:** Once connected, a coroutine generates mock price data for all 25 symbols every 2 seconds
4. **Sending Data:** Price data is serialized to JSON and sent to the server via `webSocket.send()`
5. **Receiving Messages:** The echo server reflects the message back, which is parsed and updates the UI state
6. **State Propagation:** Stock items are sorted by price and exposed through StateFlow for UI consumption

### Reconnection & Connection Reliability

**Exponential Backoff Strategy:**
When a connection fails (network error, server closes, etc.), the app automatically reconnects with exponential backoff:
- Initial delay: 1 second
- Each retry: delay doubles (1s → 2s → 4s → 8s)
- Maximum delay: capped at 8 seconds to avoid excessive waiting
- Reset trigger: After 10 seconds of stable connection, backoff resets to 1s

**Implementation Flow:**
1. Connection attempt via `connect()` creates a WebSocket request to the echo server
2. `PriceWebSocketListener` emits events (Connected, MessageReceived, Closed, Error) through a SharedFlow
3. On failure/closure, `startReconnection()` is triggered:
   - Sets connection state to `Reconnecting`
   - Waits for the current backoff delay
   - Increments the delay (if below max)
   - Calls `connect()` again to retry
4. `startConnectionStabilityCheck()` monitors elapsed time:
   - If connection remains stable for 10+ seconds, resets backoff delay to 1s
   - Allows faster recovery on subsequent failures

**Ping/Pong Mechanism:**
WebSocket protocol (RFC 6455) includes built-in ping/pong frames for connection keep-alive. OkHttp3 handles this automatically:
- **Server Ping:** If the server sends a ping frame, OkHttp3 auto-responds with a pong (transparent to app)
- **Keep-Alive:** Prevents idle connections from being dropped by intermediary proxies/firewalls
- **Dead Connection Detection:** If no pong is received within a timeout, the connection is considered dead and `onFailure()` is triggered
- **No Manual Implementation:** Unlike raw WebSocket APIs, OkHttp3's implementation doesn't require explicit ping/pong calls—it's handled at the protocol level

**Error States:**
- `ConnectionState.Disconnected` – user-initiated disconnect or stable closure
- `ConnectionState.Reconnecting` – backoff delay in progress, retry pending
- `ConnectionState.Error(message)` – connection failed, will auto-retry with backoff
- `ConnectionState.Connected` – active connection, price feed running

**Graceful Lifecycle:**
The `disconnect()` method ensures clean shutdown:
- Sets `isUserDisconnected = true` to prevent auto-reconnection
- Cancels all background jobs (simulation, reconnection, event listener, stability check)
- Closes the WebSocket with code 1000 (normal closure)
- Updates state to `Disconnected`

**Data Flow:**
```
WebSocket Events (SharedFlow)
         ↓
Event Listener (coroutine)
         ↓
Price Simulation (generates JSON)
         ↓
WebSocket.send(JSON)
         ↓
Server Echo
         ↓
onMessageReceived (parse JSON)
         ↓
StockRepositoryImpl (map to domain models)
         ↓
StateFlow<List<StockItem>> (sorted by price)
         ↓
StockListScreen (Compose UI)
```

### Threading Model

- **Main Thread:** UI rendering via Jetpack Compose
- **IO Coroutine:** WebSocket connection and I/O operations
- **Default Coroutine:** Price sorting and state updates
- **Serialization:** Non-blocking JSON encoding/decoding

## Running the Project

### Prerequisites
- Android Studio (2023.1+)
- Android SDK 21+
- Gradle 8.0+

### Build & Run
```bash
# Clone the repository
git clone <repo-url>
cd StockManager

# Build the debug APK
./gradlew assembleDebug

# Run on emulator/device
./gradlew installDebugAndroidTest
```

### Using Android Studio
1. Open the project in Android Studio
2. Sync Gradle files
3. Select a target device/emulator
4. Click "Run" or press Shift+F10

## Features Implemented

- **Live Price Tracking:** 25 stock symbols with real-time updates
- **WebSocket Integration:** Automatic connection, message handling, error recovery
- **Responsive UI:** Price list sorted by value (highest first) with change indicators (↑/↓)
- **Connection Status:** Visual indicator for connection state (connected/disconnected/reconnecting/error)
- **Start/Stop Control:** Toggle button to manage the price feed
- **Dark Mode Support:** Full theme support (light/dark)
- **Exponential Backoff:** Intelligent reconnection strategy with stability monitoring

## Screenshots

![Stock Manager Demo](assets/demo_view.jpg)

The app displays a real-time scrollable list of stock prices sorted by value (highest at top), with connection status indicator (green dot) and pause/resume controls in the top bar. Price changes are displayed with directional indicators (↑ for increases, ↓ for decreases) in contrasting colors.

**Left:** Dark theme with connected status. **Right:** Light theme variant showing real-time price updates sorted by value.

## Assumptions & Trade-offs

1. **Echo Server:** Uses Postman's echo server (returns sent messages) rather than a real market data API for simplicity and universal accessibility
2. **Mock Data:** Price movements are simulated with +/- 2% random changes rather than real historical data
3. **Update Frequency:** Fixed 2-second interval for all symbols; a production app would subscribe to relevant symbols only
4. **Buffer Capacity:** SharedFlow has a 64-event buffer; burst traffic beyond this is dropped (acceptable for UI-driven apps)
5. **Price Precision:** Stored as Double; a financial app would use BigDecimal for exact calculations
6. **No Persistence:** Price history is not persisted; data is only held in memory during the session
7. **Coroutine Scope:** Uses a Singleton scope that ties to app lifecycle; manual cleanup via `Closeable` interface
8. **Backoff Strategy:** Max delay capped at 8 seconds; prevents excessively long wait times while balancing server load

## Testing

Unit tests and instrumented tests are included in `src/test/` and `src/androidTest/` directories. Run tests with:

```bash
# Unit tests
./gradlew testDebug

# Instrumented tests
./gradlew connectedAndroidTest
```

## Project Structure

```
app/src/main/java/com/drahanov/stockmanager/
├── data/
│   ├── model/                          # DTOs (StockPriceDto, ConnectionState)
│   ├── remote/websocket/               # WebSocket implementation
│   │   ├── PriceWebSocketManager.kt    # Lifecycle & coordination
│   │   ├── PriceWebSocketListener.kt   # Event emission
│   │   ├── PriceSimulator.kt           # Mock data generation
│   │   └── WebSocketEvent.kt           # Event definitions
│   └── repository/                     # Repository implementation
├── domain/
│   ├── model/                          # Domain entities (StockItem)
│   ├── repository/                     # Repository interfaces
│   └── usecase/                        # Business logic use cases
├── presentation/
│   └── stocklist/                      # Compose UI & ViewModel
├── di/                                 # Hilt dependency injection
└── ui/theme/                           # Compose theme & styling
```

## Key Design Decisions

- **Kotlin Flow over LiveData:** Better suited for continuous data streams and backpressure handling
- **MVVM over MVI:** Simpler state management for this use case; ViewModel bridges Compose and business logic
- **Exponential Backoff:** Standard resilience pattern for network operations; resets on stability to avoid unnecessary delays
- **SharedFlow for Events:** Appropriate for one-to-many event distribution without backpressure concerns
- **Hilt for DI:** Modern, annotation-based dependency injection reduces boilerplate and improves testability
