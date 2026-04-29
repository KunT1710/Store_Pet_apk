package com.example.android.data.model.product;

import com.google.gson.annotations.SerializedName;

/**
 * InventoryLog model - tracks inventory changes
 */
public class InventoryLog {

    @SerializedName("_id")
    private String id;

    @SerializedName("product_id")
    private String productId;

    @SerializedName("staff_id")
    private String staffId;

    @SerializedName("type")
    private String type;

    @SerializedName("quantity")
    private int quantity;

    @SerializedName("stock_before")
    private int stockBefore;

    @SerializedName("stock_after")
    private int stockAfter;

    @SerializedName("reason")
    private String reason;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // Virtual fields
    private Product product;
    private com.example.android.data.model.user.Staff staff;

    // Constructor
    public InventoryLog() {}

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getStockBefore() {
        return stockBefore;
    }

    public void setStockBefore(int stockBefore) {
        this.stockBefore = stockBefore;
    }

    public int getStockAfter() {
        return stockAfter;
    }

    public void setStockAfter(int stockAfter) {
        this.stockAfter = stockAfter;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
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

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public com.example.android.data.model.user.Staff getStaff() {
        return staff;
    }

    public void setStaff(com.example.android.data.model.user.Staff staff) {
        this.staff = staff;
    }

    // Type constants
    public static final String TYPE_IMPORT = "import";
    public static final String TYPE_EXPORT = "export";
    public static final String TYPE_ADJUSTMENT = "adjustment";

    // Helper methods
    public boolean isImport() {
        return TYPE_IMPORT.equals(type);
    }

    public boolean isExport() {
        return TYPE_EXPORT.equals(type);
    }

    public boolean isAdjustment() {
        return TYPE_ADJUSTMENT.equals(type);
    }

    public String getTypeDisplayName() {
        if (type == null) {
            return "";
        }
        switch (type) {
            case TYPE_IMPORT:
                return "Nhập kho";
            case TYPE_EXPORT:
                return "Xuất kho";
            case TYPE_ADJUSTMENT:
                return "Điều chỉnh";
            default:
                return type;
        }
    }

    public int getTypeIcon() {
        if (type == null) {
            return 0;
        }
        switch (type) {
            case TYPE_IMPORT:
                return 0; // R.drawable.ic_import
            case TYPE_EXPORT:
                return 0; // R.drawable.ic_export
            case TYPE_ADJUSTMENT:
                return 0; // R.drawable.ic_adjustment
            default:
                return 0;
        }
    }

    public String getProductName() {
        return product != null ? product.getName() : "";
    }

    public String getStaffName() {
        return staff != null ? staff.getDisplayName() : "";
    }

    public int getChangeAmount() {
        return stockAfter - stockBefore;
    }

    public boolean isPositiveChange() {
        return getChangeAmount() > 0;
    }
}
