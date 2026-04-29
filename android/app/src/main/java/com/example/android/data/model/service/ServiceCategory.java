package com.example.android.data.model.service;

import com.google.gson.annotations.SerializedName;

/**
 * ServiceCategory model - categories for services
 */
public class ServiceCategory {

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
    public ServiceCategory() {}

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
    public static final String CATEGORY_GROOMING = "grooming";
    public static final String CATEGORY_VETERINARY = "veterinary";
    public static final String CATEGORY_VACCINATION = "vaccination";
    public static final String CATEGORY_SPA = "spa";
    public static final String CATEGORY_BOARDING = "boarding";
    public static final String CATEGORY_TRAINING = "training";
    public static final String CATEGORY_OTHER = "other";

    // Helper methods
    public String getDisplayName() {
        if (name == null) {
            return "";
        }
        switch (name.toLowerCase()) {
            case CATEGORY_GROOMING:
                return "Grooming";
            case CATEGORY_VETERINARY:
                return "Khám bệnh";
            case CATEGORY_VACCINATION:
                return "Tiêm phòng";
            case CATEGORY_SPA:
                return "Spa";
            case CATEGORY_BOARDING:
                return "Lưu trú";
            case CATEGORY_TRAINING:
                return "Huấn luyện";
            default:
                return name;
        }
    }

    public int getIconResource() {
        if (name == null) {
            return 0;
        }
        switch (name.toLowerCase()) {
            case CATEGORY_GROOMING:
                return 0; // R.drawable.ic_grooming
            case CATEGORY_VETERINARY:
                return 0; // R.drawable.ic_veterinary
            case CATEGORY_VACCINATION:
                return 0; // R.drawable.ic_vaccination
            case CATEGORY_SPA:
                return 0; // R.drawable.ic_spa
            case CATEGORY_BOARDING:
                return 0; // R.drawable.ic_boarding
            case CATEGORY_TRAINING:
                return 0; // R.drawable.ic_training
            default:
                return 0; // R.drawable.ic_service
        }
    }
}
