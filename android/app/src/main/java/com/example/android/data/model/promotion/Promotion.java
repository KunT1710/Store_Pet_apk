package com.example.android.data.model.promotion;

import com.example.android.core.utils.CurrencyFormatter;
import com.google.gson.annotations.SerializedName;

/**
 * Promotion model - promotional campaigns and discounts
 */
public class Promotion {

    @SerializedName("_id")
    private String id;

    @SerializedName("code")
    private String code;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("discount_type")
    private String discountType;

    @SerializedName("discount_value")
    private double discountValue;

    @SerializedName("min_order_value")
    private Double minOrderValue;

    @SerializedName("max_discount_amount")
    private Double maxDiscountAmount;

    @SerializedName("start_date")
    private String startDate;

    @SerializedName("end_date")
    private String endDate;

    @SerializedName("usage_limit")
    private Integer usageLimit;

    @SerializedName("used_count")
    private int usedCount;

    @SerializedName("is_active")
    private boolean isActive;

    @SerializedName("image")
    private String image;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // Constructor
    public Promotion() {}

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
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

    public String getDiscountType() {
        return discountType;
    }

    public void setDiscountType(String discountType) {
        this.discountType = discountType;
    }

    public double getDiscountValue() {
        return discountValue;
    }

    public void setDiscountValue(double discountValue) {
        this.discountValue = discountValue;
    }

    public Double getMinOrderValue() {
        return minOrderValue;
    }

    public void setMinOrderValue(Double minOrderValue) {
        this.minOrderValue = minOrderValue;
    }

    public Double getMaxDiscountAmount() {
        return maxDiscountAmount;
    }

    public void setMaxDiscountAmount(Double maxDiscountAmount) {
        this.maxDiscountAmount = maxDiscountAmount;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public Integer getUsageLimit() {
        return usageLimit;
    }

    public void setUsageLimit(Integer usageLimit) {
        this.usageLimit = usageLimit;
    }

    public int getUsedCount() {
        return usedCount;
    }

    public void setUsedCount(int usedCount) {
        this.usedCount = usedCount;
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

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public boolean isPercentage() {
        return isPercentageDiscount();
    }

    public String getDiscountDisplay() {
        if (isPercentageDiscount()) {
            return (int) discountValue + "%";
        }
        return CurrencyFormatter.format(discountValue);
    }

    public String getDateRangeDisplay() {
        if (startDate == null && endDate == null) {
            return "Không giới hạn";
        }
        StringBuilder sb = new StringBuilder();
        if (startDate != null) {
            sb.append(startDate);
        }
        sb.append(" - ");
        if (endDate != null) {
            sb.append(endDate);
        }
        return sb.toString();
    }

    public String getUsageDisplay() {
        if (usageLimit == null || usageLimit <= 0) {
            return usedCount + " lượt sử dụng";
        }
        return usedCount + "/" + usageLimit + " lượt sử dụng";
    }

    public int getUsagePercent() {
        if (usageLimit == null || usageLimit <= 0) {
            return 0;
        }
        return (int) ((usedCount * 100.0) / usageLimit);
    }

    // Discount type constants
    public static final String TYPE_PERCENTAGE = "percentage";
    public static final String TYPE_FIXED = "fixed";

    // Helper methods
    public boolean isPercentageDiscount() {
        return TYPE_PERCENTAGE.equals(discountType);
    }

    public boolean isFixedDiscount() {
        return TYPE_FIXED.equals(discountType);
    }

    public String getDiscountDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append("Giảm ");
        if (isPercentageDiscount()) {
            sb.append((int) discountValue).append("%");
            if (maxDiscountAmount != null && maxDiscountAmount > 0) {
                sb.append(" (tối đa ").append(CurrencyFormatter.format(maxDiscountAmount)).append(")");
            }
        } else {
            sb.append(CurrencyFormatter.format(discountValue));
        }
        if (minOrderValue != null && minOrderValue > 0) {
            sb.append(" cho đơn từ ").append(CurrencyFormatter.format(minOrderValue));
        }
        return sb.toString();
    }

    public boolean isValid(java.util.Date now) {
        if (!isActive) return false;
        
        // Simple string comparison for dates in format "YYYY-MM-DD" works for ISO format
        // For more complex cases, parsing to Date object is better
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
            if (startDate != null && !startDate.isEmpty()) {
                java.util.Date start = sdf.parse(startDate);
                if (now.before(start)) return false;
            }
            if (endDate != null && !endDate.isEmpty()) {
                java.util.Date end = sdf.parse(endDate);
                if (now.after(end)) return false;
            }
        } catch (Exception e) {
            // If date parsing fails, fall back to isActive
        }
        
        return true;
    }

    public boolean isValid() {
        return isValid(new java.util.Date());
    }

    public boolean isExpired() {
        return false;
    }

    public boolean hasUsageLimit() {
        return usageLimit != null && usageLimit > 0;
    }

    public boolean isUsageLimitReached() {
        if (!hasUsageLimit()) return false;
        return usedCount >= usageLimit;
    }

    public int getRemainingUsage() {
        if (!hasUsageLimit()) return -1;
        return Math.max(0, usageLimit - usedCount);
    }

    private static String CurrencyFormatter(double amount) {
        return com.example.android.core.utils.CurrencyFormatter.format(amount);
    }
}
