package com.stocktrading.platform;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Simulated NSE/BSE environment pre-loaded with Indian equities (prices in INR).
 * Responsible for price discovery simulation and formatted market display.
 */
public class Market {

    private final Map<String, Stock> stocks;

    public Market() {
        stocks = new LinkedHashMap<>();
        initializeMarket();
    }

    private void initializeMarket() {
        registerStock(new Stock("RELIANCE", "Reliance Industries Ltd.", new BigDecimal("1425.80")));
        registerStock(new Stock("TCS", "Tata Consultancy Services", new BigDecimal("3985.50")));
        registerStock(new Stock("INFY", "Infosys Ltd.", new BigDecimal("1842.25")));
        registerStock(new Stock("HDFCBANK", "HDFC Bank Ltd.", new BigDecimal("1688.40")));
        registerStock(new Stock("ITC", "ITC Ltd.", new BigDecimal("462.75")));
    }

    private void registerStock(Stock stock) {
        stocks.put(stock.getSymbol(), stock);
    }

    public Optional<Stock> findStock(String symbol) {
        if (symbol == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(stocks.get(symbol.trim().toUpperCase()));
    }

    public Stock getStock(String symbol) {
        return findStock(symbol)
                .orElseThrow(() -> new IllegalArgumentException("Unknown symbol: " + symbol));
    }

    public List<Stock> getAllStocks() {
        return Collections.unmodifiableList(new ArrayList<>(stocks.values()));
    }

    public void simulatePriceMovement() {
        for (Stock stock : stocks.values()) {
            stock.fluctuatePrice();
        }
    }

    /**
     * Renders a tabular snapshot of all listed instruments and price deltas.
     */
    public String formatMarketDisplay() {
        StringBuilder builder = new StringBuilder();
        builder.append(System.lineSeparator());
        builder.append("=".repeat(76)).append(System.lineSeparator());
        builder.append(String.format("%-10s %-24s %14s %14s %10s%n",
                "SYMBOL", "COMPANY", "PRICE (INR)", "CHANGE", "CHANGE %"));
        builder.append("-".repeat(76)).append(System.lineSeparator());

        for (Stock stock : stocks.values()) {
            BigDecimal change = stock.getPriceChange();
            String changeSign = change.compareTo(BigDecimal.ZERO) >= 0 ? "+" : "";
            builder.append(String.format("%-10s %-24s %14s %s%13s %8s%%%n",
                    stock.getSymbol(),
                    truncate(stock.getCompanyName(), 24),
                    CurrencyFormatter.format(stock.getCurrentPrice()),
                    changeSign,
                    CurrencyFormatter.formatUnsigned(change),
                    stock.getPriceChangePercent().setScale(2, java.math.RoundingMode.HALF_UP).toPlainString()));
        }
        builder.append("=".repeat(76));
        return builder.toString();
    }

    private static String truncate(String value, int maxLength) {
        if (value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength - 3) + "...";
    }
}
