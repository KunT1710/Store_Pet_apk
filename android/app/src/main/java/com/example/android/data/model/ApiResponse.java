package com.example.android.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * ApiResponse model - generic API response wrapper
 */
public class ApiResponse<T> {

    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private T data;

    @SerializedName("error")
    private String error;

    @SerializedName("token")
    private String token;

    // Constructor
    public ApiResponse() {}

    public ApiResponse(boolean success, T data) {
        this.success = success;
        this.data = data;
    }

    public ApiResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    // Getters and Setters

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    // Helper methods
    /**
     * Check if response is successful.
     * Backend doesn't always return 'success' field,
     * so we also check if data exists or if there's no error.
     */
    public boolean isSuccess() {
        if (success) return true;
        // Backend trả về { data, message } mà không có field 'success'
        // Nếu có data hoặc có message mà không có error → coi là success
        return data != null || (error == null && message != null);
    }

    public boolean hasData() {
        return data != null;
    }

    public boolean hasError() {
        return error != null && !error.isEmpty();
    }

    public boolean hasToken() {
        return token != null && !token.isEmpty();
    }
}
