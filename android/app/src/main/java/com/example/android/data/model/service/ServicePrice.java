package com.example.android.data.model.service;

import com.example.android.data.model.pet.PetType;
import com.google.gson.annotations.SerializedName;

/**
 * ServicePrice model - price variations based on pet type and weight
 */
public class ServicePrice {

    @SerializedName("_id")
    private String id;

    @SerializedName("service_id")
    private String serviceId;

    @SerializedName("pet_type_id")
    private String petTypeId;

    @SerializedName("min_weight")
    private Double minWeight;

    @SerializedName("max_weight")
    private Double maxWeight;

    @SerializedName("price")
    private double price;

    @SerializedName("description")
    private String description;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // Virtual fields
    private Service service;
    private PetType petType;

    // Constructor
    public ServicePrice() {}

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getServiceId() {
        return serviceId;
    }

    public void setServiceId(String serviceId) {
        this.serviceId = serviceId;
    }

    public String getPetTypeId() {
        return petTypeId;
    }

    public void setPetTypeId(String petTypeId) {
        this.petTypeId = petTypeId;
    }

    public Double getMinWeight() {
        return minWeight;
    }

    public void setMinWeight(Double minWeight) {
        this.minWeight = minWeight;
    }

    public Double getMaxWeight() {
        return maxWeight;
    }

    public void setMaxWeight(Double maxWeight) {
        this.maxWeight = maxWeight;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public Service getService() {
        return service;
    }

    public void setService(Service service) {
        this.service = service;
    }

    public PetType getPetType() {
        return petType;
    }

    public void setPetType(PetType petType) {
        this.petType = petType;
    }

    // Helper methods
    public boolean hasWeightRange() {
        return (minWeight != null && minWeight > 0) || (maxWeight != null && maxWeight > 0);
    }

    public String getWeightRangeDisplay() {
        if (!hasWeightRange()) {
            return "Mọi cân nặng";
        }
        String min = minWeight != null ? minWeight + "kg" : "0kg";
        String max = maxWeight != null ? maxWeight + "kg" : "+";
        return min + " - " + max;
    }

    public String getPetTypeName() {
        return petType != null ? petType.getDisplayName() : "";
    }

    public String getServiceName() {
        return service != null ? service.getName() : "";
    }

    public String getFormattedPrice() {
        return com.example.android.core.utils.CurrencyFormatter.format(price);
    }

    public boolean appliesToWeight(double weight) {
        if (!hasWeightRange()) {
            return true;
        }
        boolean aboveMin = minWeight == null || weight >= minWeight;
        boolean belowMax = maxWeight == null || weight <= maxWeight;
        return aboveMin && belowMax;
    }
}
