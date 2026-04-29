package com.example.android.data.model.promotion;

import com.google.gson.annotations.SerializedName;

/**
 * CustomerPromotion model - tracks which promotions a customer has used
 */
public class CustomerPromotion {

    @SerializedName("_id")
    private String id;

    @SerializedName("customer_id")
    private String customerId;

    @SerializedName("promotion_id")
    private String promotionId;

    @SerializedName("is_used")
    private boolean isUsed;

    @SerializedName("used_at")
    private String usedAt;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // Virtual fields
    private com.example.android.data.model.user.Customer customer;
    private Promotion promotion;

    // Constructor
    public CustomerPromotion() {}

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getPromotionId() {
        return promotionId;
    }

    public void setPromotionId(String promotionId) {
        this.promotionId = promotionId;
    }

    public boolean isUsed() {
        return isUsed;
    }

    public void setUsed(boolean used) {
        isUsed = used;
    }

    public String getUsedAt() {
        return usedAt;
    }

    public void setUsedAt(String usedAt) {
        this.usedAt = usedAt;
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

    public com.example.android.data.model.user.Customer getCustomer() {
        return customer;
    }

    public void setCustomer(com.example.android.data.model.user.Customer customer) {
        this.customer = customer;
    }

    public Promotion getPromotion() {
        return promotion;
    }

    public void setPromotion(Promotion promotion) {
        this.promotion = promotion;
    }

    // Helper methods
    public boolean hasBeenUsed() {
        return isUsed;
    }

    public boolean canBeUsed() {
        return !isUsed && promotion != null && promotion.isValid();
    }

    public String getPromotionCode() {
        return promotion != null ? promotion.getCode() : "";
    }

    public String getPromotionName() {
        return promotion != null ? promotion.getName() : "";
    }
}
