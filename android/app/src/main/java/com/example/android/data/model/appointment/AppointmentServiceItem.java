package com.example.android.data.model.appointment;

import com.google.gson.annotations.SerializedName;

/**
 * AppointmentServiceItem model - services included in an appointment.
 * Renamed from AppointmentService to avoid naming collision with the
 * Retrofit interface in AppointmentRemoteDataSource.
 */
public class AppointmentServiceItem {

    @SerializedName("_id")
    private String id;

    @SerializedName("appointment_id")
    private String appointmentId;

    @SerializedName("service_id")
    private String serviceId;

    @SerializedName("price")
    private double price;

    @SerializedName("notes")
    private String notes;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // Virtual fields
    private com.example.android.data.model.service.Service service;

    // Constructor
    public AppointmentServiceItem() {}

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(String appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getServiceId() {
        return serviceId;
    }

    public void setServiceId(String serviceId) {
        this.serviceId = serviceId;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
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

    public com.example.android.data.model.service.Service getService() {
        return service;
    }

    public void setService(com.example.android.data.model.service.Service service) {
        this.service = service;
    }

    // Helper methods
    public String getServiceName() {
        return service != null ? service.getName() : "";
    }

    public String getFormattedPrice() {
        return com.example.android.core.utils.CurrencyFormatter.format(price);
    }

    public boolean hasNotes() {
        return notes != null && !notes.isEmpty();
    }
}
