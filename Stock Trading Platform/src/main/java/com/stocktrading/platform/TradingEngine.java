package com.stocktrading.platform;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Application service encapsulating buy/sell business rules and trade orchestration.
 * Validates funds and share ownership before mutating User state.
 */
public class TradingEngine {

    private final Market market;

    public TradingEngine(Market market) {
        this.market = market;
    }

    /**
     * Executes a market buy at the current simulated price.
     *
     * @return descriptive result message for console feedback
     */
    public String buyShares(User user, String symbol, int quantity) {
        if (quantity <= 0) {
            return "Purchase failed: quantity must be a positive whole number.";
        }

        Stock stock;
        try {
            stock = market.getStock(symbol);
        } catch (IllegalArgumentException ex) {
            return "Purchase failed: symbol '" + symbol + "' is not listed on the exchange.";
        }

        BigDecimal pricePerShare = stock.getCurrentPrice();
        BigDecimal totalCost = pricePerShare.multiply(BigDecimal.valueOf(quantity));

        if (user.getCashBalance().compareTo(totalCost) < 0) {
            return String.format(
                    "Purchase failed: insufficient funds. Required %s, available %s.",
                    CurrencyFormatter.format(totalCost),
                    CurrencyFormatter.format(user.getCashBalance()));
        }

        user.debitCash(totalCost);
        user.getPortfolio().addPurchase(stock.getSymbol(), quantity, pricePerShare);

        Transaction transaction = new Transaction(
                user.getNextTransactionId(),
                TransactionType.BUY,
                stock.getSymbol(),
                quantity,
                pricePerShare,
                LocalDateTime.now());
        user.recordTransaction(transaction);

        return String.format(
                "BUY executed: %d shares of %s at %s each (total %s). Cash remaining: %s.",
                quantity,
                stock.getSymbol(),
                CurrencyFormatter.format(pricePerShare),
                CurrencyFormatter.format(totalCost),
                CurrencyFormatter.format(user.getCashBalance()));
    }

    /**
     * Executes a market sell at the current simulated price.
     *
     * @return descriptive result message for console feedback
     */
    public String sellShares(User user, String symbol, int quantity) {
        if (quantity <= 0) {
            return "Sale failed: quantity must be a positive whole number.";
        }

        Stock stock;
        try {
            stock = market.getStock(symbol);
        } catch (IllegalArgumentException ex) {
            return "Sale failed: symbol '" + symbol + "' is not listed on the exchange.";
        }

        int ownedShares = user.getPortfolio().getShareCount(stock.getSymbol());
        if (ownedShares == 0) {
            return "Sale failed: you do not own any shares of " + stock.getSymbol() + ".";
        }
        if (quantity > ownedShares) {
            return String.format(
                    "Sale failed: you own %d share(s) of %s but attempted to sell %d.",
                    ownedShares,
                    stock.getSymbol(),
                    quantity);
        }

        BigDecimal pricePerShare = stock.getCurrentPrice();
        BigDecimal totalProceeds = pricePerShare.multiply(BigDecimal.valueOf(quantity));

        user.getPortfolio().removeShares(stock.getSymbol(), quantity);
        user.creditCash(totalProceeds);

        Transaction transaction = new Transaction(
                user.getNextTransactionId(),
                TransactionType.SELL,
                stock.getSymbol(),
                quantity,
                pricePerShare,
                LocalDateTime.now());
        user.recordTransaction(transaction);

        return String.format(
                "SELL executed: %d shares of %s at %s each (total %s). Cash balance: %s.",
                quantity,
                stock.getSymbol(),
                CurrencyFormatter.format(pricePerShare),
                CurrencyFormatter.format(totalProceeds),
                CurrencyFormatter.format(user.getCashBalance()));
    }
}
