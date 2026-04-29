package com.example.android.data.model.common;

import com.google.gson.annotations.SerializedName;

/**
 * ApiError model - represents API error responses
 */
public class ApiError {

    @SerializedName("code")
    private String code;

    @SerializedName("message")
    private String message;

    @SerializedName("details")
    private String details;

    @SerializedName("timestamp")
    private String timestamp;

    // Constructor
    public ApiError() {}

    public ApiError(String message) {
        this.message = message;
    }

    public ApiError(String code, String message) {
        this.code = code;
        this.message = message;
    }

    // Getters and Setters
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    // Error codes
    public static final String ERR_NETWORK = "NETWORK_ERROR";
    public static final String ERR_TIMEOUT = "TIMEOUT";
    public static final String ERR_UNAUTHORIZED = "UNAUTHORIZED";
    public static final String ERR_FORBIDDEN = "FORBIDDEN";
    public static final String ERR_NOT_FOUND = "NOT_FOUND";
    public static final String ERR_VALIDATION = "VALIDATION_ERROR";
    public static final String ERR_SERVER = "SERVER_ERROR";
    public static final String ERR_UNKNOWN = "UNKNOWN";

    // Helper methods
    public boolean isNetworkError() {
        return ERR_NETWORK.equals(code);
    }

    public boolean isUnauthorized() {
        return ERR_UNAUTHORIZED.equals(code);
    }

    public boolean isValidationError() {
        return ERR_VALIDATION.equals(code);
    }

    public boolean isServerError() {
        return ERR_SERVER.equals(code);
    }
}
