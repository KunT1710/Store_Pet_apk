package com.example.android.base;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.HashMap;
import java.util.Map;

/**
 * Base ViewModel với LiveData support cho state management
 * @param <T> State type
 */
public abstract class BaseViewModel<T> extends ViewModel {

    protected final MutableLiveData<UiState<T>> uiState = new MutableLiveData<>();

    public LiveData<UiState<T>> getUiState() {
        return uiState;
    }

    protected void setLoading() {
        uiState.setValue(UiState.loading());
    }

    protected void setSuccess(T data) {
        uiState.setValue(UiState.success(data));
    }

    protected void setError(String message) {
        uiState.setValue(UiState.error(message));
    }

    protected void setMessage(String message) {
        uiState.setValue(UiState.message(message));
    }

    /**
     * UI State wrapper class
     * @param <T> Data type
     */
    public static class UiState<T> {
        public final State state;
        public final T data;
        public final String message;
        public final Throwable error;

        public enum State {
            LOADING,
            SUCCESS,
            ERROR,
            MESSAGE
        }

        private UiState(State state, T data, String message, Throwable error) {
            this.state = state;
            this.data = data;
            this.message = message;
            this.error = error;
        }

        public static <T> UiState<T> loading() {
            return new UiState<>(State.LOADING, null, null, null);
        }

        public static <T> UiState<T> success(T data) {
            return new UiState<>(State.SUCCESS, data, null, null);
        }

        public static <T> UiState<T> error(String message) {
            return new UiState<>(State.ERROR, null, message, null);
        }

        public static <T> UiState<T> error(Throwable error) {
            return new UiState<>(State.ERROR, null, error.getMessage(), error);
        }

        public static <T> UiState<T> message(String message) {
            return new UiState<>(State.MESSAGE, null, message, null);
        }

        public boolean isLoading() {
            return state == State.LOADING;
        }

        public boolean isSuccess() {
            return state == State.SUCCESS;
        }

        public boolean isError() {
            return state == State.ERROR;
        }
    }
}
