package com.stocktrading.platform;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Aggregate root for the user's equity positions.
 * Owns holdings and exposes portfolio-level valuation and P&amp;L analytics.
 */
public class Portfolio {

    private final Map<String, Holding> holdings;

    public Portfolio() {
        this.holdings = new LinkedHashMap<>();
    }

    public void addPurchase(String symbol, int quantity, BigDecimal purchasePrice) {
        String normalizedSymbol = symbol.toUpperCase();
        Holding existing = holdings.get(normalizedSymbol);
        if (existing == null) {
            holdings.put(normalizedSymbol, new Holding(normalizedSymbol, quantity, purchasePrice));
        } else {
            existing.addShares(quantity, purchasePrice);
        }
    }

    public void removeShares(String symbol, int quantity) {
        String normalizedSymbol = symbol.toUpperCase();
        Holding holding = holdings.get(normalizedSymbol);
        if (holding == null) {
            throw new IllegalStateException("No holding found for symbol: " + normalizedSymbol);
        }
        holding.removeShares(quantity);
        if (holding.getQuantity() == 0) {
            holdings.remove(normalizedSymbol);
        }
    }

    public Optional<Holding> getHolding(String symbol) {
        return Optional.ofNullable(holdings.get(symbol.toUpperCase()));
    }

    public int getShareCount(String symbol) {
        return getHolding(symbol).map(Holding::getQuantity).orElse(0);
    }

    public List<Holding> getAllHoldings() {
        return Collections.unmodifiableList(new ArrayList<>(holdings.values()));
    }

    public boolean isEmpty() {
        return holdings.isEmpty();
    }

    /**
     * Sum of (quantity * current market price) across all open positions.
     */
    public BigDecimal getHoldingsMarketValue(Market market) {
        BigDecimal total = BigDecimal.ZERO;
        for (Holding holding : holdings.values()) {
            Stock stock = market.getStock(holding.getSymbol());
            total = total.add(holding.getMarketValue(stock.getCurrentPrice()));
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Original capital deployed into currently held shares (cost basis).
     */
    public BigDecimal getTotalCostBasis() {
        BigDecimal total = BigDecimal.ZERO;
        for (Holding holding : holdings.values()) {
            total = total.add(holding.getCostBasis());
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Unrealized gain/loss: current market value minus original purchase cost.
     */
    public BigDecimal getUnrealizedGainLoss(Market market) {
        return getHoldingsMarketValue(market).subtract(getTotalCostBasis());
    }

    public void clear() {
        holdings.clear();
    }

    public void restoreHolding(String symbol, int quantity, BigDecimal averageCost) {
        holdings.put(symbol.toUpperCase(), new Holding(symbol, quantity, averageCost));
    }
}
