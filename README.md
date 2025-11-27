## Cross-Exchange Arbitrage Detector (Kotlin)

This project implements a small, self-contained arbitrage monitoring system written in Kotlin. It models two exchange order books, continuously reports their best bid/ask prices, and detects cross-exchange arbitrage opportunities during a simple simulation.

### Data Structure Choice

- **Order storage**: each `OrderBook` tracks raw orders in a hash map by their unique ID for O(1) lookups when cancelling.
- **Price levels**: best bid/ask queries are served from two `TreeMap<BigDecimal, MutableSet<String>>` structures. Tree maps maintain sorted order, so retrieving the highest bid (`lastKey()`) or lowest ask (`firstKey()`) is O(log n) for updates and O(1) for reads, which is ideal for frequently queried best prices.
- **Opportunity reporting**: the arbitrage detector evaluates both exchange directions (A→B and B→A) and returns a structured `ArbitrageOpportunity` data class describing where to buy/sell and the per-unit profit.

### Running the Simulation

```bash
./gradlew run
```

The simulation logs each step, the resulting best bid/ask per exchange, and whether an arbitrage opportunity exists. At least one opportunity appears and later disappears due to order changes, demonstrating the detector in action.

