package com.example.android.data.model.pet;

import com.google.gson.annotations.SerializedName;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Vaccination model - records of pet vaccinations
 */
public class Vaccination {

    @SerializedName("_id")
    private String id;

    @SerializedName("pet_id")
    private String petId;

    @SerializedName("vaccine_name")
    private String vaccineName;

    @SerializedName("dose_number")
    private int doseNumber;

    @SerializedName("vaccination_date")
    private String vaccinationDate;

    @SerializedName("next_due_date")
    private String nextDueDate;

    @SerializedName("notes")
    private String notes;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // Virtual field
    private Pet pet;

    // Constructor
    public Vaccination() {}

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

    public String getVaccineName() {
        return vaccineName;
    }

    public void setVaccineName(String vaccineName) {
        this.vaccineName = vaccineName;
    }

    public int getDoseNumber() {
        return doseNumber;
    }

    public void setDoseNumber(int doseNumber) {
        this.doseNumber = doseNumber;
    }

    public String getVaccinationDate() {
        return vaccinationDate;
    }

    public void setVaccinationDate(String vaccinationDate) {
        this.vaccinationDate = vaccinationDate;
    }

    public String getNextDueDate() {
        return nextDueDate;
    }

    public void setNextDueDate(String nextDueDate) {
        this.nextDueDate = nextDueDate;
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

    // Helper methods
    public boolean hasNextDueDate() {
        return nextDueDate != null && !nextDueDate.isEmpty();
    }

    public boolean isOverdue() {
        if (!hasNextDueDate()) {
            return false;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date due = sdf.parse(nextDueDate);
            return due != null && due.before(new Date());
        } catch (ParseException e) {
            return false;
        }
    }

    public String getFormattedVaccinationDate() {
        return formatDate(vaccinationDate);
    }

    public String getFormattedNextDate() {
        return formatDate(nextDueDate);
    }

    private String formatDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return "";
        try {
            // Support both ISO and simple date formats if needed
            SimpleDateFormat from;
            if (dateStr.contains("T")) {
                from = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
            } else {
                from = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            }
            Date date = from.parse(dateStr);
            SimpleDateFormat to = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            return to.format(date);
        } catch (ParseException e) {
            return dateStr;
        }
    }

    public String getStatus() {
        if (isOverdue()) return "overdue";
        if (vaccinationDate != null) return "completed";
        return "pending";
    }

    public String getDoseDisplay() {
        return "Mũi " + doseNumber;
    }
}
