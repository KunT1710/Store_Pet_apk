package com.example.android.core.utils;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utility class for formatting currency values
 * Uses Vietnamese Dong (VND) format by default
 */
public class CurrencyFormatter {

    private static final Locale VIETNAM_LOCALE = new Locale("vi", "VN");
    private static final NumberFormat defaultFormatter = NumberFormat.getCurrencyInstance(VIETNAM_LOCALE);
    private static final NumberFormat numberFormatter = NumberFormat.getNumberInstance(VIETNAM_LOCALE);

    static {
        defaultFormatter.setMaximumFractionDigits(0);
        numberFormatter.setMaximumFractionDigits(0);
    }

    /**
     * Format amount as Vietnamese Dong
     */
    public static String format(double amount) {
        return defaultFormatter.format(amount);
    }

    /**
     * Format amount with custom suffix
     */
    public static String formatWithSuffix(double amount) {
        return format(amount) + "đ";
    }

    /**
     * Format amount as compact (1.5M, 200K, etc.)
     */
    public static String formatCompact(double amount) {
        Locale locale = Locale.getDefault();
        if (amount >= 1_000_000_000) {
            return String.format(locale, "%.1fB", amount / 1_000_000_000);
        } else if (amount >= 1_000_000) {
            return String.format(locale, "%.1fM", amount / 1_000_000);
        } else if (amount >= 1_000) {
            return String.format(locale, "%.1fK", amount / 1_000);
        } else {
            return format(amount);
        }
    }

    /**
     * Format amount without currency symbol
     */
    public static String formatNumber(double amount) {
        numberFormatter.setMinimumFractionDigits(0);
        numberFormatter.setMaximumFractionDigits(0);
        return numberFormatter.format(amount);
    }

    /**
     * Format amount with thousand separators
     */
    public static String formatWithSeparators(double amount) {
        return String.format(VIETNAM_LOCALE, "%,.0f", amount);
    }

    /**
     * Format price range
     */
    public static String formatRange(double min, double max) {
        return format(min) + " - " + format(max);
    }

    /**
     * Parse currency string to double
     */
    public static double parse(String currencyString) {
        if (currencyString == null || currencyString.isEmpty()) {
            return 0;
        }
        try {
            String cleaned = currencyString
                    .replaceAll("[^\\d.]", "")
                    .replace(",", ".");
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Format discount percentage
     */
    public static String formatDiscount(int percentage) {
        return "-" + percentage + "%";
    }

    /**
     * Format loyalty points
     */
    public static String formatPoints(int points) {
        return formatNumber(points) + " điểm";
    }
}
