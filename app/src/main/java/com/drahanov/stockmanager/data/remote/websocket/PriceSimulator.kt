package com.drahanov.stockmanager.data.remote.websocket

import com.drahanov.stockmanager.data.model.StockPriceDto
import kotlin.random.Random

class PriceSimulator {
    private val symbols = listOf(
        "AAPL", "GOOG", "MSFT", "AMZN", "TSLA", "NVDA", "META", "NFLX",
        "AMD", "INTC", "ORCL", "CSCO", "ADBE", "CRM", "PYPL", "UBER",
        "LYFT", "SNAP", "TWTR", "SQ", "SHOP", "SPOT", "ZM", "DOCU", "ROKU"
    )

    private val currentPrices = mutableMapOf<String, Double>()

    init {
        //init all symbols with base price of 100.0
        symbols.forEach { symbol ->
            currentPrices[symbol] = 100.0
        }
    }

    fun generatePrice(symbol: String): StockPriceDto {
        val currentPrice = currentPrices[symbol] ?: 100.0

        val changePercent = Random.nextDouble(-0.02, 0.02)
        var newPrice = currentPrice * (1 + changePercent)
        if (newPrice < 0) newPrice = 0.0 //stock price cannot be less then 0

        currentPrices[symbol] = newPrice

        return StockPriceDto(
            symbol = symbol,
            price = newPrice,
            timestamp = System.currentTimeMillis()
        )
    }

    fun generateAllPrices(): List<StockPriceDto> {
        return symbols.map { generatePrice(it) }
    }
}