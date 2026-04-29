package com.example.android.data.model.order;

import com.google.gson.annotations.SerializedName;

/**
 * Payment model - payment records for orders
 */
public class Payment {

    @SerializedName("_id")
    private String id;

    @SerializedName("order_id")
    private String orderId;

    @SerializedName("payment_method")
    private String paymentMethod;

    @SerializedName("amount")
    private double amount;

    @SerializedName("transaction_code")
    private String transactionCode;

    @SerializedName("payment_date")
    private String paymentDate;

    @SerializedName("status")
    private String status;

    @SerializedName("notes")
    private String notes;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // Virtual field
    private Order order;

    // Constructor
    public Payment() {}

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

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getTransactionCode() {
        return transactionCode;
    }

    public void setTransactionCode(String transactionCode) {
        this.transactionCode = transactionCode;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(String paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    // Payment method constants
    public static final String METHOD_CASH = "cash";
    public static final String METHOD_BANK_TRANSFER = "bank_transfer";
    public static final String METHOD_CREDIT_CARD = "credit_card";
    public static final String METHOD_E_WALLET = "e_wallet";
    public static final String METHOD_OTHER = "other";

    // Status constants
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_COMPLETED = "completed";
    public static final String STATUS_FAILED = "failed";
    public static final String STATUS_REFUNDED = "refunded";

    // Helper methods
    public String getPaymentMethodDisplayName() {
        if (paymentMethod == null) return "";
        switch (paymentMethod) {
            case METHOD_CASH:
                return "Tiền mặt";
            case METHOD_BANK_TRANSFER:
                return "Chuyển khoản";
            case METHOD_CREDIT_CARD:
                return "Thẻ tín dụng";
            case METHOD_E_WALLET:
                return "Ví điện tử";
            case METHOD_OTHER:
                return "Khác";
            default:
                return paymentMethod;
        }
    }

    public String getStatusDisplayName() {
        if (status == null) return "";
        switch (status) {
            case STATUS_PENDING:
                return "Đang chờ";
            case STATUS_COMPLETED:
                return "Hoàn thành";
            case STATUS_FAILED:
                return "Thất bại";
            case STATUS_REFUNDED:
                return "Đã hoàn tiền";
            default:
                return status;
        }
    }

    public String getFormattedAmount() {
        return com.example.android.core.utils.CurrencyFormatter.format(amount);
    }

    public boolean isCompleted() {
        return STATUS_COMPLETED.equals(status);
    }

    public boolean isPending() {
        return STATUS_PENDING.equals(status);
    }

    public boolean hasTransactionCode() {
        return transactionCode != null && !transactionCode.isEmpty();
    }

    public int getStatusColor() {
        if (status == null) return 0xFF757575;
        switch (status) {
            case STATUS_PENDING:
                return 0xFFFF9800; // Orange
            case STATUS_COMPLETED:
                return 0xFF4CAF50; // Green
            case STATUS_FAILED:
                return 0xFFF44336; // Red
            case STATUS_REFUNDED:
                return 0xFF9C27B0; // Purple
            default:
                return 0xFF757575;
        }
    }
}
