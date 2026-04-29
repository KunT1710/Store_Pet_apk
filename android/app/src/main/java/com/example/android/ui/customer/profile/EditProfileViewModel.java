package com.example.android.ui.customer.profile;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.session.SessionManager;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.user.User;
import com.example.android.data.repository.AuthRepository;

/**
 * ViewModel for Edit Profile screen - Customer app
 */
public class EditProfileViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final SessionManager sessionManager;

    // Profile state
    private final MutableLiveData<UiState<User>> profileState = new MutableLiveData<>();
    public LiveData<UiState<User>> getProfileState() {
        return profileState;
    }

    // Update result state
    private final MutableLiveData<UiState<User>> updateState = new MutableLiveData<>();
    public LiveData<UiState<User>> getUpdateState() {
        return updateState;
    }

    public EditProfileViewModel() {
        this.authRepository = AuthRepository.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }

    public void loadProfile() {
        profileState.setValue(UiState.loading());

        // Get from local session first
        User currentUser = sessionManager.getUser();
        if (currentUser != null) {
            profileState.setValue(UiState.success(currentUser));
        } else {
            authRepository.getCurrentUser(new AuthRepository.AuthCallback() {
                @Override
                public void onSuccess(User user, String message) {
                    profileState.setValue(UiState.success(user));
                }

                @Override
                public void onError(String message) {
                    profileState.setValue(UiState.error(message));
                }
            });
        }
    }

    public void updateProfile(String name, String phone, String address) {
        // Validation handled in fragment for UI feedback, but here for safety
        if (name == null || name.trim().isEmpty()) {
            updateState.setValue(UiState.error("Tên không được để trống"));
            return;
        }

        updateState.setValue(UiState.loading());

        User userUpdate = sessionManager.getUser();
        if (userUpdate == null) {
            userUpdate = new User();
        }
        userUpdate.setFullName(name);
        userUpdate.setPhone(phone);
        userUpdate.setAddress(address);

        authRepository.updateProfile(userUpdate, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(User user, String message) {
                updateState.setValue(UiState.success(user));
                profileState.setValue(UiState.success(user)); // Sync profile display
            }

            @Override
            public void onError(String message) {
                updateState.setValue(UiState.error(message));
            }
        });
    }

    public void updateAvatar(String avatarUrl) {
        updateState.setValue(UiState.loading());

        User userUpdate = sessionManager.getUser();
        if (userUpdate == null) return;
        userUpdate.setAvatar(avatarUrl);

        authRepository.updateProfile(userUpdate, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(User user, String message) {
                updateState.setValue(UiState.success(user));
                profileState.setValue(UiState.success(user));
            }

            @Override
            public void onError(String message) {
                updateState.setValue(UiState.error(message));
            }
        });
    }
}
