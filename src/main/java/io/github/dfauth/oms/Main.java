package io.github.dfauth.oms;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        MatchingEngine engine = new MatchingEngine();

        System.out.println("=== EUR/USD ===");

        // No match: buy price below ask
        submit(engine, new Order("O1", "EUR/USD", Side.BUY,  1.10, 100));
        submit(engine, new Order("O2", "EUR/USD", Side.SELL, 1.12,  50));

        // Buy price crosses the resting ask at 1.12 -> trade at 1.12
        submit(engine, new Order("O3", "EUR/USD", Side.BUY,  1.13, 200));

        // Sell price crosses resting bid at 1.10; also partially fills O3 remainder
        submit(engine, new Order("O4", "EUR/USD", Side.SELL, 1.09, 300));

        System.out.println();
        System.out.println("=== AAPL ===");

        submit(engine, new Order("O5", "AAPL", Side.BUY,  150.00, 10));
        submit(engine, new Order("O6", "AAPL", Side.SELL, 150.00, 10));
    }

    private static void submit(MatchingEngine engine, Order order) {
        System.out.printf("Submitting %s%n", order);
        List<Trade> trades = engine.submit(order);
        if (trades.isEmpty()) {
            System.out.println("  -> no match, order resting in book");
        } else {
            trades.forEach(t -> System.out.println("  -> " + t));
        }
    }
}
