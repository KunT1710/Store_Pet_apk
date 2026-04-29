package com.example.android.data.model.user;

import com.google.gson.annotations.SerializedName;

/**
 * Role model - represents user roles in the system
 */
public class Role {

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
    public Role() {}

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

    // Role type constants
    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_STAFF = "staff";
    public static final String ROLE_CUSTOMER = "customer";

    // Helper methods
    public boolean isAdmin() {
        return ROLE_ADMIN.equals(name);
    }

    public boolean isStaff() {
        return ROLE_STAFF.equals(name);
    }

    public boolean isCustomer() {
        return ROLE_CUSTOMER.equals(name);
    }

    public String getDisplayName() {
        if (description != null && !description.isEmpty()) {
            return description;
        }
        switch (name) {
            case ROLE_ADMIN:
                return "Quản trị viên";
            case ROLE_STAFF:
                return "Nhân viên";
            case ROLE_CUSTOMER:
                return "Khách hàng";
            default:
                return name;
        }
    }
}
