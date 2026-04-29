package com.example.android.core.utils;

/**
 * Utility class for currency calculations
 */
public class CurrencyUtils {

    /**
     * Calculate discount amount from original and discounted price
     */
    public static double calculateDiscount(double originalPrice, double discountedPrice) {
        if (originalPrice <= 0) return 0;
        return Math.max(0, originalPrice - discountedPrice);
    }

    /**
     * Calculate discount percentage
     */
    public static int calculateDiscountPercent(double originalPrice, double discountedPrice) {
        if (originalPrice <= 0) return 0;
        double discount = ((originalPrice - discountedPrice) / originalPrice) * 100;
        return (int) Math.round(Math.max(0, discount));
    }

    /**
     * Calculate discounted price
     */
    public static double calculateDiscountedPrice(double originalPrice, int discountPercent) {
        if (discountPercent <= 0) return originalPrice;
        if (discountPercent >= 100) return 0;
        return originalPrice * (100 - discountPercent) / 100;
    }

    /**
     * Calculate total from price and quantity
     */
    public static double calculateTotal(double price, int quantity) {
        return price * quantity;
    }

    /**
     * Calculate total with discount
     */
    public static double calculateTotalWithDiscount(double price, int quantity, int discountPercent) {
        double subtotal = calculateTotal(price, quantity);
        return calculateDiscountedPrice(subtotal, discountPercent);
    }

    /**
     * Calculate final price after applying promotion
     */
    public static double applyPromotion(double price, double minOrderAmount, double discountAmount, double maxDiscount) {
        if (price < minOrderAmount) return price;
        double discount = Math.min(discountAmount, maxDiscount);
        return Math.max(0, price - discount);
    }

    /**
     * Calculate percentage-based promotion
     */
    public static double applyPercentagePromotion(double price, double minOrderAmount, int discountPercent, double maxDiscount) {
        if (price < minOrderAmount) return price;
        double discount = price * discountPercent / 100;
        discount = Math.min(discount, maxDiscount);
        return Math.max(0, price - discount);
    }

    /**
     * Round to nearest thousand
     */
    public static double roundToNearestThousand(double amount) {
        return Math.round(amount / 1000) * 1000;
    }

    /**
     * Round to nearest hundred
     */
    public static double roundToNearestHundred(double amount) {
        return Math.round(amount / 100) * 100;
    }

    /**
     * Calculate shipping fee based on order amount
     */
    public static double calculateShippingFee(double orderAmount, double freeShippingThreshold) {
        if (orderAmount >= freeShippingThreshold) return 0;
        // Base shipping fee
        return 25000;
    }

    /**
     * Calculate order total with shipping
     */
    public static double calculateOrderTotal(double subtotal, double shippingFee, double discount) {
        return subtotal + shippingFee - discount;
    }

    /**
     * Calculate tax amount
     */
    public static double calculateTax(double amount, double taxRate) {
        if (taxRate <= 0 || taxRate > 100) return 0;
        return amount * taxRate / 100;
    }

    /**
     * Calculate amount from percentage
     */
    public static double calculatePercentage(double amount, int percentage) {
        return amount * percentage / 100;
    }

    /**
     * Calculate loyalty points earned
     */
    public static int calculateLoyaltyPoints(double amount, int pointsPerThousand) {
        return (int) (amount / 1000) * pointsPerThousand;
    }

    /**
     * Calculate amount to spend for next reward
     */
    public static double calculateAmountToNextReward(double currentSpent, double rewardThreshold) {
        if (currentSpent >= rewardThreshold) return 0;
        return rewardThreshold - currentSpent;
    }

    /**
     * Format cents to dollars or currency subunits
     */
    public static double centsToAmount(long cents) {
        return cents / 100.0;
    }

    /**
     * Format amount to cents
     */
    public static long amountToCents(double amount) {
        return (long) (amount * 100);
    }

    /**
     * Check if price is on sale
     */
    public static boolean isOnSale(double originalPrice, double currentPrice) {
        return currentPrice < originalPrice;
    }

    /**
     * Calculate savings amount
     */
    public static double calculateSavings(double originalPrice, double currentPrice) {
        return Math.max(0, originalPrice - currentPrice);
    }

    /**
     * Calculate savings percentage
     */
    public static int calculateSavingsPercent(double originalPrice, double currentPrice) {
        return calculateDiscountPercent(originalPrice, currentPrice);
    }
}
