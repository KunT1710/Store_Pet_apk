package com.example.android.data.source.local;

import android.content.Context;

import com.example.android.core.constants.AppConstants;
import com.example.android.core.session.SessionManager;
import com.example.android.core.session.TokenManager;
import com.example.android.core.session.UserSession;
import com.example.android.data.model.user.User;

/**
 * Local data source for authentication operations (SharedPreferences)
 */
public class AuthLocalDataSource {

    private static AuthLocalDataSource instance;
    private final TokenManager tokenManager;
    private final UserSession userSession;

    private AuthLocalDataSource(Context context) {
        TokenManager.init(context);
        UserSession.init(context);
        this.tokenManager = TokenManager.getInstance();
        this.userSession = UserSession.getInstance();
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new AuthLocalDataSource(context);
        }
    }

    public static AuthLocalDataSource getInstance() {
        if (instance == null) {
            throw new IllegalStateException("AuthLocalDataSource not initialized. Call init(Context) first.");
        }
        return instance;
    }

    // ============ Token Management ============

    public void saveTokens(String accessToken, String refreshToken) {
        tokenManager.saveAccessToken(accessToken);
        tokenManager.saveRefreshToken(refreshToken);
    }

    public String getAccessToken() {
        return tokenManager.getAccessToken();
    }

    public String getRefreshToken() {
        return tokenManager.getRefreshToken();
    }

    public boolean hasToken() {
        return tokenManager.hasAccessToken();
    }

    public void clearTokens() {
        tokenManager.clearTokens();
    }

    // ============ User Session ============

    public void saveUser(User user) {
        userSession.saveUser(user);
    }

    public User getUser() {
        return userSession.getUser();
    }

    public String getUserId() {
        return userSession.getUserId();
    }

    public String getUserRole() {
        return userSession.getUserRole();
    }

    public boolean isAdmin() {
        return userSession.isAdmin();
    }

    public boolean isStaff() {
        return userSession.isStaff();
    }

    public boolean isCustomer() {
        return userSession.isCustomer();
    }

    public void clearUser() {
        userSession.clearUser();
    }

    // ============ Login State ============

    public boolean isLoggedIn() {
        return hasToken();
    }

    public void saveLoginState(boolean isLoggedIn) {
        tokenManager.saveBoolean(AppConstants.PREFS_IS_LOGGED_IN, isLoggedIn);
    }

    public boolean wasLoggedInBefore() {
        return tokenManager.getBoolean(AppConstants.PREFS_IS_LOGGED_IN, false);
    }

    // ============ Complete Logout ============

    public void logout() {
        clearTokens();
        clearUser();
        saveLoginState(false);
    }
}
