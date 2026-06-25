package com.hotel.reservation.util;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Formats monetary values in Indian Rupees (INR).
 */
public final class CurrencyUtils {

    private static final NumberFormat INR_FORMAT =
            NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

    private CurrencyUtils() {
    }

    public static String format(double amount) {
        return INR_FORMAT.format(amount);
    }
}
