package com.example.android.data.model.order;

import com.google.gson.annotations.SerializedName;

/**
 * OrderItem model - items within an order
 */
public class OrderItem {

    @SerializedName("_id")
    private String id;

    @SerializedName("order_id")
    private String orderId;

    @SerializedName("item_type")
    private String itemType;

    @SerializedName("item_id")
    private String itemId;

    @SerializedName("item_name")
    private String itemName;

    @SerializedName("quantity")
    private int quantity;

    @SerializedName("unit_price")
    private double unitPrice;

    @SerializedName("total_price")
    private double totalPrice;

    @SerializedName("notes")
    private String notes;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // Constructor
    public OrderItem() {}

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getItemType() {
        return itemType;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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

    // Item type constants
    public static final String TYPE_SERVICE = "service";
    public static final String TYPE_PRODUCT = "product";

    // Helper methods
    public boolean isService() {
        return TYPE_SERVICE.equals(itemType);
    }

    public boolean isProduct() {
        return TYPE_PRODUCT.equals(itemType);
    }

    public String getItemTypeDisplayName() {
        if (itemType == null) return "";
        switch (itemType) {
            case TYPE_SERVICE:
                return "Dịch vụ";
            case TYPE_PRODUCT:
                return "Sản phẩm";
            default:
                return itemType;
        }
    }

    public String getFormattedUnitPrice() {
        return com.example.android.core.utils.CurrencyFormatter.format(unitPrice);
    }

    public String getFormattedTotalPrice() {
        return com.example.android.core.utils.CurrencyFormatter.format(totalPrice);
    }

    public String getQuantityDisplay() {
        if (isService()) {
            return quantity > 1 ? "x" + quantity : "";
        }
        return "x" + quantity;
    }
}
