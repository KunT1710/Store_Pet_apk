package com.example.android.data.model.order;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Order model - represents customer orders
 */
public class Order {

    @SerializedName("_id")
    private String id;

    @SerializedName("customer_id")
    private String customerId;

    @SerializedName("pet_id")
    private String petId;

    @SerializedName("appointment_id")
    private String appointmentId;

    @SerializedName("promotion_id")
    private String promotionId;

    @SerializedName("staff_id")
    private String staffId;

    @SerializedName("order_type")
    private String orderType;

    @SerializedName("subtotal")
    private double subtotal;

    @SerializedName("discount_amount")
    private double discountAmount;

    @SerializedName("total_amount")
    private double totalAmount;

    @SerializedName("status")
    private String status;

    @SerializedName("payment_status")
    private String paymentStatus;

    @SerializedName("notes")
    private String notes;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // Virtual fields
    private com.example.android.data.model.user.Customer customer;
    private com.example.android.data.model.pet.Pet pet;
    private com.example.android.data.model.user.Staff staff;
    private com.example.android.data.model.promotion.Promotion promotion;
    private List<OrderItem> items;

    // Constructor
    public Order() {}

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

    public String getPetId() {
        return petId;
    }

    public void setPetId(String petId) {
        this.petId = petId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(String appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getPromotionId() {
        return promotionId;
    }

    public void setPromotionId(String promotionId) {
        this.promotionId = promotionId;
    }

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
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

    public com.example.android.data.model.user.Customer getCustomer() {
        return customer;
    }

    public void setCustomer(com.example.android.data.model.user.Customer customer) {
        this.customer = customer;
    }

    public com.example.android.data.model.pet.Pet getPet() {
        return pet;
    }

    public void setPet(com.example.android.data.model.pet.Pet pet) {
        this.pet = pet;
    }

    public com.example.android.data.model.user.Staff getStaff() {
        return staff;
    }

    public void setStaff(com.example.android.data.model.user.Staff staff) {
        this.staff = staff;
    }

    public com.example.android.data.model.promotion.Promotion getPromotion() {
        return promotion;
    }

    public void setPromotion(com.example.android.data.model.promotion.Promotion promotion) {
        this.promotion = promotion;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    // Order type constants
    public static final String TYPE_SERVICE = "service";
    public static final String TYPE_PRODUCT = "product";
    public static final String TYPE_MIXED = "mixed";

    // Status constants
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_CONFIRMED = "confirmed";
    public static final String STATUS_PROCESSING = "processing";
    public static final String STATUS_COMPLETED = "completed";
    public static final String STATUS_CANCELLED = "cancelled";

    // Payment status constants
    public static final String PAYMENT_UNPAID = "unpaid";
    public static final String PAYMENT_PARTIAL = "partial";
    public static final String PAYMENT_PAID = "paid";
    public static final String PAYMENT_REFUNDED = "refunded";

    // Helper methods
    public String getOrderTypeDisplayName() {
        if (orderType == null) return "";
        switch (orderType) {
            case TYPE_SERVICE:
                return "Dịch vụ";
            case TYPE_PRODUCT:
                return "Sản phẩm";
            case TYPE_MIXED:
                return "Kết hợp";
            default:
                return orderType;
        }
    }

    public String getStatusDisplayName() {
        if (status == null) return "";
        switch (status) {
            case STATUS_PENDING:
                return "Chờ xác nhận";
            case STATUS_CONFIRMED:
                return "Đã xác nhận";
            case STATUS_PROCESSING:
                return "Đang xử lý";
            case STATUS_COMPLETED:
                return "Hoàn thành";
            case STATUS_CANCELLED:
                return "Đã hủy";
            default:
                return status;
        }
    }

    public String getPaymentStatusDisplayName() {
        if (paymentStatus == null) return "";
        switch (paymentStatus) {
            case PAYMENT_UNPAID:
                return "Chưa thanh toán";
            case PAYMENT_PARTIAL:
                return "Thanh toán một phần";
            case PAYMENT_PAID:
                return "Đã thanh toán";
            case PAYMENT_REFUNDED:
                return "Đã hoàn tiền";
            default:
                return paymentStatus;
        }
    }

    public String getFormattedTotal() {
        return com.example.android.core.utils.CurrencyFormatter.format(totalAmount);
    }

    public boolean hasPromotion() {
        return promotionId != null && !promotionId.isEmpty();
    }

    public boolean hasPet() {
        return petId != null && !petId.isEmpty();
    }

    public boolean isPaid() {
        return PAYMENT_PAID.equals(paymentStatus);
    }

    public boolean isCancelled() {
        return STATUS_CANCELLED.equals(status);
    }

    public boolean isCompleted() {
        return STATUS_COMPLETED.equals(status);
    }

    public int getStatusColor() {
        if (status == null) return 0xFF757575;
        switch (status) {
            case STATUS_PENDING:
                return 0xFFFF9800; // Orange
            case STATUS_CONFIRMED:
                return 0xFF2196F3; // Blue
            case STATUS_PROCESSING:
                return 0xFF9C27B0; // Purple
            case STATUS_COMPLETED:
                return 0xFF4CAF50; // Green
            case STATUS_CANCELLED:
                return 0xFFF44336; // Red
            default:
                return 0xFF757575;
        }
    }
}
