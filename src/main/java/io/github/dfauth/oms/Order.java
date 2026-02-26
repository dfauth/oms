package io.github.dfauth.oms;

import java.util.concurrent.atomic.AtomicLong;

public class Order {

    private static final AtomicLong SEQUENCE = new AtomicLong();

    private final String orderId;
    private final String symbol;
    private final Side side;
    private final double price;
    private long quantity;
    private final long timestamp;

    public Order(String orderId, String symbol, Side side, double price, long quantity) {
        this.orderId = orderId;
        this.symbol = symbol;
        this.side = side;
        this.price = price;
        this.quantity = quantity;
        this.timestamp = SEQUENCE.incrementAndGet();
    }

    public String getOrderId() {
        return orderId;
    }

    public String getSymbol() {
        return symbol;
    }

    public Side getSide() {
        return side;
    }

    public double getPrice() {
        return price;
    }

    public long getQuantity() {
        return quantity;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void reduceQuantity(long amount) {
        this.quantity -= amount;
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + orderId + '\'' +
                ", symbol='" + symbol + '\'' +
                ", side=" + side +
                ", price=" + price +
                ", quantity=" + quantity +
                '}';
    }
}
