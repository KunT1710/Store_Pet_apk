package com.example.android.data.model.review;

import com.google.gson.annotations.SerializedName;

/**
 * Review model - customer reviews for services
 */
public class Review {

    @SerializedName("_id")
    private String id;

    @SerializedName("customer_id")
    private String customerId;

    @SerializedName("service_id")
    private String serviceId;

    @SerializedName("pet_id")
    private String petId;

    @SerializedName("rating")
    private int rating;

    @SerializedName("comment")
    private String comment;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // Virtual fields
    private com.example.android.data.model.user.Customer customer;
    private com.example.android.data.model.service.Service service;
    private com.example.android.data.model.pet.Pet pet;

    // Constructor
    public Review() {}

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

    public String getServiceId() {
        return serviceId;
    }

    public void setServiceId(String serviceId) {
        this.serviceId = serviceId;
    }

    public String getPetId() {
        return petId;
    }

    public void setPetId(String petId) {
        this.petId = petId;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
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

    public com.example.android.data.model.service.Service getService() {
        return service;
    }

    public void setService(com.example.android.data.model.service.Service service) {
        this.service = service;
    }

    public com.example.android.data.model.pet.Pet getPet() {
        return pet;
    }

    public void setPet(com.example.android.data.model.pet.Pet pet) {
        this.pet = pet;
    }

    // Helper methods
    public String getCustomerName() {
        return customer != null ? customer.getDisplayName() : "";
    }

    public String getCustomerAvatar() {
        return customer != null ? customer.getAvatar() : "";
    }

    public String getServiceName() {
        return service != null ? service.getName() : "";
    }

    public boolean hasComment() {
        return comment != null && !comment.isEmpty();
    }

    public boolean hasPet() {
        return petId != null && !petId.isEmpty();
    }

    public boolean isFiveStar() {
        return rating == 5;
    }

    public boolean isOneStar() {
        return rating == 1;
    }

    public String getRatingDisplay() {
        return rating + "/5";
    }

    public float getRatingFloat() {
        return (float) rating;
    }
}
