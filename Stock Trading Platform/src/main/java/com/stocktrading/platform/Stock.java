package com.stocktrading.platform;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Domain entity representing a tradable equity instrument.
 * Encapsulates symbol identity and simulated market pricing state.
 */
public class Stock {

    private final String symbol;
    private final String companyName;
    private BigDecimal currentPrice;
    private BigDecimal previousPrice;

    public Stock(String symbol, String companyName, BigDecimal initialPrice) {
        this.symbol = Objects.requireNonNull(symbol, "symbol").toUpperCase();
        this.companyName = Objects.requireNonNull(companyName, "companyName");
        this.currentPrice = scaleMoney(initialPrice);
        this.previousPrice = this.currentPrice;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getCompanyName() {
        return companyName;
    }

    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    public BigDecimal getPreviousPrice() {
        return previousPrice;
    }

    /**
     * Applies a random percentage swing to simulate live market movement.
     * Previous price is preserved so the UI can show directional change.
     */
    public void fluctuatePrice() {
        double swingPercent = ThreadLocalRandom.current().nextDouble(-3.0, 3.0);
        previousPrice = currentPrice;
        BigDecimal multiplier = BigDecimal.ONE.add(
                BigDecimal.valueOf(swingPercent).divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
        currentPrice = scaleMoney(currentPrice.multiply(multiplier));
        if (currentPrice.compareTo(BigDecimal.valueOf(10.00)) < 0) {
            currentPrice = BigDecimal.valueOf(10.00);
        }
    }

    public BigDecimal getPriceChange() {
        return currentPrice.subtract(previousPrice);
    }

    public BigDecimal getPriceChangePercent() {
        if (previousPrice.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return getPriceChange()
                .divide(previousPrice, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }

    private static BigDecimal scaleMoney(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return symbol + " (" + companyName + ")";
    }
}
