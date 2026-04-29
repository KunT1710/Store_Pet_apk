package com.example.android.core.network;

import androidx.annotation.NonNull;

/**
 * Generic API callback interface for handling network responses
 * @param <T> Response data type
 */
public interface ApiCallback<T> {

    /**
     * Called when API call is successful
     * @param data Response data
     */
    void onSuccess(@NonNull T data);

    /**
     * Called when API call fails
     * @param message Error message
     * @param code Error code
     */
    void onError(@NonNull String message, int code);

    /**
     * Called when API call starts (optional - for showing loading)
     */
    default void onLoading() {
        // Default implementation does nothing
    }

    /**
     * Called when API call completes (success or error)
     */
    default void onComplete() {
        // Default implementation does nothing
    }
}
