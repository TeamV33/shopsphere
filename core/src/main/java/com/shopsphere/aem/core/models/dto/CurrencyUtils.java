package com.shopsphere.aem.core.models.dto;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Formats monetary amounts in Indian Rupees (INR) using Indian digit grouping.
 */
public final class CurrencyUtils {

    private static final Locale INDIA_LOCALE = new Locale("en", "IN");

    private CurrencyUtils() {
    }

    public static String formatInr(final double amount) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(INDIA_LOCALE);
        boolean hasPaise = Math.abs(amount - Math.rint(amount)) > 0.004;
        formatter.setMinimumFractionDigits(hasPaise ? 2 : 0);
        formatter.setMaximumFractionDigits(2);
        return formatter.format(amount);
    }
}
