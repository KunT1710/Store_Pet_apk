package com.example.android.data.model.user;

import com.google.gson.annotations.SerializedName;

/**
 * Staff model - extended user information for employees
 */
public class Staff {

    @SerializedName("_id")
    private String id;

    @SerializedName("user_id")
    private String userId;

    @SerializedName("employee_code")
    private String employeeCode;

    @SerializedName("position")
    private String position;

    @SerializedName("hire_date")
    private String hireDate;

    @SerializedName("is_working")
    private boolean isWorking;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // Virtual fields (populated from User)
    private User user;

    // Constructor
    public Staff() {}

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getHireDate() {
        return hireDate;
    }

    public void setHireDate(String hireDate) {
        this.hireDate = hireDate;
    }

    public boolean isWorking() {
        return isWorking;
    }

    public void setWorking(boolean working) {
        isWorking = working;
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    // Position constants
    public static final String POSITION_RECEPTIONIST = "receptionist";
    public static final String POSITION_VETERINARIAN = "veterinarian";
    public static final String POSITION_GROOMER = "groomer";
    public static final String POSITION_MANAGER = "manager";
    public static final String POSITION_OTHER = "other";

    // Helper methods
    public String getDisplayName() {
        if (user != null) {
            return user.getDisplayName();
        }
        return "";
    }

    public String getEmail() {
        return user != null ? user.getEmail() : "";
    }

    public String getPhone() {
        return user != null ? user.getPhone() : "";
    }

    public String getAvatar() {
        return user != null ? user.getAvatar() : "";
    }

    public String getInitials() {
        if (user != null) {
            return user.getInitials();
        }
        return "?";
    }

    public String getPositionDisplayName() {
        if (position == null) {
            return "Nhân viên";
        }
        switch (position) {
            case POSITION_RECEPTIONIST:
                return "Lễ tân";
            case POSITION_VETERINARIAN:
                return "Bác sĩ thú y";
            case POSITION_GROOMER:
                return "Chuyên viên grooming";
            case POSITION_MANAGER:
                return "Quản lý";
            default:
                return "Nhân viên";
        }
    }

    public boolean isActive() {
        return isWorking;
    }
}
