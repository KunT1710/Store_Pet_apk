package com.example.android.ui.auth.register;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.data.repository.AuthRepository;

public class RegisterViewModel extends ViewModel {

    private final MutableLiveData<RegisterUiState> registerState = new MutableLiveData<>();
    private final AuthRepository authRepository;

    public RegisterViewModel() {
        this.authRepository = AuthRepository.getInstance();
    }

    public LiveData<RegisterUiState> getRegisterState() {
        return registerState;
    }

    public void register(String name, String email, String password, String phone) {
        registerState.setValue(RegisterUiState.loading());

        authRepository.register(name, email, password, phone, new AuthRepository.AuthCallbackWithMessage() {
            @Override
            public void onSuccess(String message) {
                registerState.postValue(RegisterUiState.success(message));
            }

            @Override
            public void onError(String message) {
                registerState.postValue(RegisterUiState.error(message));
            }
        });
    }

    // UI State class
    public static class RegisterUiState {
        private final State state;
        private final String message;

        public enum State { LOADING, SUCCESS, ERROR }

        private RegisterUiState(State state, String message) {
            this.state = state;
            this.message = message;
        }

        public static RegisterUiState loading() { return new RegisterUiState(State.LOADING, null); }
        public static RegisterUiState success(String message) { return new RegisterUiState(State.SUCCESS, message); }
        public static RegisterUiState error(String message) { return new RegisterUiState(State.ERROR, message); }

        public boolean isLoading() { return state == State.LOADING; }
        public boolean isSuccess() { return state == State.SUCCESS; }
        public boolean isError() { return state == State.ERROR; }
        public String getMessage() { return message; }
    }
}
