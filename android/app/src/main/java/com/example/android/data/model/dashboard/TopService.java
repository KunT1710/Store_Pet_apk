package com.example.android.data.model.dashboard;

import com.google.gson.annotations.SerializedName;

import com.example.android.data.model.service.Service;

/**
 * TopService model - most popular services for dashboard
 */
public class TopService {

    @SerializedName("service")
    private Service service;

    @SerializedName("bookingCount")
    private int bookingCount;

    @SerializedName("revenue")
    private double revenue;

    @SerializedName("rating")
    private float rating;

    // Constructor
    public TopService() {}

    // Getters and Setters
    public Service getService() {
        return service;
    }

    public void setService(Service service) {
        this.service = service;
    }

    public int getBookingCount() {
        return bookingCount;
    }

    public void setBookingCount(int bookingCount) {
        this.bookingCount = bookingCount;
    }

    public double getRevenue() {
        return revenue;
    }

    public void setRevenue(double revenue) {
        this.revenue = revenue;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    // Helper methods
    public String getServiceName() {
        return service != null ? service.getName() : "";
    }

    public String getFormattedRevenue() {
        return com.example.android.core.utils.CurrencyFormatter.format(revenue);
    }

    public String getBookingCountDisplay() {
        return bookingCount + " lượt";
    }
}
