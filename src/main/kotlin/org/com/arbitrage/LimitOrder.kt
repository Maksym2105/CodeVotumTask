package org.com.arbitrage

import java.math.BigDecimal

data class LimitOrder(
    val id: String,
    val exchange: String,
    val price: BigDecimal,
    val quantity: BigDecimal,
    val side: OrderSide
)

