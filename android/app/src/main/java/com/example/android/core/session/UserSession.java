package com.example.android.core.session;

import android.content.Context;

import com.example.android.core.constants.AppConstants;
import com.example.android.data.model.user.User;
import com.google.gson.Gson;

/**
 * Manages user session data with SharedPreferences
 */
public class UserSession {

    private static volatile UserSession instance;
    private final TokenManager tokenManager;
    private final Gson gson = new Gson();
    private User cachedUser;

    private UserSession() {
        this.tokenManager = TokenManager.getInstance();
    }

    /**
     * Initialize UserSession
     */
    public static void init(Context context) {
        if (instance == null) {
            synchronized (UserSession.class) {
                if (instance == null) {
                    instance = new UserSession();
                }
            }
        }
    }

    /**
     * Get singleton instance
     */
    public static UserSession getInstance() {
        if (instance == null) {
            throw new IllegalStateException("UserSession not initialized. Call init(Context) first.");
        }
        return instance;
    }

    // ============ User Info ============

    /**
     * Save user to session
     */
    public void saveUser(User user) {
        cachedUser = user;
        tokenManager.saveObject(KEY_USER, user);

        if (user != null) {
            tokenManager.saveString(AppConstants.PREFS_USER_ID, user.getId());
            tokenManager.saveString(AppConstants.PREFS_USER_NAME, user.getName());
            tokenManager.saveString(AppConstants.PREFS_USER_EMAIL, user.getEmail());
            tokenManager.saveString(AppConstants.PREFS_USER_ROLE, user.getRoleId());
            tokenManager.saveString(AppConstants.PREFS_USER_AVATAR, user.getAvatar());
        }
    }

    /**
     * Get current user from cache or storage
     */
    public User getUser() {
        if (cachedUser != null) {
            return cachedUser;
        }
        cachedUser = tokenManager.getObject(KEY_USER, User.class);
        return cachedUser;
    }

    /**
     * Get user ID
     */
    public String getUserId() {
        return tokenManager.getString(AppConstants.PREFS_USER_ID, null);
    }

    /**
     * Get user name
     */
    public String getUserName() {
        return tokenManager.getString(AppConstants.PREFS_USER_NAME, null);
    }

    /**
     * Get user email
     */
    public String getUserEmail() {
        return tokenManager.getString(AppConstants.PREFS_USER_EMAIL, null);
    }

    /**
     * Get user role
     */
    public String getUserRole() {
        return tokenManager.getString(AppConstants.PREFS_USER_ROLE, null);
    }

    /**
     * Get user avatar URL
     */
    public String getUserAvatar() {
        return tokenManager.getString(AppConstants.PREFS_USER_AVATAR, null);
    }

    /**
     * Clear cached user
     */
    public void clearCache() {
        cachedUser = null;
    }

    // ============ Role Checks ============

    /**
     * Check if current user is admin
     */
    public boolean isAdmin() {
        String role = getUserRole();
        return "admin".equals(role);
    }

    /**
     * Check if current user is staff
     */
    public boolean isStaff() {
        String role = getUserRole();
        return "staff".equals(role);
    }

    /**
     * Check if current user is customer
     */
    public boolean isCustomer() {
        String role = getUserRole();
        return "customer".equals(role);
    }

    /**
     * Check if current user has specific role
     */
    public boolean hasRole(String role) {
        String currentRole = getUserRole();
        return role != null && role.equals(currentRole);
    }

    /**
     * Check if user can access admin features
     */
    public boolean canAccessAdmin() {
        String role = getUserRole();
        return "admin".equals(role) || "staff".equals(role);
    }

    // ============ Display Helpers ============

    /**
     * Get user display name (fallback to email if name is null)
     */
    public String getDisplayName() {
        String name = getUserName();
        if (name != null && !name.isEmpty()) {
            return name;
        }
        return getUserEmail();
    }

    /**
     * Get user initials for avatar placeholder
     */
    public String getInitials() {
        String name = getUserName();
        if (name == null || name.isEmpty()) {
            return "?";
        }
        String[] parts = name.split(" ");
        if (parts.length >= 2) {
            return (parts[0].charAt(0) + "" + parts[parts.length - 1].charAt(0)).toUpperCase();
        }
        return String.valueOf(name.charAt(0)).toUpperCase();
    }

    /**
     * Check if user has completed profile
     */
    public boolean hasCompleteProfile() {
        User user = getUser();
        return user != null
                && user.getName() != null && !user.getName().isEmpty()
                && user.getEmail() != null && !user.getEmail().isEmpty()
                && user.getPhone() != null && !user.getPhone().isEmpty();
    }

    // ============ Clear Session ============

    /**
     * Clear user data from session
     */
    public void clearUser() {
        cachedUser = null;
        tokenManager.remove(KEY_USER);
        tokenManager.remove(AppConstants.PREFS_USER_ID);
        tokenManager.remove(AppConstants.PREFS_USER_NAME);
        tokenManager.remove(AppConstants.PREFS_USER_EMAIL);
        tokenManager.remove(AppConstants.PREFS_USER_ROLE);
        tokenManager.remove(AppConstants.PREFS_USER_AVATAR);
    }

    // Keys
    private static final String KEY_USER = "current_user";
}
