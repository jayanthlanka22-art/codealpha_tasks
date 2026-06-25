package com.stocktrading.platform;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents the authenticated trader with cash balance, portfolio, and audit trail.
 * Composes Portfolio (has-a) rather than inheriting, preserving clear domain boundaries.
 */
public class User {

    private String username;
    private BigDecimal cashBalance;
    private final Portfolio portfolio;
    private final List<Transaction> transactionHistory;
    private long nextTransactionId;

    public User(String username, BigDecimal initialCash) {
        this.username = Objects.requireNonNull(username, "username");
        this.cashBalance = initialCash.setScale(2, RoundingMode.HALF_UP);
        this.portfolio = new Portfolio();
        this.transactionHistory = new ArrayList<>();
        this.nextTransactionId = 1L;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = Objects.requireNonNull(username, "username");
    }

    public BigDecimal getCashBalance() {
        return cashBalance;
    }

    public void setCashBalance(BigDecimal cashBalance) {
        this.cashBalance = cashBalance.setScale(2, RoundingMode.HALF_UP);
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }

    public List<Transaction> getTransactionHistory() {
        return Collections.unmodifiableList(transactionHistory);
    }

    public long getNextTransactionId() {
        return nextTransactionId;
    }

    public void setNextTransactionId(long nextTransactionId) {
        this.nextTransactionId = nextTransactionId;
    }

    public void creditCash(BigDecimal amount) {
        cashBalance = cashBalance.add(amount).setScale(2, RoundingMode.HALF_UP);
    }

    public void debitCash(BigDecimal amount) {
        if (cashBalance.compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient cash balance.");
        }
        cashBalance = cashBalance.subtract(amount).setScale(2, RoundingMode.HALF_UP);
    }

    public void recordTransaction(Transaction transaction) {
        transactionHistory.add(transaction);
        nextTransactionId = Math.max(nextTransactionId, transaction.getId() + 1);
    }

    public void replaceTransactionHistory(List<Transaction> transactions) {
        transactionHistory.clear();
        transactionHistory.addAll(transactions);
        nextTransactionId = transactions.stream()
                .mapToLong(Transaction::getId)
                .max()
                .orElse(0L) + 1;
    }

    /**
     * Total net worth = liquid cash plus mark-to-market value of all holdings.
     */
    public BigDecimal getTotalPortfolioValue(Market market) {
        return cashBalance.add(portfolio.getHoldingsMarketValue(market))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
