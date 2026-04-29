package com.example.android.ui.auth.forgot_password;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.android.core.utils.ValidationUtils;
import com.example.android.data.repository.AuthRepository;

/**
 * ViewModel for Forgot Password screen
 * Handles email validation and password reset request
 */
public class ForgotPasswordViewModel extends AndroidViewModel {

    private final AuthRepository authRepository;

    // UI State
    private final MutableLiveData<UiState<Boolean>> uiState = new MutableLiveData<>(UiState.idle());
    private final MutableLiveData<String> email = new MutableLiveData<>("");
    private final MutableLiveData<String> emailError = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public ForgotPasswordViewModel(@NonNull Application application) {
        super(application);
        this.authRepository = AuthRepository.getInstance();
    }

    // ============ Getters ============

    public LiveData<UiState<Boolean>> getUiState() {
        return uiState;
    }

    public LiveData<String> getEmail() {
        return email;
    }

    public LiveData<String> getEmailError() {
        return emailError;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    // ============ Setters ============

    public void setEmail(String emailValue) {
        email.setValue(emailValue);
        emailError.setValue(null);
    }

    // ============ Validation ============

    /**
     * Validate email format
     */
    public boolean validateEmail() {
        String emailValue = email.getValue();
        if (emailValue == null || emailValue.trim().isEmpty()) {
            emailError.setValue("Vui lòng nhập email");
            return false;
        }
        if (!ValidationUtils.isValidEmail(emailValue.trim())) {
            emailError.setValue("Email không hợp lệ");
            return false;
        }
        emailError.setValue(null);
        return true;
    }

    /**
     * Check if form is valid
     */
    public boolean isFormValid() {
        return validateEmail();
    }

    // ============ Actions ============

    /**
     * Request password reset
     */
    public void requestPasswordReset() {
        if (!isFormValid()) {
            return;
        }

        String emailValue = email.getValue().trim();
        isLoading.setValue(true);
        uiState.setValue(UiState.loading());

        authRepository.forgotPassword(emailValue, new AuthRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                isLoading.postValue(false);
                uiState.postValue(UiState.success(true));
            }

            @Override
            public void onError(String message) {
                isLoading.postValue(false);
                uiState.postValue(UiState.error(message));
            }
        });
    }

    /**
     * Resend verification email
     */
    public void resendVerificationEmail() {
        requestPasswordReset();
    }

    /**
     * Reset state to idle
     */
    public void reset() {
        uiState.setValue(UiState.idle());
        emailError.setValue(null);
        isLoading.setValue(false);
    }

    // ============ UiState ============

    public static class UiState<T> {
        public final State state;
        public final T data;
        public final String message;

        public enum State {
            IDLE,
            LOADING,
            SUCCESS,
            ERROR
        }

        private UiState(State state, T data, String message) {
            this.state = state;
            this.data = data;
            this.message = message;
        }

        public static <T> UiState<T> idle() {
            return new UiState<>(State.IDLE, null, null);
        }

        public static <T> UiState<T> loading() {
            return new UiState<>(State.LOADING, null, null);
        }

        public static <T> UiState<T> success(T data) {
            return new UiState<>(State.SUCCESS, data, null);
        }

        public static <T> UiState<T> error(String message) {
            return new UiState<>(State.ERROR, null, message);
        }

        public boolean isIdle() { return state == State.IDLE; }
        public boolean isLoading() { return state == State.LOADING; }
        public boolean isSuccess() { return state == State.SUCCESS; }
        public boolean isError() { return state == State.ERROR; }
    }
}
