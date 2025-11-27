package org.com.arbitrage

import java.math.BigDecimal

object Simulation {

    @JvmStatic
    fun main(args: Array<String>) {
        val exchangeA = OrderBook("ExchangeA")
        val exchangeB = OrderBook("ExchangeB")
        val detector = ArbitrageDetector(exchangeA, exchangeB)

        val stepBuilder = SimulationSteps(exchangeA, exchangeB)

        println("Cross-Exchange Arbitrage Simulation")
        println("-----------------------------------")

        stepBuilder.steps().forEachIndexed { index, step ->
            println("\nStep ${index + 1}: ${step.description}")
            step.action()
            reportState(exchangeA, exchangeB)
            reportOpportunity(detector)
        }
    }

    private fun reportState(a: OrderBook, b: OrderBook) {
        println(" ${a.name} -> bid: ${fmt(a.bestBid())} | ask: ${fmt(a.bestAsk())}")
        println(" ${b.name} -> bid: ${fmt(b.bestBid())} | ask: ${fmt(b.bestAsk())}")
    }

    private fun reportOpportunity(detector: ArbitrageDetector) {
        val opportunity = detector.detect()
        if (opportunity == null) {
            println(" No arbitrage opportunity.")
        } else {
            println(" Arbitrage: buy ${opportunity.buyExchange} @ ${opportunity.buyPrice} | " +
                    "sell ${opportunity.sellExchange} @ ${opportunity.sellPrice} | " +
                    "profit/unit ${opportunity.profitPerUnit}")
        }
    }

    private fun fmt(price: BigDecimal?): String = price?.toPlainString() ?: "-"
}

private class SimulationSteps(
    private val exchangeA: OrderBook,
    private val exchangeB: OrderBook
) {

    private val steps = mutableListOf<SimulationStep>()

    init {
        steps += SimulationStep("Seed both order books") {
            add(exchangeA, "A-ask-100", "100.00", "1.5", OrderSide.SELL)
            add(exchangeA, "A-bid-99", "99.00", "0.8", OrderSide.BUY)

            add(exchangeB, "B-ask-101", "101.00", "2.0", OrderSide.SELL)
            add(exchangeB, "B-bid-98", "98.00", "1.1", OrderSide.BUY)
        }

        steps += SimulationStep("New aggressive bidder on ExchangeB creates arbitrage") {
            add(exchangeB, "B-bid-102", "102.00", "0.6", OrderSide.BUY)
        }

        steps += SimulationStep("Seller on ExchangeA pulls liquidity, opportunity disappears") {
            cancel(exchangeA, "A-ask-100")
            add(exchangeA, "A-ask-103", "103.00", "1.0", OrderSide.SELL)
        }

        steps += SimulationStep("Final cleanup") {
            cancel(exchangeB, "B-bid-102")
            cancel(exchangeB, "B-ask-101")
        }
    }

    fun steps(): List<SimulationStep> = steps

    private fun add(book: OrderBook, id: String, price: String, quantity: String, side: OrderSide) {
        book.addOrder(
            LimitOrder(
                id = id,
                exchange = book.name,
                price = BigDecimal(price),
                quantity = BigDecimal(quantity),
                side = side
            )
        )
    }

    private fun cancel(book: OrderBook, id: String) {
        if (!book.cancelOrder(id)) {
            println("  Warning: tried to cancel $id on ${book.name} but it was missing.")
        }
    }
}

private data class SimulationStep(
    val description: String,
    val action: () -> Unit
)

