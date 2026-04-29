package com.example.android.data.model.promotion;

import com.google.gson.annotations.SerializedName;

/**
 * PromotionTarget model - targets for promotions (customer, pet_type, service, etc.)
 */
public class PromotionTarget {

    @SerializedName("_id")
    private String id;

    @SerializedName("promotion_id")
    private String promotionId;

    @SerializedName("target_type")
    private String targetType;

    @SerializedName("target_id")
    private String targetId;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // Virtual field
    private Promotion promotion;

    // Constructor
    public PromotionTarget() {}

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPromotionId() {
        return promotionId;
    }

    public void setPromotionId(String promotionId) {
        this.promotionId = promotionId;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public String getTargetId() {
        return targetId;
    }

    public void setTargetId(String targetId) {
        this.targetId = targetId;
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

    public Promotion getPromotion() {
        return promotion;
    }

    public void setPromotion(Promotion promotion) {
        this.promotion = promotion;
    }

    // Target type constants
    public static final String TARGET_CUSTOMER = "customer";
    public static final String TARGET_PET = "pet";
    public static final String TARGET_PET_TYPE = "pet_type";
    public static final String TARGET_SERVICE = "service";
    public static final String TARGET_ORDER = "order";

    // Helper methods
    public boolean isCustomerTarget() {
        return TARGET_CUSTOMER.equals(targetType);
    }

    public boolean isPetTarget() {
        return TARGET_PET.equals(targetType);
    }

    public boolean isPetTypeTarget() {
        return TARGET_PET_TYPE.equals(targetType);
    }

    public boolean isServiceTarget() {
        return TARGET_SERVICE.equals(targetType);
    }

    public boolean isOrderTarget() {
        return TARGET_ORDER.equals(targetType);
    }

    public String getTargetTypeDisplayName() {
        if (targetType == null) return "";
        switch (targetType) {
            case TARGET_CUSTOMER:
                return "Khách hàng";
            case TARGET_PET:
                return "Thú cưng";
            case TARGET_PET_TYPE:
                return "Loại thú cưng";
            case TARGET_SERVICE:
                return "Dịch vụ";
            case TARGET_ORDER:
                return "Đơn hàng";
            default:
                return targetType;
        }
    }
}
