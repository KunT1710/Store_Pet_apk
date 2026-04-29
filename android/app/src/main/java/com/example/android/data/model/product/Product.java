package com.example.android.data.model.product;

import com.google.gson.annotations.SerializedName;

/**
 * Product model - products available for purchase
 */
public class Product {

    @SerializedName("_id")
    private String id;

    @SerializedName("category_id")
    private String categoryId;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("price")
    private double price;

    @SerializedName("stock_quantity")
    private int stockQuantity;

    @SerializedName("image")
    private String image;

    @SerializedName("is_active")
    private boolean isActive;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // Virtual fields
    private ProductCategory category;

    // Constructor
    public Product() {}

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public ProductCategory getCategory() {
        return category;
    }

    public void setCategory(ProductCategory category) {
        this.category = category;
    }

    // Helper methods
    public boolean hasImage() {
        return image != null && !image.isEmpty();
    }

    public boolean hasDescription() {
        return description != null && !description.isEmpty();
    }

    public boolean isInStock() {
        return stockQuantity > 0;
    }

    public boolean isLowStock() {
        return stockQuantity > 0 && stockQuantity <= 5;
    }

    public boolean isOutOfStock() {
        return stockQuantity <= 0;
    }

    public String getCategoryName() {
        return category != null ? category.getDisplayName() : "";
    }

    public String getFormattedPrice() {
        return com.example.android.core.utils.CurrencyFormatter.format(price);
    }

    public String getStockStatus() {
        if (isOutOfStock()) {
            return "Hết hàng";
        } else if (isLowStock()) {
            return "Sắp hết";
        }
        return "Còn hàng";
    }

    public int getStockStatusColor() {
        if (isOutOfStock()) {
            return 0xFFFF5252; // Red
        } else if (isLowStock()) {
            return 0xFFFF9800; // Orange
        }
        return 0xFF4CAF50; // Green
    }
}
