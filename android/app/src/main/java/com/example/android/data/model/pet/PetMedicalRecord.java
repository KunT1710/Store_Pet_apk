package com.example.android.data.model.pet;

import com.example.android.data.model.user.Staff;
import com.google.gson.annotations.SerializedName;

/**
 * PetMedicalRecord model - medical records for pets
 */
public class PetMedicalRecord {

    @SerializedName("_id")
    private String id;

    @SerializedName("pet_id")
    private String petId;

    @SerializedName("staff_id")
    private String staffId;

    @SerializedName("visit_date")
    private String visitDate;

    @SerializedName("symptoms")
    private String symptoms;

    @SerializedName("diagnosis")
    private String diagnosis;

    @SerializedName("treatment")
    private String treatment;

    @SerializedName("notes")
    private String notes;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // Virtual fields
    private Pet pet;
    private Staff staff;

    // Constructor
    public PetMedicalRecord() {}

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getVisitDate() {
        return visitDate;
    }

    public void setVisitDate(String visitDate) {
        this.visitDate = visitDate;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getTreatment() {
        return treatment;
    }

    public void setTreatment(String treatment) {
        this.treatment = treatment;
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

    public Pet getPet() {
        return pet;
    }

    public void setPet(Pet pet) {
        this.pet = pet;
    }

    public Staff getStaff() {
        return staff;
    }

    public void setStaff(Staff staff) {
        this.staff = staff;
    }

    // Helper methods
    public boolean hasSymptoms() {
        return symptoms != null && !symptoms.isEmpty();
    }

    public boolean hasDiagnosis() {
        return diagnosis != null && !diagnosis.isEmpty();
    }

    public boolean hasTreatment() {
        return treatment != null && !treatment.isEmpty();
    }

    public boolean hasNotes() {
        return notes != null && !notes.isEmpty();
    }

    public String getStaffName() {
        return staff != null ? staff.getDisplayName() : "";
    }

    public String getPetName() {
        return pet != null ? pet.getDisplayName() : "";
    }
}
