package org.com.arbitrage

import java.math.BigDecimal

data class ArbitrageOpportunity(
    val buyExchange: String,
    val buyPrice: BigDecimal,
    val sellExchange: String,
    val sellPrice: BigDecimal,
    val profitPerUnit: BigDecimal
)

class ArbitrageDetector(
    private val first: OrderBook,
    private val second: OrderBook
    ) {

    fun detect(): ArbitrageOpportunity? =
        evaluate(first, second) ?: evaluate(second, first)

    private fun evaluate(buyFrom: OrderBook, sellTo: OrderBook): ArbitrageOpportunity? {
        val buyPrice = buyFrom.bestAsk() ?: return null
        val sellPrice = sellTo.bestBid() ?: return null
        if (sellPrice > buyPrice) {
            val profit = sellPrice - buyPrice
            return ArbitrageOpportunity(
                buyExchange = buyFrom.name,
                buyPrice = buyPrice,
                sellExchange = sellTo.name,
                sellPrice = sellPrice,
                profitPerUnit = profit
            )
        }
        return null
    }
}

