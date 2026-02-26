package io.github.dfauth.oms;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central matching engine. Maintains one OrderBook per trading symbol.
 * Thread-safe at the engine level; symbol-level concurrency handled by ConcurrentHashMap.
 */
public class MatchingEngine {

    private final Map<String, OrderBook> books = new ConcurrentHashMap<>();

    /**
     * Submit an order to the engine. Returns the list of trades immediately produced.
     */
    public List<Trade> submit(Order order) {
        OrderBook book = books.computeIfAbsent(order.getSymbol(), OrderBook::new);
        return book.addOrder(order);
    }

    public OrderBook getOrderBook(String symbol) {
        return books.get(symbol);
    }
}
