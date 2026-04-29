package com.example.android.data.model.dashboard;

import com.google.gson.annotations.SerializedName;

/**
 * RevenueStat model - revenue statistics for charts
 */
public class RevenueStat {

    @SerializedName("date")
    private String date;

    @SerializedName("revenue")
    private double revenue;

    @SerializedName("orders")
    private int orders;

    @SerializedName("label")
    private String label;

    // Constructor
    public RevenueStat() {}

    // Getters and Setters
    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public double getRevenue() {
        return revenue;
    }

    public void setRevenue(double revenue) {
        this.revenue = revenue;
    }

    public int getOrders() {
        return orders;
    }

    public void setOrders(int orders) {
        this.orders = orders;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    // Helper methods
    public String getFormattedRevenue() {
        return com.example.android.core.utils.CurrencyFormatter.format(revenue);
    }

    public String getFormattedCompactRevenue() {
        return com.example.android.core.utils.CurrencyFormatter.formatCompact(revenue);
    }
}
