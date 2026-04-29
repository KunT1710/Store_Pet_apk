package com.example.android.data.model.pet;

import com.google.gson.annotations.SerializedName;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Pet model - represents a pet owned by a customer
 */
public class Pet {

    @SerializedName("_id")
    private String id;

    @SerializedName("customer_id")
    private String customerId;

    @SerializedName("pet_type_id")
    private String petTypeId;

    @SerializedName("pet_breed_id")
    private String petBreedId;

    @SerializedName("name")
    private String name;

    @SerializedName("gender")
    private String gender;

    @SerializedName("date_of_birth")
    private String dateOfBirth;

    @SerializedName("weight")
    private Double weight;

    @SerializedName("color")
    private String color;

    @SerializedName("health_status")
    private String healthStatus;

    @SerializedName("notes")
    private String notes;

    @SerializedName("image")
    private String image;

    @SerializedName("is_active")
    private boolean isActive;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // Virtual fields
    private PetType petType;
    private PetBreed petBreed;

    // Constructor
    public Pet() {}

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

    public String getPetTypeId() {
        return petTypeId;
    }

    public void setPetTypeId(String petTypeId) {
        this.petTypeId = petTypeId;
    }

    public String getPetBreedId() {
        return petBreedId;
    }

    public void setPetBreedId(String petBreedId) {
        this.petBreedId = petBreedId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getHealthStatus() {
        return healthStatus;
    }

    public void setHealthStatus(String healthStatus) {
        this.healthStatus = healthStatus;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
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

    public PetType getPetType() {
        return petType;
    }

    public void setPetType(PetType petType) {
        this.petType = petType;
    }

    public PetBreed getPetBreed() {
        return petBreed;
    }

    public void setPetBreed(PetBreed petBreed) {
        this.petBreed = petBreed;
    }

    // Gender constants
    public static final String GENDER_MALE = "male";
    public static final String GENDER_FEMALE = "female";
    public static final String GENDER_UNKNOWN = "unknown";

    // Helper methods
    public String getDisplayName() {
        return name != null ? name : "Thú cưng";
    }

    public String getGenderDisplayName() {
        if (gender == null) {
            return "Không xác định";
        }
        switch (gender) {
            case GENDER_MALE:
                return "Đực";
            case GENDER_FEMALE:
                return "Cái";
            default:
                return "Không xác định";
        }
    }

    public String getPetTypeName() {
        return petType != null ? petType.getDisplayName() : "";
    }

    public String getPetBreedName() {
        return petBreed != null ? petBreed.getDisplayName() : "";
    }

    public String getFullBreedName() {
        String typeName = getPetTypeName();
        String breedName = getPetBreedName();
        if (!breedName.isEmpty()) {
            return typeName + " " + breedName;
        }
        return typeName;
    }

    public boolean hasImage() {
        return image != null && !image.isEmpty();
    }

    public boolean hasWeight() {
        return weight != null && weight > 0;
    }

    public boolean hasHealthStatus() {
        return healthStatus != null && !healthStatus.isEmpty();
    }

    public String getAgeString() {
        if (dateOfBirth == null || dateOfBirth.isEmpty()) return "";
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date birth = sdf.parse(dateOfBirth);
            if (birth == null) return "";
            long ageInMillis = System.currentTimeMillis() - birth.getTime();
            long ageInDays = ageInMillis / (1000 * 60 * 60 * 24);
            if (ageInDays < 30) return ageInDays + " ngày";
            long ageInMonths = ageInDays / 30;
            if (ageInMonths < 12) return ageInMonths + " tháng";
            long ageInYears = ageInMonths / 12;
            return ageInYears + " tuổi";
        } catch (ParseException e) {
            return "";
        }
    }
}
