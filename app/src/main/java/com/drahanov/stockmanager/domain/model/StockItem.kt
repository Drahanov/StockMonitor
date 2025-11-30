package com.drahanov.stockmanager.domain.model

data class StockItem(
    val symbol: String,
    val currentPrice: Double,
    val previousPrice: Double = currentPrice
) {
    val priceChange: Double = currentPrice - previousPrice
    val isIncreasing: Boolean = priceChange >= 0
}