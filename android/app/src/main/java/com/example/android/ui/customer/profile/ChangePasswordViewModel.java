package com.example.android.ui.customer.profile;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.session.SessionManager;
import com.example.android.core.ui.UiState;
import com.example.android.data.repository.AuthRepository;

/**
 * ViewModel for Change Password screen - Customer app
 */
public class ChangePasswordViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final SessionManager sessionManager;

    // Loading state
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    // Result
    private final MutableLiveData<UiState<Boolean>> result = new MutableLiveData<>();
    public LiveData<UiState<Boolean>> getResult() {
        return result;
    }

    public ChangePasswordViewModel() {
        this.authRepository = AuthRepository.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }

    public void changePassword(String currentPassword, String newPassword) {
        // Validation
        String validationError = validatePassword(currentPassword, newPassword);
        if (validationError != null) {
            result.setValue(UiState.error(validationError));
            return;
        }

        result.setValue(UiState.loading());
        isLoading.setValue(true);

        authRepository.changePassword(currentPassword, newPassword, new AuthRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                result.setValue(UiState.success(true));
                isLoading.setValue(false);
            }

            @Override
            public void onError(String message) {
                result.setValue(UiState.error(message));
                isLoading.setValue(false);
            }
        });
    }

    private String validatePassword(String currentPassword, String newPassword) {
        if (currentPassword == null || currentPassword.isEmpty()) {
            return "Vui lòng nhập mật khẩu hiện tại";
        }
        if (newPassword == null || newPassword.isEmpty()) {
            return "Vui lòng nhập mật khẩu mới";
        }
        if (newPassword.length() < 6) {
            return "Mật khẩu mới phải có ít nhất 6 ký tự";
        }
        if (currentPassword.equals(newPassword)) {
            return "Mật khẩu mới không được trùng với mật khẩu hiện tại";
        }
        return null;
    }
}
