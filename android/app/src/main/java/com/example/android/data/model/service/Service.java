package com.example.android.data.model.service;

import com.google.gson.annotations.SerializedName;

/**
 * Service model - services offered by the store
 */
public class Service {

    @SerializedName("_id")
    private String id;

    @SerializedName("category_id")
    private String categoryId;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("duration_minutes")
    private Integer durationMinutes;

    @SerializedName("base_price")
    private double basePrice;

    @SerializedName("image")
    private String image;

    @SerializedName("is_active")
    private boolean isActive;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    @SerializedName("average_rating")
    private double averageRating;

    // Virtual fields
    private ServiceCategory category;

    // Constructor
    public Service() {}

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

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        this.basePrice = basePrice;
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

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public ServiceCategory getCategory() {
        return category;
    }

    public void setCategory(ServiceCategory category) {
        this.category = category;
    }

    // Helper methods
    public boolean hasDescription() {
        return description != null && !description.isEmpty();
    }

    public boolean hasDuration() {
        return durationMinutes != null && durationMinutes > 0;
    }

    public String getCategoryName() {
        return category != null ? category.getDisplayName() : "";
    }

    public String getFormattedPrice() {
        return com.example.android.core.utils.CurrencyFormatter.format(basePrice);
    }

    public String getDurationDisplay() {
        if (!hasDuration()) {
            return "Không giới hạn";
        }
        int hours = durationMinutes / 60;
        int minutes = durationMinutes % 60;
        if (hours > 0 && minutes > 0) {
            return hours + "h " + minutes + "p";
        } else if (hours > 0) {
            return hours + " giờ";
        } else {
            return minutes + " phút";
        }
    }

    public String getPriceAndDuration() {
        return getFormattedPrice() + " • " + getDurationDisplay();
    }
}
