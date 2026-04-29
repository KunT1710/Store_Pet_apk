package com.example.android.data.model.auth;

import com.google.gson.annotations.SerializedName;

/**
 * LoginRequest model - request body for login
 */
public class LoginRequest {

    @SerializedName("email")
    private String email;

    @SerializedName("password")
    private String password;

    // Constructor
    public LoginRequest() {}

    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    // Getters and Setters
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // Validation
    public boolean isValid() {
        return email != null && !email.isEmpty()
                && password != null && !password.isEmpty();
    }
}
