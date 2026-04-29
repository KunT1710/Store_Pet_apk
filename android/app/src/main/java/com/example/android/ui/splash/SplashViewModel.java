package com.example.android.ui.splash;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.android.core.constants.RoleConstants;
import com.example.android.core.session.SessionManager;
import com.example.android.data.model.user.User;

/**
 * Splash ViewModel - Handles initialization logic for app startup
 * Provides navigation destination based on user session state
 */
public class SplashViewModel extends AndroidViewModel {

    public static final String DEST_LOGIN = "LOGIN";
    public static final String DEST_ADMIN = "ADMIN";
    public static final String DEST_CUSTOMER = "CUSTOMER";
    public static final String DEST_GUEST = "GUEST";

    private final MutableLiveData<NavigationState> navigationState = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isInitialized = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public SplashViewModel(@NonNull Application application) {
        super(application);
    }

    /**
     * Get navigation state LiveData
     */
    public LiveData<NavigationState> getNavigationState() {
        return navigationState;
    }

    /**
     * Get initialization state LiveData
     */
    public LiveData<Boolean> getIsInitialized() {
        return isInitialized;
    }

    /**
     * Get error message LiveData
     */
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    /**
     * Initialize app session and determine navigation destination
     */
    public void initialize() {
        try {
            isInitialized.setValue(false);

            SessionManager sessionManager = SessionManager.getInstance();
            String destination = determineDestination(sessionManager);

            NavigationState state = new NavigationState(destination, sessionManager.getUser());
            navigationState.setValue(state);

        } catch (Exception e) {
            errorMessage.setValue(e.getMessage());
            navigationState.setValue(new NavigationState(DEST_LOGIN, null));
        } finally {
            isInitialized.setValue(true);
        }
    }

    /**
     * Determine navigation destination based on session state
     */
    private String determineDestination(SessionManager sessionManager) {
        if (!sessionManager.hasLoggedInBefore()) {
            return DEST_GUEST;
        }

        if (!sessionManager.isLoggedIn()) {
            return DEST_LOGIN;
        }

        String role = sessionManager.getCurrentRole();
        if (RoleConstants.isAdmin(role) || RoleConstants.isStaff(role)) {
            return DEST_ADMIN;
        }

        return DEST_CUSTOMER;
    }

    /**
     * Check if this is first app launch
     */
    public boolean isFirstLaunch() {
        try {
            return SessionManager.getInstance().isFirstLaunch();
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * Mark first launch as completed
     */
    public void setFirstLaunchCompleted() {
        try {
            SessionManager.getInstance().setFirstLaunchCompleted();
        } catch (Exception ignored) {
        }
    }

    /**
     * Navigation state wrapper
     */
    public static class NavigationState {
        public final String destination;
        public final User currentUser;

        public NavigationState(String destination, User currentUser) {
            this.destination = destination;
            this.currentUser = currentUser;
        }

        public boolean isLoggedIn() {
            return currentUser != null;
        }

        public boolean isAdmin() {
            return DEST_ADMIN.equals(destination);
        }

        public boolean isCustomer() {
            return DEST_CUSTOMER.equals(destination);
        }

        public boolean isGuest() {
            return DEST_GUEST.equals(destination);
        }

        public boolean shouldGoToLogin() {
            return DEST_LOGIN.equals(destination);
        }
    }
}
