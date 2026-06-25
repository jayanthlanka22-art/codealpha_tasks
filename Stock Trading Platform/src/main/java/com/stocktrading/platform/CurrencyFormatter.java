package com.stocktrading.platform;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Formats monetary amounts in Indian Rupees (INR) with lakh/crore-style grouping.
 * Example: 500000.00 → ₹5,00,000.00
 */
public final class CurrencyFormatter {

    public static final String SYMBOL = "\u20B9";
    public static final String CODE = "INR";

    private CurrencyFormatter() {
    }

    public static String format(BigDecimal amount) {
        BigDecimal scaled = amount.setScale(2, RoundingMode.HALF_UP);
        boolean negative = scaled.signum() < 0;
        String plain = scaled.abs().toPlainString();
        int dotIndex = plain.indexOf('.');
        String integerPart = dotIndex >= 0 ? plain.substring(0, dotIndex) : plain;
        String decimalPart = dotIndex >= 0 ? plain.substring(dotIndex) : ".00";
        String formatted = applyIndianGrouping(integerPart) + decimalPart;
        return negative ? "-" + SYMBOL + formatted : SYMBOL + formatted;
    }

    public static String formatUnsigned(BigDecimal amount) {
        BigDecimal scaled = amount.setScale(2, RoundingMode.HALF_UP).abs();
        String plain = scaled.toPlainString();
        int dotIndex = plain.indexOf('.');
        String integerPart = dotIndex >= 0 ? plain.substring(0, dotIndex) : plain;
        String decimalPart = dotIndex >= 0 ? plain.substring(dotIndex) : ".00";
        return SYMBOL + applyIndianGrouping(integerPart) + decimalPart;
    }

    private static String applyIndianGrouping(String integerPart) {
        if (integerPart.length() <= 3) {
            return integerPart;
        }
        String lastThree = integerPart.substring(integerPart.length() - 3);
        String remaining = integerPart.substring(0, integerPart.length() - 3);
        StringBuilder grouped = new StringBuilder();
        while (remaining.length() > 2) {
            grouped.insert(0, remaining.substring(remaining.length() - 2) + ",");
            remaining = remaining.substring(0, remaining.length() - 2);
        }
        if (!remaining.isEmpty()) {
            grouped.insert(0, remaining + ",");
        }
        return grouped + lastThree;
    }
}
