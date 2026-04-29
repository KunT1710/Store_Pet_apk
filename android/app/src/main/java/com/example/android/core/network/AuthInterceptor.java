package com.example.android.core.network;

import androidx.annotation.NonNull;

import com.example.android.core.session.SessionManager;
import com.example.android.core.session.TokenManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * OkHttp Interceptor that automatically adds authentication token to requests
 */
public class AuthInterceptor implements Interceptor {

    private final TokenManager tokenManager;

    public AuthInterceptor() {
        this.tokenManager = TokenManager.getInstance();
    }

    public AuthInterceptor(TokenManager tokenManager) {
        this.tokenManager = tokenManager;
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request originalRequest = chain.request();

        // Skip adding token for public endpoints
        String url = originalRequest.url().toString();
        if (isPublicEndpoint(url)) {
            return chain.proceed(originalRequest);
        }

        // Get token from TokenManager
        String accessToken = tokenManager.getAccessToken();

        // If no token, proceed without authorization header
        if (accessToken == null || accessToken.isEmpty()) {
            return chain.proceed(originalRequest);
        }

        // Add authorization header
        Request authenticatedRequest = originalRequest.newBuilder()
                .header("Authorization", "Bearer " + accessToken)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .build();

        Response response = chain.proceed(authenticatedRequest);

        // Handle 401 Unauthorized - try to refresh token
        if (response.code() == 401) {
            response.close();

            // Try to refresh token
            String newToken = refreshToken();
            if (newToken != null) {
                // Retry with new token
                Request retryRequest = originalRequest.newBuilder()
                        .header("Authorization", "Bearer " + newToken)
                        .header("Content-Type", "application/json")
                        .header("Accept", "application/json")
                        .build();
                return chain.proceed(retryRequest);
            }

            // If refresh failed, notify to logout
            SessionManager.getInstance().logout();
        }

        return response;
    }

    /**
     * Check if endpoint is public (doesn't require authentication)
     */
    private boolean isPublicEndpoint(String url) {
        return url.contains("/auth/login")
                || url.contains("/auth/register")
                || url.contains("/auth/forgot-password")
                || url.contains("/auth/reset-password")
                || url.contains("/products")
                || url.contains("/services")
                || url.contains("/pet-types")
                || url.contains("/pet-breeds");
    }

    /**
     * Attempt to refresh access token
     */
    private String refreshToken() {
        String refreshToken = tokenManager.getRefreshToken();
        if (refreshToken == null || refreshToken.isEmpty()) {
            return null;
        }

        // TODO: Implement actual refresh token API call
        // The backend needs a /auth/refresh-token endpoint.
        // For now, return null to trigger logout.
        return null;
    }

    /**
     * Create OkHttpClient with AuthInterceptor
     */
    public static OkHttpClient.Builder createAuthenticatedClient(OkHttpClient.Builder builder) {
        return builder.addInterceptor(new AuthInterceptor());
    }
}
