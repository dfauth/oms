package io.github.dfauth.oms;

public record Trade(String symbol, String buyOrderId, String sellOrderId, double price, long quantity) {

    @Override
    public String toString() {
        return "Trade{" +
                "symbol='" + symbol + '\'' +
                ", buyOrderId='" + buyOrderId + '\'' +
                ", sellOrderId='" + sellOrderId + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                '}';
    }
}
