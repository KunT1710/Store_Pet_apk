package com.example.android.data.model.product;

import com.google.gson.annotations.SerializedName;

/**
 * ProductCategory model - categories for products
 */
public class ProductCategory {

    @SerializedName("_id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("is_active")
    private boolean isActive;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // Constructor
    public ProductCategory() {}

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    // Category type constants
    public static final String CATEGORY_FOOD = "food";
    public static final String CATEGORY_ACCESSORIES = "accessories";
    public static final String CATEGORY_TOYS = "toys";
    public static final String CATEGORY_MEDICINE = "medicine";
    public static final String CATEGORY_CLEANING = "cleaning";
    public static final String CATEGORY_OTHER = "other";

    // Helper methods
    public String getDisplayName() {
        if (name == null) {
            return "";
        }
        switch (name.toLowerCase()) {
            case CATEGORY_FOOD:
                return "Thức ăn";
            case CATEGORY_ACCESSORIES:
                return "Phụ kiện";
            case CATEGORY_TOYS:
                return "Đồ chơi";
            case CATEGORY_MEDICINE:
                return "Thuốc";
            case CATEGORY_CLEANING:
                return "Vệ sinh";
            default:
                return name;
        }
    }

    public int getIconResource() {
        if (name == null) {
            return 0;
        }
        switch (name.toLowerCase()) {
            case CATEGORY_FOOD:
                return 0; // R.drawable.ic_food
            case CATEGORY_ACCESSORIES:
                return 0; // R.drawable.ic_accessories
            case CATEGORY_TOYS:
                return 0; // R.drawable.ic_toys
            case CATEGORY_MEDICINE:
                return 0; // R.drawable.ic_medicine
            case CATEGORY_CLEANING:
                return 0; // R.drawable.ic_cleaning
            default:
                return 0; // R.drawable.ic_category
        }
    }
}
