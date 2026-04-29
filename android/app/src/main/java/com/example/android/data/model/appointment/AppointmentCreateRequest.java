package com.example.android.data.model.appointment;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * AppointmentCreateRequest model - request body for creating appointments
 */
public class AppointmentCreateRequest {

    @SerializedName("pet_id")
    private String petId;

    @SerializedName("appointment_date")
    private String appointmentDate;

    @SerializedName("appointment_time")
    private String appointmentTime;

    @SerializedName("notes")
    private String notes;

    @SerializedName("services")
    private List<ServiceItem> services;

    // Constructor
    public AppointmentCreateRequest() {}

    // Getters and Setters
    public String getPetId() {
        return petId;
    }

    public void setPetId(String petId) {
        this.petId = petId;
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

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public List<ServiceItem> getServices() {
        return services;
    }

    public void setServices(List<ServiceItem> services) {
        this.services = services;
    }

    /**
     * Service item nested class
     */
    public static class ServiceItem {

        @SerializedName("service_id")
        private String serviceId;

        @SerializedName("notes")
        private String notes;

        // Constructor
        public ServiceItem() {}

        public ServiceItem(String serviceId) {
            this.serviceId = serviceId;
        }

        public ServiceItem(String serviceId, String notes) {
            this.serviceId = serviceId;
            this.notes = notes;
        }

        // Getters and Setters
        public String getServiceId() {
            return serviceId;
        }

        public void setServiceId(String serviceId) {
            this.serviceId = serviceId;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }
    }
}
