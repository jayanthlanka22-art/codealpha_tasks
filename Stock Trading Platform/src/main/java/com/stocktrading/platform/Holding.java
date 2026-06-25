package com.stocktrading.platform;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Value object representing an open position in a single stock symbol.
 * Tracks quantity and weighted-average cost basis for performance analytics.
 */
public class Holding {

    private final String symbol;
    private int quantity;
    private BigDecimal averageCostPerShare;

    public Holding(String symbol, int quantity, BigDecimal averageCostPerShare) {
        this.symbol = Objects.requireNonNull(symbol, "symbol").toUpperCase();
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        this.quantity = quantity;
        this.averageCostPerShare = scaleMoney(averageCostPerShare);
    }

    public String getSymbol() {
        return symbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getAverageCostPerShare() {
        return averageCostPerShare;
    }

    /**
     * Recalculates weighted-average cost when additional shares are purchased.
     */
    public void addShares(int additionalQuantity, BigDecimal purchasePrice) {
        if (additionalQuantity <= 0) {
            throw new IllegalArgumentException("Additional quantity must be positive.");
        }
        BigDecimal existingCost = averageCostPerShare.multiply(BigDecimal.valueOf(quantity));
        BigDecimal addedCost = purchasePrice.multiply(BigDecimal.valueOf(additionalQuantity));
        quantity += additionalQuantity;
        averageCostPerShare = existingCost.add(addedCost)
                .divide(BigDecimal.valueOf(quantity), 2, RoundingMode.HALF_UP);
    }

    public void removeShares(int sharesToRemove) {
        if (sharesToRemove <= 0) {
            throw new IllegalArgumentException("Shares to remove must be positive.");
        }
        if (sharesToRemove > quantity) {
            throw new IllegalArgumentException("Cannot remove more shares than held.");
        }
        quantity -= sharesToRemove;
    }

    public BigDecimal getCostBasis() {
        return averageCostPerShare.multiply(BigDecimal.valueOf(quantity));
    }

    public BigDecimal getMarketValue(BigDecimal currentMarketPrice) {
        return currentMarketPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public BigDecimal getUnrealizedGainLoss(BigDecimal currentMarketPrice) {
        return getMarketValue(currentMarketPrice).subtract(getCostBasis());
    }

    private static BigDecimal scaleMoney(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
