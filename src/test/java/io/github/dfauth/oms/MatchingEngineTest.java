package io.github.dfauth.oms;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MatchingEngineTest {

    private MatchingEngine engine;

    @BeforeEach
    void setUp() {
        engine = new MatchingEngine();
    }

    @Test
    void noMatchWhenBuyPriceBelowAsk() {
        engine.submit(new Order("S1", "EUR/USD", Side.SELL, 1.12, 100));
        List<Trade> trades = engine.submit(new Order("B1", "EUR/USD", Side.BUY, 1.10, 100));
        assertTrue(trades.isEmpty());
    }

    @Test
    void fullMatchWhenPricesEqual() {
        engine.submit(new Order("S1", "EUR/USD", Side.SELL, 1.10, 100));
        List<Trade> trades = engine.submit(new Order("B1", "EUR/USD", Side.BUY, 1.10, 100));

        assertEquals(1, trades.size());
        Trade trade = trades.getFirst();
        assertEquals("EUR/USD", trade.symbol());
        assertEquals("B1", trade.buyOrderId());
        assertEquals("S1", trade.sellOrderId());
        assertEquals(1.10, trade.price());
        assertEquals(100, trade.quantity());
    }

    @Test
    void tradeExecutesAtRestingAskPrice() {
        engine.submit(new Order("S1", "EUR/USD", Side.SELL, 1.10, 100));
        List<Trade> trades = engine.submit(new Order("B1", "EUR/USD", Side.BUY, 1.12, 100));

        assertEquals(1, trades.size());
        assertEquals(1.10, trades.getFirst().price());
        assertEquals(100, trades.getFirst().quantity());
    }

    @Test
    void tradeExecutesAtRestingBidPrice() {
        engine.submit(new Order("B1", "EUR/USD", Side.BUY, 1.12, 100));
        List<Trade> trades = engine.submit(new Order("S1", "EUR/USD", Side.SELL, 1.10, 100));

        assertEquals(1, trades.size());
        assertEquals(1.12, trades.getFirst().price());
        assertEquals(100, trades.getFirst().quantity());
    }

    @Test
    void partialFillLeavesRemainderInBook() {
        engine.submit(new Order("S1", "EUR/USD", Side.SELL, 1.10, 150));
        List<Trade> trades = engine.submit(new Order("B1", "EUR/USD", Side.BUY, 1.10, 100));

        assertEquals(1, trades.size());
        assertEquals(100, trades.getFirst().quantity());

        OrderBook book = engine.getOrderBook("EUR/USD");
        assertNotNull(book);
        assertFalse(book.getAsks().isEmpty());
        assertEquals(50, book.getAsks().peek().getQuantity());
    }

    @Test
    void buyOrderMatchesMultipleSellOrdersByPricePriority() {
        engine.submit(new Order("S1", "EUR/USD", Side.SELL, 1.11, 50));
        engine.submit(new Order("S2", "EUR/USD", Side.SELL, 1.10, 50));
        List<Trade> trades = engine.submit(new Order("B1", "EUR/USD", Side.BUY, 1.12, 100));

        assertEquals(2, trades.size());
        // Lowest ask (1.10) matched first
        assertEquals(1.10, trades.get(0).price());
        assertEquals(1.11, trades.get(1).price());
    }

    @Test
    void sellOrderMatchesBestBidFirst() {
        engine.submit(new Order("B1", "AAPL", Side.BUY, 150.00, 50));
        engine.submit(new Order("B2", "AAPL", Side.BUY, 151.00, 50));
        List<Trade> trades = engine.submit(new Order("S1", "AAPL", Side.SELL, 149.00, 100));

        assertEquals(2, trades.size());
        // Highest bid (151.00) matched first
        assertEquals(151.00, trades.get(0).price());
        assertEquals(150.00, trades.get(1).price());
    }

    @Test
    void ordersForDifferentSymbolsAreIsolated() {
        engine.submit(new Order("S1", "EUR/USD", Side.SELL, 1.10, 100));
        List<Trade> trades = engine.submit(new Order("B1", "AAPL", Side.BUY, 150.00, 100));
        assertTrue(trades.isEmpty());
    }

    @Test
    void fifoWithinSamePriceLevel() {
        engine.submit(new Order("S1", "EUR/USD", Side.SELL, 1.10, 50));
        engine.submit(new Order("S2", "EUR/USD", Side.SELL, 1.10, 50));
        List<Trade> trades = engine.submit(new Order("B1", "EUR/USD", Side.BUY, 1.10, 50));

        // S1 arrived first, so it should be matched
        assertEquals(1, trades.size());
        assertEquals("S1", trades.getFirst().sellOrderId());
    }

    @Test
    void incomingOrderFullyConsumedByMultipleRestingOrders() {
        engine.submit(new Order("S1", "EUR/USD", Side.SELL, 1.10, 30));
        engine.submit(new Order("S2", "EUR/USD", Side.SELL, 1.10, 30));
        engine.submit(new Order("S3", "EUR/USD", Side.SELL, 1.10, 30));
        List<Trade> trades = engine.submit(new Order("B1", "EUR/USD", Side.BUY, 1.10, 75));

        assertEquals(3, trades.size());
        long totalTraded = trades.stream().mapToLong(Trade::quantity).sum();
        assertEquals(75, totalTraded);

        // S3 partially filled; 15 units remain in ask book
        OrderBook book = engine.getOrderBook("EUR/USD");
        assertEquals(15, book.getAsks().peek().getQuantity());
    }
}
