package com.example.android.data.model.user;

import com.google.gson.annotations.SerializedName;

/**
 * User model - base user information
 */
public class User {

    @SerializedName("_id")
    private String id;

    @SerializedName("role_id")
    private String roleId;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("email")
    private String email;

    @SerializedName("phone")
    private String phone;

    // NOTE: Password field intentionally removed for security reasons.
    // Password should never be serialized/deserialized on the client side.

    @SerializedName("avatar")
    private String avatar;

    @SerializedName("is_active")
    private boolean isActive;

    @SerializedName("last_login")
    private String lastLogin;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    @SerializedName("address")
    private String address;

    // Constructor
    public User() {}

    // Copy constructor
    public User(User user) {
        this.id = user.id;
        this.roleId = user.roleId;
        this.fullName = user.fullName;
        this.email = user.email;
        this.phone = user.phone;
        this.avatar = user.avatar;
        this.isActive = user.isActive;
        this.lastLogin = user.lastLogin;
        this.createdAt = user.createdAt;
        this.updatedAt = user.updatedAt;
        this.address = user.address;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRoleId() {
        return roleId;
    }

    public void setRoleId(String roleId) {
        this.roleId = roleId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(String lastLogin) {
        this.lastLogin = lastLogin;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    // Helper methods
    public String getName() {
        return fullName;
    }

    public void setName(String name) {
        this.fullName = name;
    }

    public String getDisplayName() {
        if (fullName != null && !fullName.isEmpty()) {
            return fullName;
        }
        if (email != null && !email.isEmpty()) {
            return email;
        }
        return "?";
    }

    public String getInitials() {
        if (fullName == null || fullName.isEmpty()) {
            return "?";
        }
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length >= 2) {
            return (parts[0].charAt(0) + "" + parts[parts.length - 1].charAt(0)).toUpperCase();
        }
        return String.valueOf(fullName.charAt(0)).toUpperCase();
    }

    public boolean hasPhone() {
        return phone != null && !phone.isEmpty();
    }

    public boolean hasAvatar() {
        return avatar != null && !avatar.isEmpty();
    }
}
