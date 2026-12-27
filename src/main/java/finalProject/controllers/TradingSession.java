package finalProject.controllers;

import java.util.List;

/** One replay. The cursor is independent from the chart's zoom level. */
final class TradingSession {
    private List<MarketData.Bar> bars;
    private int row;
    private double cash;
    private int shares;
    private double averageCost;

    TradingSession(List<MarketData.Bar> bars, double cash) {
        this.cash = cash;
        setBars(bars);
    }

    void setBars(List<MarketData.Bar> bars) {
        if (bars.isEmpty()) throw new IllegalArgumentException("Empty price history");
        this.bars = List.copyOf(bars);
        row = Math.min(100, bars.size());
    }

    int row() { return row; }
    int size() { return bars.size(); }
    boolean hasNext() { return row < bars.size(); }
    boolean advance() {
        if (!hasNext()) return false;
        row++;
        return true;
    }

    List<MarketData.Bar> window(int width) {
        if (width < 1) throw new IllegalArgumentException("Width must be positive");
        return bars.subList(Math.max(0, row - width), row);
    }

    double price() { return bars.get(row - 1).close(); }
    double cash() { return cash; }
    int shares() { return shares; }
    double position() { return shares * averageCost; }
    double profit() {
        double result = shares * (price() - averageCost);
        return result == 0 ? 0.0 : result;  // Avoid displaying -0.00 on a short at entry.
    }
    double percent() { return shares == 0 ? 0 : profit() / Math.abs(position()) * 100; }

    void buy() { trade(1); }
    void sell() { trade(-1); }

    // Keep the original simulator's one-unit orders and ability to sell short.
    private void trade(int change) {
        double price = price();
        if (shares == 0 || Integer.signum(shares) == change) {
            averageCost += (price - averageCost) / (Math.abs(shares) + 1);
        }
        cash -= change * price;
        shares += change;
        if (shares == 0) averageCost = 0;
    }
}
