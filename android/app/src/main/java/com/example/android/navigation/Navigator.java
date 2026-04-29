package com.example.android.navigation;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.NavGraph;
import androidx.navigation.NavHostController;
import androidx.navigation.fragment.NavHostFragment;

import com.example.android.R;
import com.example.android.core.constants.RoleConstants;

/**
 * Base Navigator interface for navigation management
 */
public abstract class Navigator {

    protected NavController navController;
    protected FragmentManager fragmentManager;
    protected Context context;

    /**
     * Initialize navigator with context and fragment manager
     */
    public void init(Context context, FragmentManager fragmentManager) {
        this.context = context;
        this.fragmentManager = fragmentManager;
    }

    /**
     * Initialize with NavController
     */
    public void init(NavController navController) {
        this.navController = navController;
    }

    /**
     * Navigate to destination
     */
    public void navigateTo(int destinationId) {
        if (navController != null) {
            navController.navigate(destinationId);
        }
    }

    /**
     * Navigate with bundle
     */
    public void navigateTo(int destinationId, Bundle args) {
        if (navController != null) {
            navController.navigate(destinationId, args);
        }
    }

    /**
     * Navigate with animations
     */
    public void navigateToWithAnim(int destinationId, int enterAnim, int exitAnim, int popEnterAnim, int popExitAnim) {
        if (navController != null) {
            navController.navigate(destinationId, null,
                new androidx.navigation.NavOptions.Builder()
                    .setEnterAnim(enterAnim)
                    .setExitAnim(exitAnim)
                    .setPopEnterAnim(popEnterAnim)
                    .setPopExitAnim(popExitAnim)
                    .build());
        }
    }

    /**
     * Navigate back
     */
    public void navigateBack() {
        if (navController != null) {
            navController.navigateUp();
        }
    }

    /**
     * Navigate back to destination
     */
    public void navigateBackTo(int destinationId) {
        if (navController != null) {
            navController.popBackStack(destinationId, false);
        }
    }

    /**
     * Clear back stack and navigate
     */
    public void clearBackStackAndNavigate(int destinationId) {
        if (navController != null) {
            navController.popBackStack(navController.getGraph().getStartDestinationId(), true);
            navController.navigate(destinationId);
        }
    }

    /**
     * Check if can navigate back
     */
    public boolean canNavigateBack() {
        return navController != null && navController.navigateUp();
    }

    /**
     * Get current destination ID
     */
    public int getCurrentDestinationId() {
        return navController != null && navController.getCurrentDestination() != null 
            ? navController.getCurrentDestination().getId() 
            : -1;
    }

    /**
     * Get current destination name
     */
    public String getCurrentDestinationName() {
        return navController != null && navController.getCurrentDestination() != null 
            ? navController.getCurrentDestination().getLabel().toString() 
            : "";
    }

    /**
     * Show toast message
     */
    protected void showToast(String message) {
        if (context != null) {
            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Check if user has permission
     */
    protected boolean hasPermission(String permission) {
        if (context instanceof com.example.android.core.session.SessionManager.Provider) {
            String role = ((com.example.android.core.session.SessionManager.Provider) context).getSessionManager().getCurrentRole();
            return RoleConstants.hasPermission(role, permission);
        }
        return false;
    }

    /**
     * Check if current user is admin
     */
    protected boolean isAdmin() {
        if (context instanceof com.example.android.core.session.SessionManager.Provider) {
            return ((com.example.android.core.session.SessionManager.Provider) context).getSessionManager().isAdmin();
        }
        return false;
    }

    /**
     * Check if current user is staff
     */
    protected boolean isStaff() {
        if (context instanceof com.example.android.core.session.SessionManager.Provider) {
            return ((com.example.android.core.session.SessionManager.Provider) context).getSessionManager().isStaff();
        }
        return false;
    }

    /**
     * Check if current user is customer
     */
    protected boolean isCustomer() {
        if (context instanceof com.example.android.core.session.SessionManager.Provider) {
            return ((com.example.android.core.session.SessionManager.Provider) context).getSessionManager().isCustomer();
        }
        return false;
    }
}
