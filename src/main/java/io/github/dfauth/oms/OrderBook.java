package io.github.dfauth.oms;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Per-symbol order book maintaining bids and asks in price-time priority order.
 *
 * Bids (buy orders):  max-heap by price, then FIFO within same price level.
 * Asks (sell orders): min-heap by price, then FIFO within same price level.
 *
 * A match occurs when the best bid price >= best ask price.
 * Trades execute at the resting order's price (price-time priority).
 */
public class OrderBook {

    private final String symbol;

    // Highest bid first; ties broken by arrival order (earliest first)
    private final PriorityQueue<Order> bids = new PriorityQueue<>(
            Comparator.comparingDouble(Order::getPrice).reversed()
                      .thenComparingLong(Order::getTimestamp)
    );

    // Lowest ask first; ties broken by arrival order (earliest first)
    private final PriorityQueue<Order> asks = new PriorityQueue<>(
            Comparator.comparingDouble(Order::getPrice)
                      .thenComparingLong(Order::getTimestamp)
    );

    public OrderBook(String symbol) {
        this.symbol = symbol;
    }

    /**
     * Accept an incoming order, attempt to match it against resting orders,
     * and return the list of trades produced.
     */
    public List<Trade> addOrder(Order order) {
        List<Trade> trades = new ArrayList<>();
        if (order.getSide() == Side.BUY) {
            matchBuyOrder(order, trades);
            if (order.getQuantity() > 0) {
                bids.add(order);
            }
        } else {
            matchSellOrder(order, trades);
            if (order.getQuantity() > 0) {
                asks.add(order);
            }
        }
        return trades;
    }

    private void matchBuyOrder(Order buyOrder, List<Trade> trades) {
        while (!asks.isEmpty() && buyOrder.getQuantity() > 0) {
            Order bestAsk = asks.peek();
            if (buyOrder.getPrice() >= bestAsk.getPrice()) {
                asks.poll();
                long tradeQty = Math.min(buyOrder.getQuantity(), bestAsk.getQuantity());
                trades.add(new Trade(symbol, buyOrder.getOrderId(), bestAsk.getOrderId(), bestAsk.getPrice(), tradeQty));
                buyOrder.reduceQuantity(tradeQty);
                bestAsk.reduceQuantity(tradeQty);
                if (bestAsk.getQuantity() > 0) {
                    asks.add(bestAsk);
                }
            } else {
                break;
            }
        }
    }

    private void matchSellOrder(Order sellOrder, List<Trade> trades) {
        while (!bids.isEmpty() && sellOrder.getQuantity() > 0) {
            Order bestBid = bids.peek();
            if (sellOrder.getPrice() <= bestBid.getPrice()) {
                bids.poll();
                long tradeQty = Math.min(sellOrder.getQuantity(), bestBid.getQuantity());
                trades.add(new Trade(symbol, bestBid.getOrderId(), sellOrder.getOrderId(), bestBid.getPrice(), tradeQty));
                sellOrder.reduceQuantity(tradeQty);
                bestBid.reduceQuantity(tradeQty);
                if (bestBid.getQuantity() > 0) {
                    bids.add(bestBid);
                }
            } else {
                break;
            }
        }
    }

    public String getSymbol() {
        return symbol;
    }

    public PriorityQueue<Order> getBids() {
        return bids;
    }

    public PriorityQueue<Order> getAsks() {
        return asks;
    }
}
