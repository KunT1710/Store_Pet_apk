package com.example.android.data.source.remote;

import com.example.android.core.network.RetrofitClient;
import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.auth.LoginRequest;
import com.example.android.data.model.auth.RegisterRequest;
import com.example.android.data.model.user.User;

import retrofit2.Call;
import retrofit2.Retrofit;

/**
 * Remote data source for authentication operations
 */
public class AuthRemoteDataSource {

    private final Retrofit retrofit;

    public AuthRemoteDataSource() {
        this.retrofit = RetrofitClient.getInstance().getRetrofit();
    }

    private AuthService createService() {
        return retrofit.create(AuthService.class);
    }

    // Login
    public Call<ApiResponse<LoginResult>> login(LoginRequest request) {
        return createService().login(request);
    }

    // Register
    public Call<ApiResponse<User>> register(RegisterRequest request) {
        return createService().register(request);
    }

    // Forgot password
    public Call<ApiResponse> forgotPassword(String email) {
        return createService().forgotPassword(email);
    }

    // Logout
    public Call<ApiResponse> logout() {
        return createService().logout();
    }

    // Get current user
    public Call<ApiResponse<User>> getCurrentUser() {
        return createService().getCurrentUser();
    }

    // Update profile
    public Call<ApiResponse<User>> updateProfile(User user) {
        return createService().updateProfile(user);
    }

    // Change password
    public Call<ApiResponse> changePassword(String oldPassword, String newPassword) {
        return createService().changePassword(new PasswordChangeRequest(oldPassword, newPassword));
    }

    /**
     * Auth API Service interface
     */
    public interface AuthService {

        @retrofit2.http.POST("auth/login")
        Call<ApiResponse<LoginResult>> login(@retrofit2.http.Body LoginRequest request);

        @retrofit2.http.POST("auth/register")
        Call<ApiResponse<User>> register(@retrofit2.http.Body RegisterRequest request);

        @retrofit2.http.POST("auth/forgot-password")
        Call<ApiResponse> forgotPassword(@retrofit2.http.Body String email);

        @retrofit2.http.POST("auth/logout")
        Call<ApiResponse> logout();

        @retrofit2.http.GET("auth/me")
        Call<ApiResponse<User>> getCurrentUser();

        @retrofit2.http.PUT("auth/profile")
        Call<ApiResponse<User>> updateProfile(@retrofit2.http.Body User user);

        @retrofit2.http.PUT("auth/change-password")
        Call<ApiResponse> changePassword(
                @retrofit2.http.Body PasswordChangeRequest request
        );
    }

    /**
     * Login result with token
     */
    public static class LoginResult {
        public String token;
        public String refreshToken;
        public User user;
    }

    /**
     * Password change request
     */
    public static class PasswordChangeRequest {
        public String oldPassword;
        public String newPassword;

        public PasswordChangeRequest(String oldPassword, String newPassword) {
            this.oldPassword = oldPassword;
            this.newPassword = newPassword;
        }
    }
}
