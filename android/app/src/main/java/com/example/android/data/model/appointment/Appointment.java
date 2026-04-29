package com.example.android.data.model.appointment;

import com.google.gson.annotations.SerializedName;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Appointment model - customer appointments for services
 */
public class Appointment {

    @SerializedName("_id")
    private String id;

    @SerializedName("customer_id")
    private String customerId;

    @SerializedName("pet_id")
    private String petId;

    @SerializedName("staff_id")
    private String staffId;

    @SerializedName("appointment_date")
    private String appointmentDate;

    @SerializedName("appointment_time")
    private String appointmentTime;

    @SerializedName("status")
    private String status;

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
    private List<AppointmentServiceItem> services;

    // Constructor
    public Appointment() {}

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

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }

    public String getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(String appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public String getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(String appointmentTime) {
        this.appointmentTime = appointmentTime;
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

    public List<AppointmentServiceItem> getServices() {
        return services;
    }

    public void setServices(List<AppointmentServiceItem> services) {
        this.services = services;
    }

    // Status constants
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_CONFIRMED = "confirmed";
    public static final String STATUS_IN_PROGRESS = "in_progress";
    public static final String STATUS_COMPLETED = "completed";
    public static final String STATUS_CANCELLED = "cancelled";

    // Helper methods
    public String getStatusDisplayName() {
        if (status == null) return "";
        switch (status) {
            case STATUS_PENDING:
                return "Chờ xác nhận";
            case STATUS_CONFIRMED:
                return "Đã xác nhận";
            case STATUS_IN_PROGRESS:
                return "Đang thực hiện";
            case STATUS_COMPLETED:
                return "Hoàn thành";
            case STATUS_CANCELLED:
                return "Đã hủy";
            default:
                return status;
        }
    }

    public String getDateTimeDisplay() {
        String date = appointmentDate != null ? appointmentDate : "";
        String time = appointmentTime != null ? appointmentTime : "";
        return date + " lúc " + time;
    }

    public String getCustomerName() {
        return customer != null ? customer.getDisplayName() : "";
    }

    public String getPetName() {
        return pet != null ? pet.getDisplayName() : "";
    }

    public String getStaffName() {
        return staff != null ? staff.getDisplayName() : "Chưa phân công";
    }

    public boolean hasStaff() {
        return staffId != null && !staffId.isEmpty();
    }

    public boolean isPending() {
        return STATUS_PENDING.equals(status);
    }

    public boolean isConfirmed() {
        return STATUS_CONFIRMED.equals(status);
    }

    public boolean isCompleted() {
        return STATUS_COMPLETED.equals(status);
    }

    public boolean isCancelled() {
        return STATUS_CANCELLED.equals(status);
    }

    public boolean isPast() {
        if (appointmentDate == null) return false;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date appointment = sdf.parse(appointmentDate);
            return appointment != null && appointment.before(new Date());
        } catch (ParseException e) {
            return false;
        }
    }

    public int getStatusColor() {
        if (status == null) return 0xFF757575;
        switch (status) {
            case STATUS_PENDING:
                return 0xFFFF9800; // Orange
            case STATUS_CONFIRMED:
                return 0xFF2196F3; // Blue
            case STATUS_IN_PROGRESS:
                return 0xFF9C27B0; // Purple
            case STATUS_COMPLETED:
                return 0xFF4CAF50; // Green
            case STATUS_CANCELLED:
                return 0xFFF44336; // Red
            default:
                return 0xFF757575;
        }
    }

    public int getServiceCount() {
        return services != null ? services.size() : 0;
    }

    public double getTotalPrice() {
        if (services == null) return 0;
        double total = 0;
        for (AppointmentServiceItem service : services) {
            total += service.getPrice();
        }
        return total;
    }
}
