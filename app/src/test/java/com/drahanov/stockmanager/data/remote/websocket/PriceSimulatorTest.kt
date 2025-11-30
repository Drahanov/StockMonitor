package com.drahanov.stockmanager.data.remote.websocket

import org.junit.Test
import org.junit.Assert.*

class PriceSimulatorTest {

    private val simulator = PriceSimulator()

    @Test
    fun testGeneratePrice_createsValidPrice() {
        val price = simulator.generatePrice("AAPL")

        assertEquals("AAPL", price.symbol)
        assertTrue(price.price > 0)
    }

    @Test
    fun testGenerateAllPrices_returns25Symbols() {
        val prices = simulator.generateAllPrices()

        assertEquals(25, prices.size)
    }

    @Test
    fun testGenerateAllPrices_containsAllSymbols() {
        val prices = simulator.generateAllPrices()
        val symbols = prices.map { it.symbol }

        assertTrue(symbols.contains("AAPL"))
        assertTrue(symbols.contains("GOOG"))
        assertTrue(symbols.contains("TSLA"))
        assertTrue(symbols.contains("NVDA"))
    }

    @Test
    fun testGenerateAllPrices_allPricesPositive() {
        val prices = simulator.generateAllPrices()

        assertTrue(prices.all { it.price > 0 })
    }

    @Test
    fun testGeneratePrice_pricesVaryBetweenCalls() {
        val price1 = simulator.generatePrice("AAPL")
        val price2 = simulator.generatePrice("AAPL")
        val price3 = simulator.generatePrice("AAPL")

        val prices = listOf(price1.price, price2.price, price3.price)
        assertFalse(prices.all { it == prices[0] })
    }
}
