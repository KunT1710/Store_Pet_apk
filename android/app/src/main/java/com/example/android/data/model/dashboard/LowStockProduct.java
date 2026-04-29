package com.example.android.data.model.dashboard;

import com.google.gson.annotations.SerializedName;

import com.example.android.data.model.product.Product;

/**
 * LowStockProduct model - products with low stock for dashboard
 */
public class LowStockProduct {

    @SerializedName("product")
    private Product product;

    @SerializedName("stock_quantity")
    private int stockQuantity;

    @SerializedName("threshold")
    private int threshold;

    // Constructor
    public LowStockProduct() {}

    // Getters and Setters
    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public int getThreshold() {
        return threshold;
    }

    public void setThreshold(int threshold) {
        this.threshold = threshold;
    }

    // Helper methods
    public String getProductName() {
        return product != null ? product.getName() : "";
    }

    public boolean isCritical() {
        return stockQuantity == 0;
    }

    public int getStockPercentage() {
        if (threshold <= 0) return 0;
        return (int) ((stockQuantity * 100.0) / threshold);
    }
}
