package com.example.android.data.model.user;

import com.google.gson.annotations.SerializedName;

/**
 * Customer model - extended user information for customers
 */
public class Customer {

    @SerializedName("_id")
    private String id;

    @SerializedName("user_id")
    private String userId;

    @SerializedName("address")
    private String address;

    @SerializedName("date_of_birth")
    private String dateOfBirth;

    @SerializedName("membership_level")
    private String membershipLevel;

    @SerializedName("loyalty_points")
    private int loyaltyPoints;

    @SerializedName("total_spent")
    private double totalSpent;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // Virtual fields (populated from User)
    private User user;

    // Constructor
    public Customer() {}

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getMembershipLevel() {
        return membershipLevel;
    }

    public void setMembershipLevel(String membershipLevel) {
        this.membershipLevel = membershipLevel;
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public void setLoyaltyPoints(int loyaltyPoints) {
        this.loyaltyPoints = loyaltyPoints;
    }

    public double getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(double totalSpent) {
        this.totalSpent = totalSpent;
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    // Membership level constants
    public static final String LEVEL_BRONZE = "bronze";
    public static final String LEVEL_SILVER = "silver";
    public static final String LEVEL_GOLD = "gold";
    public static final String LEVEL_PLATINUM = "platinum";

    // Helper methods
    public String getDisplayName() {
        if (user != null) {
            return user.getDisplayName();
        }
        return "";
    }

    public String getEmail() {
        return user != null ? user.getEmail() : "";
    }

    public String getPhone() {
        return user != null ? user.getPhone() : "";
    }

    public String getAvatar() {
        return user != null ? user.getAvatar() : "";
    }

    public String getInitials() {
        if (user != null) {
            return user.getInitials();
        }
        return "?";
    }

    public boolean hasAddress() {
        return address != null && !address.isEmpty();
    }

    public boolean hasDateOfBirth() {
        return dateOfBirth != null && !dateOfBirth.isEmpty();
    }

    public String getMembershipDisplayName() {
        if (membershipLevel == null) {
            return "Bronze";
        }
        switch (membershipLevel) {
            case LEVEL_SILVER:
                return "Bạc";
            case LEVEL_GOLD:
                return "Vàng";
            case LEVEL_PLATINUM:
                return "Bạch Kim";
            default:
                return "Đồng";
        }
    }

    public int getMembershipColor() {
        if (membershipLevel == null) {
            return 0xFFCD7F32; // Bronze
        }
        switch (membershipLevel) {
            case LEVEL_SILVER:
                return 0xFFC0C0C0; // Silver
            case LEVEL_GOLD:
                return 0xFFFFD700; // Gold
            case LEVEL_PLATINUM:
                return 0xFFE5E4E2; // Platinum
            default:
                return 0xFFCD7F32; // Bronze
        }
    }
}
