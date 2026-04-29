package com.example.android.core.network;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Generic wrapper class for network operation results
 * Represents the result of a network operation with states: Loading, Success, Error
 * @param <T> The type of data returned on success
 */
public class NetworkResult<T> {

    private final Status status;
    private final T data;
    private final String message;
    private final int code;

    private NetworkResult(@NonNull Status status, @Nullable T data, @Nullable String message, int code) {
        this.status = status;
        this.data = data;
        this.message = message;
        this.code = code;
    }

    /**
     * Create a loading state result
     */
    public static <T> NetworkResult<T> loading() {
        return new NetworkResult<>(Status.LOADING, null, null, 0);
    }

    /**
     * Create a success state result with data
     */
    public static <T> NetworkResult<T> success(@NonNull T data) {
        return new NetworkResult<>(Status.SUCCESS, data, null, 200);
    }

    /**
     * Create a success state result with data and message
     */
    public static <T> NetworkResult<T> success(@NonNull T data, @Nullable String message) {
        return new NetworkResult<>(Status.SUCCESS, data, message, 200);
    }

    /**
     * Create an error state result
     */
    public static <T> NetworkResult<T> error(@NonNull String message) {
        return new NetworkResult<>(Status.ERROR, null, message, -1);
    }

    /**
     * Create an error state result with code
     */
    public static <T> NetworkResult<T> error(@NonNull String message, int code) {
        return new NetworkResult<>(Status.ERROR, null, message, code);
    }

    /**
     * Create a network error result
     */
    public static <T> NetworkResult<T> networkError(@Nullable String message) {
        return new NetworkResult<>(Status.NETWORK_ERROR, null, message, -1);
    }

    /**
     * Create a timeout error result
     */
    public static <T> NetworkResult<T> timeoutError(@Nullable String message) {
        return new NetworkResult<>(Status.TIMEOUT_ERROR, null, message, -2);
    }

    /**
     * Create an unauthorized error result
     */
    public static <T> NetworkResult<T> unauthorized(@Nullable String message) {
        return new NetworkResult<>(Status.UNAUTHORIZED, null, message, 401);
    }

    /**
     * Create a not found error result
     */
    public static <T> NetworkResult<T> notFound(@Nullable String message) {
        return new NetworkResult<>(Status.NOT_FOUND, null, message, 404);
    }

    /**
     * Create a server error result
     */
    public static <T> NetworkResult<T> serverError(@Nullable String message) {
        return new NetworkResult<>(Status.SERVER_ERROR, null, message, 500);
    }

    /**
     * Create an empty state result
     */
    public static <T> NetworkResult<T> empty() {
        return new NetworkResult<>(Status.EMPTY, null, null, 0);
    }

    // ============ Getters ============

    @NonNull
    public Status getStatus() {
        return status;
    }

    @Nullable
    public T getData() {
        return data;
    }

    @Nullable
    public String getMessage() {
        return message;
    }

    public int getCode() {
        return code;
    }

    // ============ State Checks ============

    public boolean isLoading() {
        return status == Status.LOADING;
    }

    public boolean isSuccess() {
        return status == Status.SUCCESS;
    }

    public boolean isError() {
        return status == Status.ERROR;
    }

    public boolean isNetworkError() {
        return status == Status.NETWORK_ERROR;
    }

    public boolean isTimeoutError() {
        return status == Status.TIMEOUT_ERROR;
    }

    public boolean isUnauthorized() {
        return status == Status.UNAUTHORIZED;
    }

    public boolean isNotFound() {
        return status == Status.NOT_FOUND;
    }

    public boolean isServerError() {
        return status == Status.SERVER_ERROR;
    }

    public boolean isEmpty() {
        return status == Status.EMPTY;
    }

    // ============ Result Extraction ============

    /**
     * Get data or throw exception if error
     */
    @NonNull
    public T getDataOrThrow() {
        if (isSuccess() && data != null) {
            return data;
        }
        throw new IllegalStateException("Result is not successful: " + message);
    }

    /**
     * Get data or default value
     */
    @NonNull
    public T getDataOrDefault(@NonNull T defaultValue) {
        if (isSuccess() && data != null) {
            return data;
        }
        return defaultValue;
    }

    /**
     * Get message or default
     */
    @NonNull
    public String getMessageOrDefault(@NonNull String defaultMessage) {
        return message != null ? message : defaultMessage;
    }

    // ============ Enum Status ============

    public enum Status {
        LOADING,
        SUCCESS,
        ERROR,
        NETWORK_ERROR,
        TIMEOUT_ERROR,
        UNAUTHORIZED,
        NOT_FOUND,
        SERVER_ERROR,
        EMPTY
    }

    // ============ Builder ============

    public static class Builder<T> {
        private Status status = Status.LOADING;
        private T data;
        private String message;
        private int code = 0;

        public Builder<T> setStatus(Status status) {
            this.status = status;
            return this;
        }

        public Builder<T> setData(T data) {
            this.data = data;
            return this;
        }

        public Builder<T> setMessage(String message) {
            this.message = message;
            return this;
        }

        public Builder<T> setCode(int code) {
            this.code = code;
            return this;
        }

        public NetworkResult<T> build() {
            return new NetworkResult<>(status, data, message, code);
        }
    }

    @Override
    public String toString() {
        return "NetworkResult{" +
                "status=" + status +
                ", data=" + data +
                ", message='" + message + '\'' +
                ", code=" + code +
                '}';
    }
}
