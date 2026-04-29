package com.example.android.ui.customer.profile;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.constants.RoleConstants;
import com.example.android.core.session.SessionManager;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.user.User;
import com.example.android.data.repository.AuthRepository;

/**
 * ViewModel for Profile screen - Customer app
 */
public class ProfileViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final SessionManager sessionManager;

    // User profile state
    private final MutableLiveData<UiState<User>> profileState = new MutableLiveData<>();
    public LiveData<UiState<User>> getProfileState() {
        return profileState;
    }

    // Update result
    private final MutableLiveData<Boolean> updateResult = new MutableLiveData<>();
    public LiveData<Boolean> getUpdateResult() {
        return updateResult;
    }

    // Loading state
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public ProfileViewModel() {
        this.authRepository = AuthRepository.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }

    public void loadProfile() {
        profileState.setValue(UiState.loading());
        isLoading.setValue(true);

        // Get from local session first
        User currentUser = sessionManager.getUser();
        if (currentUser != null) {
            profileState.setValue(UiState.success(currentUser));
            isLoading.setValue(false);
            
            // Then fetch from server
            authRepository.getCurrentUser(new AuthRepository.AuthCallback() {
                @Override
                public void onSuccess(User user, String token) {
                    profileState.setValue(UiState.success(user));
                    isLoading.setValue(false);
                }

                @Override
                public void onError(String message) {
                    // Keep local data on error
                    isLoading.setValue(false);
                }
            });
        } else {
            authRepository.getCurrentUser(new AuthRepository.AuthCallback() {
                @Override
                public void onSuccess(User user, String token) {
                    profileState.setValue(UiState.success(user));
                    isLoading.setValue(false);
                }

                @Override
                public void onError(String message) {
                    profileState.setValue(UiState.error(message));
                    isLoading.setValue(false);
                }
            });
        }
    }

    public void updateProfile(String fullName, String phone, String address) {
        // Validation
        String validationError = validateProfile(fullName, phone);
        if (validationError != null) {
            updateResult.setValue(false);
            return;
        }

        profileState.setValue(UiState.loading());
        isLoading.setValue(true);

        User userUpdate = sessionManager.getUser();
        if (userUpdate == null) {
            userUpdate = new User();
        }
        userUpdate.setFullName(fullName);
        userUpdate.setPhone(phone);
        userUpdate.setAddress(address);

        authRepository.updateProfile(userUpdate, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(User user, String token) {
                profileState.setValue(UiState.success(user));
                updateResult.setValue(true);
                isLoading.setValue(false);
            }

            @Override
            public void onError(String message) {
                profileState.setValue(UiState.error(message));
                updateResult.setValue(false);
                isLoading.setValue(false);
            }
        });
    }

    public void updateAvatar(String avatarUrl) {
        profileState.setValue(UiState.loading());
        isLoading.setValue(true);

        User userUpdate = sessionManager.getUser();
        if (userUpdate == null) return;
        userUpdate.setAvatar(avatarUrl);

        authRepository.updateProfile(userUpdate, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(User user, String token) {
                profileState.setValue(UiState.success(user));
                isLoading.setValue(false);
            }

            @Override
            public void onError(String message) {
                profileState.setValue(UiState.error(message));
                isLoading.setValue(false);
            }
        });
    }

    private String validateProfile(String fullName, String phone) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "Vui lòng nhập họ tên";
        }
        if (fullName.length() < 2) {
            return "Họ tên quá ngắn";
        }
        if (phone != null && !phone.isEmpty()) {
            if (phone.length() < 10 || phone.length() > 11) {
                return "Số điện thoại không hợp lệ";
            }
        }
        return null;
    }

    public void refresh() {
        loadProfile();
    }

    public User getCurrentUser() {
        return sessionManager.getUser();
    }

    public String getUserId() {
        return sessionManager.getUserId();
    }

    public String getUserDisplayName() {
        return sessionManager.getUserDisplayName();
    }

    public String getUserEmail() {
        return sessionManager.getUser().getEmail();
    }

    public String getRoleDisplayName() {
        return RoleConstants.getDisplayName(sessionManager.getCurrentRole());
    }

    public boolean isCustomer() {
        return sessionManager.isCustomer();
    }

    public void logout() {
        sessionManager.logout();
    }
}
