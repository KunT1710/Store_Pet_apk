package com.example.android.core.session;

import android.content.Context;
import android.content.Intent;

import com.example.android.core.constants.AppConstants;
import com.example.android.ui.auth.AuthActivity;
import com.example.android.ui.admin.AdminMainActivity;
import com.example.android.ui.customer.MainActivity;

/**
 * Manages user session state and navigation based on authentication status
 */
public class SessionManager {

    /**
     * Interface for context classes to provide SessionManager instance
     */
    public interface Provider {
        SessionManager getSessionManager();
    }

    private static volatile SessionManager instance;
    private final TokenManager tokenManager;
    private final UserSession userSession;
    private Context applicationContext;

    private SessionManager() {
        this.tokenManager = TokenManager.getInstance();
        this.userSession = UserSession.getInstance();
    }

    /**
     * Initialize SessionManager
     */
    public static void init(Context context) {
        if (instance == null) {
            synchronized (SessionManager.class) {
                if (instance == null) {
                    instance = new SessionManager();
                    instance.applicationContext = context.getApplicationContext();
                    TokenManager.init(context);
                    UserSession.init(context);
                }
            }
        }
    }

    /**
     * Get singleton instance
     */
    public static SessionManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("SessionManager not initialized. Call init(Context) first.");
        }
        return instance;
    }

    // ============ Authentication Status ============

    /**
     * Check if user is currently logged in
     */
    public boolean isLoggedIn() {
        return tokenManager.hasAccessToken();
    }

    /**
     * Check if user has logged in before (even if session expired)
     */
    public boolean hasLoggedInBefore() {
        return userSession.getUserId() != null;
    }

    /**
     * Get current user role
     */
    public String getCurrentRole() {
        return userSession.getUserRole();
    }

    /**
     * Check if current user is admin
     */
    public boolean isAdmin() {
        return userSession.isAdmin();
    }

    /**
     * Check if current user is staff
     */
    public boolean isStaff() {
        return userSession.isStaff();
    }

    /**
     * Check if current user is customer
     */
    public boolean isCustomer() {
        return userSession.isCustomer();
    }

    // ============ Login/Logout ============

    /**
     * Called when user successfully logs in
     */
    public void onLoginSuccess(String accessToken, String refreshToken, com.example.android.data.model.user.User user) {
        // Save tokens
        tokenManager.saveTokens(accessToken, refreshToken);

        // Save user info
        userSession.saveUser(user);

        // Mark as logged in
        tokenManager.saveBoolean(AppConstants.PREFS_IS_LOGGED_IN, true);
    }

    /**
     * Called when user logs out
     */
    public void logout() {
        // Clear tokens
        tokenManager.clearTokens();

        // Clear user data
        userSession.clearUser();
        userSession.clearCache();

        // Mark as logged out
        tokenManager.saveBoolean(AppConstants.PREFS_IS_LOGGED_IN, false);
    }

    // ============ Navigation ============

    /**
     * Get the appropriate main activity based on user role
     */
    public Class<?> getMainActivityClass() {
        String role = getCurrentRole();
        if ("admin".equals(role) || "staff".equals(role)) {
            return AdminMainActivity.class;
        }
        return MainActivity.class;
    }

    /**
     * Navigate to the appropriate main activity
     */
    public void navigateToMainActivity(Context context) {
        Intent intent = new Intent(context, getMainActivityClass());
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }

    /**
     * Navigate to login activity
     */
    public void navigateToLogin(Context context) {
        Intent intent = new Intent(context, AuthActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }

    /**
     * Check if should navigate to main or login
     * Returns: Intent to navigate to, or null if no navigation needed
     */
    public Intent getNavigationIntent(Context context) {
        if (isLoggedIn()) {
            Intent intent = new Intent(context, getMainActivityClass());
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            return intent;
        } else {
            Intent intent = new Intent(context, AuthActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            return intent;
        }
    }

    // ============ Token Management ============

    /**
     * Save authentication token
     */
    public void saveToken(String token) {
        tokenManager.saveAccessToken(token);
    }

    /**
     * Get authentication token
     */
    public String getToken() {
        return tokenManager.getAccessToken();
    }

    /**
     * Check if token exists
     */
    public boolean hasToken() {
        return tokenManager.hasAccessToken();
    }

    // ============ Session Helpers ============

    /**
     * Update user session data
     */
    public void updateUser(com.example.android.data.model.user.User user) {
        userSession.saveUser(user);
    }

    /**
     * Get current user
     */
    public com.example.android.data.model.user.User getUser() {
        return userSession.getUser();
    }

    /**
     * Get user display name
     */
    public String getUserDisplayName() {
        return userSession.getDisplayName();
    }

    /**
     * Get user ID
     */
    public String getUserId() {
        return userSession.getUserId();
    }

    /**
     * Check if user is logged in and perform action
     */
    public boolean requireLogin(Runnable action) {
        if (isLoggedIn()) {
            action.run();
            return true;
        }
        return false;
    }

    /**
     * Check if user has specific role
     */
    public boolean hasRole(String role) {
        return userSession.hasRole(role);
    }

    // ============ First Launch ============

    /**
     * Check if this is first launch
     */
    public boolean isFirstLaunch() {
        return tokenManager.getBoolean(AppConstants.PREFS_FIRST_LAUNCH, true);
    }

    /**
     * Mark first launch as completed
     */
    public void setFirstLaunchCompleted() {
        tokenManager.saveBoolean(AppConstants.PREFS_FIRST_LAUNCH, false);
    }

    // ============ Settings ============

    /**
     * Check if dark mode is enabled
     */
    public boolean isDarkModeEnabled() {
        return tokenManager.getBoolean(AppConstants.PREFS_DARK_MODE, false);
    }

    /**
     * Set dark mode
     */
    public void setDarkMode(boolean enabled) {
        tokenManager.saveBoolean(AppConstants.PREFS_DARK_MODE, enabled);
    }

    /**
     * Check if notifications are enabled
     */
    public boolean isNotificationEnabled() {
        return tokenManager.getBoolean(AppConstants.PREFS_NOTIFICATION_ENABLED, true);
    }

    /**
     * Set notifications enabled
     */
    public void setNotificationEnabled(boolean enabled) {
        tokenManager.saveBoolean(AppConstants.PREFS_NOTIFICATION_ENABLED, enabled);
    }

    /**
     * Get selected language
     */
    public String getLanguage() {
        return tokenManager.getString(AppConstants.PREFS_LANGUAGE, "vi");
    }

    /**
     * Set language
     */
    public void setLanguage(String language) {
        tokenManager.saveString(AppConstants.PREFS_LANGUAGE, language);
    }
}
