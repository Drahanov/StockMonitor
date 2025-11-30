package com.drahanov.stockmanager.presentation.stocklist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drahanov.stockmanager.data.model.ConnectionState
import com.drahanov.stockmanager.domain.model.StockItem
import com.drahanov.stockmanager.ui.theme.ErrorRed
import com.drahanov.stockmanager.ui.theme.SuccessGreen

@Composable
fun StockListScreen(
    viewModel: StockListViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopBar(
            connectionState = uiState.connectionState,
            isFeedRunning = uiState.isFeedRunning,
            onToggleFeed = { viewModel.toggleFeed() }
        )

        if (uiState.isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                state = listState
            ) {
                itemsIndexed(
                    items = uiState.stocks,
                    key = null
                ) { index, stock ->
                    StockItemRow(stock, position = index + 1)
                }
            }
        }
    }
}


@Composable
private fun TopBar(
    connectionState: ConnectionState,
    isFeedRunning: Boolean,
    onToggleFeed: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ConnectionStatusIndicator(connectionState)

        FeedControlButton(
            isFeedRunning = isFeedRunning,
            onToggleFeed = onToggleFeed
        )
    }
}


@Composable
private fun ConnectionStatusIndicator(connectionState: ConnectionState) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val statusColor = when (connectionState) {
            is ConnectionState.Connected -> Color.Green
            is ConnectionState.Disconnected -> Color.Red
            is ConnectionState.Reconnecting -> Color.Yellow
            is ConnectionState.Error -> Color.Red
        }

        val statusText = when (connectionState) {
            is ConnectionState.Connected -> "Connected"
            is ConnectionState.Disconnected -> "Disconnected"
            is ConnectionState.Reconnecting -> "Reconnecting..."
            is ConnectionState.Error -> "Error"
        }

        androidx.compose.foundation.Canvas(
            modifier = Modifier
                .background(statusColor, shape = androidx.compose.foundation.shape.CircleShape)
                .padding(4.dp)
        ) {
            drawCircle(statusColor)
        }

        Text(
            text = statusText,
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}


@Composable
private fun FeedControlButton(
    isFeedRunning: Boolean,
    onToggleFeed: () -> Unit
) {
    Button(
        onClick = onToggleFeed,
        modifier = Modifier.padding(0.dp)
    ) {
        Text(
            text = if (isFeedRunning) "Pause" else "Start"
        )
    }
}

@Composable
private fun StockItemRow(stock: StockItem, position: Int) {
    val priceChangeColor = when {
        stock.priceChange == 0.0 -> Color.Gray
        stock.isIncreasing -> SuccessGreen
        else -> ErrorRed
    }
    val priceChangeIndicator = when {
        stock.priceChange == 0.0 -> ""
        stock.isIncreasing -> "↑"
        else -> "↓"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        shape = MaterialTheme.shapes.medium,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "#$position",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 12.dp)
            )

            Text(
                text = stock.symbol,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "$${String.format("%.2f", stock.currentPrice)}",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = priceChangeIndicator,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = priceChangeColor
                )

                Text(
                    text = String.format("$%.2f", stock.priceChange),
                    fontSize = 14.sp,
                    color = priceChangeColor,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}
