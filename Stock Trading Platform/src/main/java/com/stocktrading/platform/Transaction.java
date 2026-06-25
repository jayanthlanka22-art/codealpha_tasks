package com.stocktrading.platform;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Immutable audit record for every executed buy or sell operation.
 * Supports CSV serialization for durable transaction history persistence.
 */
public class Transaction {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final long id;
    private final TransactionType type;
    private final String symbol;
    private final int quantity;
    private final BigDecimal pricePerShare;
    private final BigDecimal totalAmount;
    private final LocalDateTime timestamp;

    public Transaction(long id, TransactionType type, String symbol, int quantity,
                       BigDecimal pricePerShare, LocalDateTime timestamp) {
        this.id = id;
        this.type = Objects.requireNonNull(type, "type");
        this.symbol = Objects.requireNonNull(symbol, "symbol").toUpperCase();
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        this.quantity = quantity;
        this.pricePerShare = pricePerShare.setScale(2, java.math.RoundingMode.HALF_UP);
        this.totalAmount = this.pricePerShare.multiply(BigDecimal.valueOf(quantity));
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
    }

    public long getId() {
        return id;
    }

    public TransactionType getType() {
        return type;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getPricePerShare() {
        return pricePerShare;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String toCsvLine() {
        return id + ","
                + type.name() + ","
                + symbol + ","
                + quantity + ","
                + pricePerShare.toPlainString() + ","
                + totalAmount.toPlainString() + ","
                + timestamp.format(FORMATTER);
    }

    public static Transaction fromCsvLine(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length != 7) {
            throw new IllegalArgumentException("Invalid transaction CSV line: " + line);
        }
        return new Transaction(
                Long.parseLong(parts[0]),
                TransactionType.valueOf(parts[1]),
                parts[2],
                Integer.parseInt(parts[3]),
                new BigDecimal(parts[4]),
                LocalDateTime.parse(parts[6], FORMATTER)
        );
    }

    @Override
    public String toString() {
        return String.format(
                "#%d | %s | %s x %d @ %s = %s | %s",
                id,
                type,
                symbol,
                quantity,
                CurrencyFormatter.format(pricePerShare),
                CurrencyFormatter.format(totalAmount),
                timestamp.format(FORMATTER)
        );
    }
}
