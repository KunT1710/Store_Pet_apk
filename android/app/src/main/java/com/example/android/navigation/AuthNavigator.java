package com.example.android.navigation;

import android.content.Context;
import android.os.Bundle;

import com.example.android.R;
import com.example.android.core.session.SessionManager;
import com.example.android.ui.admin.AdminMainActivity;
import com.example.android.ui.customer.MainActivity;
import com.example.android.ui.auth.forgot_password.ForgotPasswordFragment;
import com.example.android.ui.auth.register.RegisterFragment;

/**
 * Navigator for Authentication screens
 * Handles login, register, forgot password flows
 */
public class AuthNavigator extends Navigator {

    private static AuthNavigator instance;
    private SessionManager sessionManager;

    // Navigation destination IDs
    public static final int DEST_LOGIN = R.id.loginFragment;
    public static final int DEST_REGISTER = R.id.registerFragment;
    public static final int DEST_FORGOT_PASSWORD = R.id.forgotPasswordFragment;

    // Target activities after auth
    public static final int TARGET_CUSTOMER = 1;
    public static final int TARGET_ADMIN = 2;

    private AuthNavigator() {}

    public static synchronized AuthNavigator getInstance() {
        if (instance == null) {
            instance = new AuthNavigator();
        }
        return instance;
    }

    public void init(Context context, androidx.fragment.app.FragmentManager fragmentManager) {
        super.init(context, fragmentManager);
        this.sessionManager = SessionManager.getInstance();
    }

    @Override
    public void init(androidx.navigation.NavController navController) {
        super.init(navController);
        this.sessionManager = SessionManager.getInstance();
    }

    // ============ Navigation Methods ============

    /**
     * Navigate to login screen
     */
    public void navigateToLogin() {
        navigateTo(DEST_LOGIN);
    }

    /**
     * Navigate to register screen
     */
    public void navigateToRegister() {
        navigateTo(DEST_REGISTER);
    }

    /**
     * Navigate to forgot password screen
     */
    public void navigateToForgotPassword() {
        navigateTo(DEST_FORGOT_PASSWORD);
    }

    /**
     * Navigate back to login from register or forgot password
     */
    public void navigateBackToLogin() {
        navigateBackTo(DEST_LOGIN);
    }

    // ============ Auth Result Handling ============

    /**
     * Handle successful login - navigate based on role
     */
    public void onLoginSuccess() {
        if (sessionManager != null && sessionManager.isLoggedIn()) {
            if (sessionManager.isAdmin() || sessionManager.isStaff()) {
                navigateToAdmin();
            } else {
                navigateToCustomer();
            }
        } else {
            navigateToLogin();
        }
    }

    /**
     * Navigate to Admin/Main screen
     */
    public void navigateToAdmin() {
        if (context != null) {
            android.content.Intent intent = new android.content.Intent(context, AdminMainActivity.class);
            intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
            context.startActivity(intent);
            if (context instanceof android.app.Activity) {
                ((android.app.Activity) context).finish();
            }
        }
    }

    /**
     * Navigate to Customer/Main screen
     */
    public void navigateToCustomer() {
        if (context != null) {
            android.content.Intent intent = new android.content.Intent(context, MainActivity.class);
            intent.putExtra("MODE", "LOGGED_IN");
            intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
            context.startActivity(intent);
            if (context instanceof android.app.Activity) {
                ((android.app.Activity) context).finish();
            }
        }
    }

    // ============ Auth State Checks ============

    /**
     * Check if user is already logged in
     */
    public boolean isLoggedIn() {
        return sessionManager != null && sessionManager.isLoggedIn();
    }

    /**
     * Check if user is logged in and redirect if needed
     * Returns true if already logged in
     */
    public boolean checkAndRedirectIfLoggedIn() {
        if (isLoggedIn()) {
            onLoginSuccess();
            return true;
        }
        return false;
    }

    /**
     * Get current user role
     */
    public String getCurrentRole() {
        if (sessionManager != null) {
            return sessionManager.getCurrentRole();
        }
        return null;
    }

    /**
     * Check if current user is admin
     */
    public boolean isAdmin() {
        return sessionManager != null && sessionManager.isAdmin();
    }

    /**
     * Check if current user is staff
     */
    public boolean isStaff() {
        return sessionManager != null && sessionManager.isStaff();
    }

    // ============ Validation Helpers ============

    /**
     * Validate email format
     */
    public boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) return false;
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    /**
     * Validate password strength
     */
    public boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    // ============ Error Handling ============

    /**
     * Show error message
     */
    public void showError(String message) {
        showToast(message);
    }

    /**
     * Show network error message
     */
    public void showNetworkError() {
        showToast("Lỗi kết nối mạng. Vui lòng thử lại.");
    }

    /**
     * Show server error message
     */
    public void showServerError() {
        showToast("Lỗi máy chủ. Vui lòng thử lại sau.");
    }
}
