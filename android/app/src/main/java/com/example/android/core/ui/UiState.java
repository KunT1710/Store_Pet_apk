package com.example.android.core.ui;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Sealed class representing UI state for MVVM architecture
 * Use this class to represent different states of UI: Loading, Success, Error, Empty
 */
public abstract class UiState<T> {

    private UiState() {}

    /**
     * Loading state - data is being fetched
     */
    public static final class Loading<T> extends UiState<T> {

        private final String message;

        public Loading() {
            this.message = null;
        }

        public Loading(@Nullable String message) {
            this.message = message;
        }

        @Nullable
        public String getMessage() {
            return message;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            return o instanceof Loading;
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    /**
     * Success state - data fetched successfully
     */
    public static final class Success<T> extends UiState<T> {

        @NonNull
        private final T data;

        public Success(@NonNull T data) {
            this.data = data;
        }

        @NonNull
        public T getData() {
            return data;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            return o instanceof Success && data.equals(((Success<?>) o).data);
        }

        @Override
        public int hashCode() {
            return data.hashCode();
        }
    }

    /**
     * Error state - an error occurred
     */
    public static final class Error<T> extends UiState<T> {

        @NonNull
        private final String message;
        private final int code;
        @Nullable
        private final Throwable throwable;

        public Error(@NonNull String message) {
            this(message, -1, null);
        }

        public Error(@NonNull String message, int code) {
            this(message, code, null);
        }

        public Error(@NonNull String message, int code, @Nullable Throwable throwable) {
            this.message = message;
            this.code = code;
            this.throwable = throwable;
        }

        @NonNull
        public String getMessage() {
            return message;
        }

        public int getCode() {
            return code;
        }

        @Nullable
        public Throwable getThrowable() {
            return throwable;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            return o instanceof Error && message.equals(((Error<?>) o).message);
        }

        @Override
        public int hashCode() {
            return message.hashCode();
        }
    }

    /**
     * Empty state - no data available
     */
    public static final class Empty<T> extends UiState<T> {

        @Nullable
        private final String message;

        public Empty() {
            this(null);
        }

        public Empty(@Nullable String message) {
            this.message = message;
        }

        @Nullable
        public String getMessage() {
            return message;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            return o instanceof Empty;
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    // ============ Static Factory Methods ============

    public static <T> UiState<T> loading() {
        return new Loading<>();
    }

    public static <T> UiState<T> loading(@Nullable String message) {
        return new Loading<>(message);
    }

    public static <T> UiState<T> success(@NonNull T data) {
        return new Success<>(data);
    }

    public static <T> UiState<T> error(@NonNull String message) {
        return new Error<>(message);
    }

    public static <T> UiState<T> error(@NonNull String message, int code) {
        return new Error<>(message, code);
    }

    public static <T> UiState<T> empty() {
        return new Empty<>();
    }

    public static <T> UiState<T> empty(@Nullable String message) {
        return new Empty<>(message);
    }

    public static <T> UiState<T> idle() {
        return new Idle<>();
    }

    /**
     * Idle state - initial state
     */
    public static final class Idle<T> extends UiState<T> {
        @Override
        public boolean equals(Object o) {
            return o instanceof Idle;
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    // ============ State Checks ============

    public boolean isIdle() {
        return this instanceof Idle;
    }

    public boolean isLoading() {
        return this instanceof Loading;
    }

    public boolean isSuccess() {
        return this instanceof Success;
    }

    public boolean isError() {
        return this instanceof Error;
    }

    public boolean isEmpty() {
        return this instanceof Empty;
    }

    // ============ Data Extraction ============

    @Nullable
    public T getDataOrNull() {
        if (this instanceof Success) {
            return ((Success<T>) this).getData();
        }
        return null;
    }

    @Nullable
    public String getMessageOrNull() {
        if (this instanceof Error) {
            return ((Error<T>) this).getMessage();
        } else if (this instanceof Loading) {
            return ((Loading<T>) this).getMessage();
        } else if (this instanceof Empty) {
            return ((Empty<T>) this).getMessage();
        }
        return null;
    }

    @NonNull
    public T getDataOrThrow() {
        if (this instanceof Success) {
            return ((Success<T>) this).getData();
        }
        throw new IllegalStateException("UiState is not in Success state");
    }

    @NonNull
    public T getDataOrDefault(@NonNull T defaultValue) {
        if (this instanceof Success) {
            return ((Success<T>) this).getData();
        }
        return defaultValue;
    }

    @NonNull
    public String getErrorMessageOrDefault(@NonNull String defaultMessage) {
        if (this instanceof Error) {
            String msg = ((Error<T>) this).getMessage();
            return msg != null ? msg : defaultMessage;
        }
        return defaultMessage;
    }
}
