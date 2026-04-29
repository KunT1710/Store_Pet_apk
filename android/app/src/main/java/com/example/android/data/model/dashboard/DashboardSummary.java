package com.example.android.data.model.dashboard;

import com.google.gson.annotations.SerializedName;

/**
 * DashboardSummary model - summary statistics for dashboard
 */
public class DashboardSummary {

    @SerializedName("totalOrders")
    private int totalOrders;

    @SerializedName("totalRevenue")
    private double totalRevenue;

    @SerializedName("totalCustomers")
    private int totalCustomers;

    @SerializedName("totalPets")
    private int totalPets;

    @SerializedName("pendingOrders")
    private int pendingOrders;

    @SerializedName("completedAppointments")
    private int completedAppointments;

    @SerializedName("todayAppointments")
    private int todayAppointments;

    @SerializedName("lowStockProducts")
    private int lowStockProducts;

    // Constructor
    public DashboardSummary() {}

    // Getters and Setters
    public int getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(int totalOrders) {
        this.totalOrders = totalOrders;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(double totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public int getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(int totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public int getTotalPets() {
        return totalPets;
    }

    public void setTotalPets(int totalPets) {
        this.totalPets = totalPets;
    }

    public int getPendingOrders() {
        return pendingOrders;
    }

    public void setPendingOrders(int pendingOrders) {
        this.pendingOrders = pendingOrders;
    }

    public int getCompletedAppointments() {
        return completedAppointments;
    }

    public void setCompletedAppointments(int completedAppointments) {
        this.completedAppointments = completedAppointments;
    }

    public int getTodayAppointments() {
        return todayAppointments;
    }

    public void setTodayAppointments(int todayAppointments) {
        this.todayAppointments = todayAppointments;
    }

    public int getLowStockProducts() {
        return lowStockProducts;
    }

    public void setLowStockProducts(int lowStockProducts) {
        this.lowStockProducts = lowStockProducts;
    }

    // Helper methods
    public String getFormattedRevenue() {
        return com.example.android.core.utils.CurrencyFormatter.format(totalRevenue);
    }

    public String getFormattedCompactRevenue() {
        return com.example.android.core.utils.CurrencyFormatter.formatCompact(totalRevenue);
    }
}
