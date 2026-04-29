package com.example.android.core.session;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.android.core.constants.AppConstants;
import com.google.gson.Gson;

/**
 * Manages access and refresh tokens with SharedPreferences
 */
public class TokenManager {

    private static volatile TokenManager instance;
    private SharedPreferences prefs;
    private Gson gson = new Gson();

    private TokenManager() {}

    /**
     * Initialize TokenManager
     */
    public static void init(Context context) {
        if (instance == null) {
            synchronized (TokenManager.class) {
                if (instance == null) {
                    instance = new TokenManager();
                    instance.prefs = context.getApplicationContext()
                            .getSharedPreferences(AppConstants.PREFS_NAME, Context.MODE_PRIVATE);
                }
            }
        }
    }

    /**
     * Get singleton instance
     */
    public static TokenManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("TokenManager not initialized. Call init(Context) first.");
        }
        return instance;
    }

    // ============ Access Token ============

    /**
     * Save access token
     */
    public void saveAccessToken(String token) {
        prefs.edit().putString(AppConstants.PREFS_TOKEN, token).apply();
    }

    /**
     * Get access token
     */
    public String getAccessToken() {
        return prefs.getString(AppConstants.PREFS_TOKEN, null);
    }

    /**
     * Check if access token exists
     */
    public boolean hasAccessToken() {
        String token = getAccessToken();
        return token != null && !token.isEmpty();
    }

    /**
     * Clear access token
     */
    public void clearAccessToken() {
        prefs.edit().remove(AppConstants.PREFS_TOKEN).apply();
    }

    // ============ Refresh Token ============

    /**
     * Save refresh token
     */
    public void saveRefreshToken(String token) {
        prefs.edit().putString(AppConstants.PREFS_REFRESH_TOKEN, token).apply();
    }

    /**
     * Get refresh token
     */
    public String getRefreshToken() {
        return prefs.getString(AppConstants.PREFS_REFRESH_TOKEN, null);
    }

    /**
     * Check if refresh token exists
     */
    public boolean hasRefreshToken() {
        String token = getRefreshToken();
        return token != null && !token.isEmpty();
    }

    /**
     * Clear refresh token
     */
    public void clearRefreshToken() {
        prefs.edit().remove(AppConstants.PREFS_REFRESH_TOKEN).apply();
    }

    // ============ Token Pair ============

    /**
     * Save both access and refresh tokens
     */
    public void saveTokens(String accessToken, String refreshToken) {
        prefs.edit()
                .putString(AppConstants.PREFS_TOKEN, accessToken)
                .putString(AppConstants.PREFS_REFRESH_TOKEN, refreshToken)
                .apply();
    }

    /**
     * Check if any token exists
     */
    public boolean hasTokens() {
        return hasAccessToken();
    }

    /**
     * Clear all tokens
     */
    public void clearTokens() {
        prefs.edit()
                .remove(AppConstants.PREFS_TOKEN)
                .remove(AppConstants.PREFS_REFRESH_TOKEN)
                .apply();
    }

    // ============ Generic Methods ============

    /**
     * Save string value
     */
    public void saveString(String key, String value) {
        prefs.edit().putString(key, value).apply();
    }

    /**
     * Get string value
     */
    public String getString(String key, String defaultValue) {
        return prefs.getString(key, defaultValue);
    }

    /**
     * Save int value
     */
    public void saveInt(String key, int value) {
        prefs.edit().putInt(key, value).apply();
    }

    /**
     * Get int value
     */
    public int getInt(String key, int defaultValue) {
        return prefs.getInt(key, defaultValue);
    }

    /**
     * Save boolean value
     */
    public void saveBoolean(String key, boolean value) {
        prefs.edit().putBoolean(key, value).apply();
    }

    /**
     * Get boolean value
     */
    public boolean getBoolean(String key, boolean defaultValue) {
        return prefs.getBoolean(key, defaultValue);
    }

    /**
     * Save object as JSON
     */
    public <T> void saveObject(String key, T object) {
        String json = gson.toJson(object);
        prefs.edit().putString(key, json).apply();
    }

    /**
     * Get object from JSON
     */
    public <T> T getObject(String key, Class<T> classOfT) {
        String json = prefs.getString(key, null);
        if (json == null) {
            return null;
        }
        return gson.fromJson(json, classOfT);
    }

    /**
     * Remove value by key
     */
    public void remove(String key) {
        prefs.edit().remove(key).apply();
    }

    /**
     * Clear all preferences
     */
    public void clearAll() {
        prefs.edit().clear().apply();
    }

    /**
     * Check if key exists
     */
    public boolean contains(String key) {
        return prefs.contains(key);
    }

    /**
     * Register preference change listener
     */
    public void registerOnSharedPreferenceChangeListener(
            SharedPreferences.OnSharedPreferenceChangeListener listener) {
        prefs.registerOnSharedPreferenceChangeListener(listener);
    }

    /**
     * Unregister preference change listener
     */
    public void unregisterOnSharedPreferenceChangeListener(
            SharedPreferences.OnSharedPreferenceChangeListener listener) {
        prefs.unregisterOnSharedPreferenceChangeListener(listener);
    }
}
