package org.com.arbitrage

import java.math.BigDecimal
import java.util.TreeMap

/**
 * Maintains the visible portion of an exchange order book.
 * TreeMaps let us retrieve best bid/ask in O(1) while keeping
 * updates logarithmic, which is a good fit for simulation speed.
 */
class OrderBook(val name: String) {
    private val ordersById = mutableMapOf<String, LimitOrder>()
    private val bids = TreeMap<BigDecimal, MutableSet<String>>() // ascending order
    private val asks = TreeMap<BigDecimal, MutableSet<String>>() // ascending order

    fun addOrder(order: LimitOrder) {
        require(order.exchange == name) { "Order belongs to ${order.exchange}, cannot add to $name" }
        require(ordersById[order.id] == null) { "Order with id ${order.id} already exists" }

        ordersById[order.id] = order
        when (order.side) {
            OrderSide.BUY -> addToLevels(bids, order.price, order.id)
            OrderSide.SELL -> addToLevels(asks, order.price, order.id)
        }
    }

    fun cancelOrder(orderId: String): Boolean {
        val order = ordersById.remove(orderId) ?: return false
        val levels = if (order.side == OrderSide.BUY) bids else asks
        removeFromLevels(levels, order.price, order.id)
        return true
    }

    fun bestBid(): BigDecimal? = bids.lastEntry()?.key

    fun bestAsk(): BigDecimal? = asks.firstEntry()?.key

    fun isEmpty(): Boolean = ordersById.isEmpty()

    private fun addToLevels(levels: TreeMap<BigDecimal, MutableSet<String>>, price: BigDecimal, orderId: String) {
        levels.computeIfAbsent(price) { mutableSetOf() }
            .add(orderId)
    }

    private fun removeFromLevels(levels: TreeMap<BigDecimal, MutableSet<String>>, price: BigDecimal, orderId: String) {
        val ids = levels[price] ?: return
        ids.remove(orderId)
        if (ids.isEmpty()) {
            levels.remove(price)
        }
    }
}

