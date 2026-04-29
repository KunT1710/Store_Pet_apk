package com.example.android.core.ui;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Sealed class representing one-time UI events for MVVM architecture
 * Use this for navigation, toasts, dialogs, and other single-use events
 * Unlike UiState, UiEvents should only be consumed once
 */
public abstract class UiEvent {

    private UiEvent() {}

    // ============ Navigation Events ============

    /**
     * Navigate to a screen
     */
    public static final class Navigate extends UiEvent {

        @NonNull
        private final String destination;
        @Nullable
        private final Bundle args;

        public Navigate(@NonNull String destination) {
            this(destination, null);
        }

        public Navigate(@NonNull String destination, @Nullable Bundle args) {
            this.destination = destination;
            this.args = args;
        }

        @NonNull
        public String getDestination() {
            return destination;
        }

        @Nullable
        public Bundle getArgs() {
            return args;
        }
    }

    /**
     * Navigate back
     */
    public static final class NavigateBack extends UiEvent {

        private final boolean withResult;
        @Nullable
        private final Bundle result;

        public NavigateBack() {
            this(false, null);
        }

        public NavigateBack(boolean withResult, @Nullable Bundle result) {
            this.withResult = withResult;
            this.result = result;
        }

        public boolean shouldReturnResult() {
            return withResult;
        }

        @Nullable
        public Bundle getResult() {
            return result;
        }
    }

    /**
     * Navigate to login (requires authentication)
     */
    public static final class NavigateToLogin extends UiEvent {

        private final boolean clearBackStack;

        public NavigateToLogin() {
            this(false);
        }

        public NavigateToLogin(boolean clearBackStack) {
            this.clearBackStack = clearBackStack;
        }

        public boolean shouldClearBackStack() {
            return clearBackStack;
        }
    }

    // ============ Toast/Snackbar Events ============

    /**
     * Show a toast message
     */
    public static final class ShowToast extends UiEvent {

        @NonNull
        private final String message;
        private final int duration;

        public ShowToast(@NonNull String message) {
            this(message, android.widget.Toast.LENGTH_SHORT);
        }

        public ShowToast(@NonNull String message, int duration) {
            this.message = message;
            this.duration = duration;
        }

        @NonNull
        public String getMessage() {
            return message;
        }

        public int getDuration() {
            return duration;
        }
    }

    /**
     * Show error toast
     */
    public static final class ShowError extends UiEvent {

        @NonNull
        private final String message;
        private final boolean isNetworkError;

        public ShowError(@NonNull String message) {
            this(message, false);
        }

        public ShowError(@NonNull String message, boolean isNetworkError) {
            this.message = message;
            this.isNetworkError = isNetworkError;
        }

        @NonNull
        public String getMessage() {
            return message;
        }

        public boolean isNetworkError() {
            return isNetworkError;
        }
    }

    /**
     * Show success message
     */
    public static final class ShowSuccess extends UiEvent {

        @NonNull
        private final String message;

        public ShowSuccess(@NonNull String message) {
            this.message = message;
        }

        @NonNull
        public String getMessage() {
            return message;
        }
    }

    /**
     * Show snackbar message
     */
    public static final class ShowSnackbar extends UiEvent {

        @NonNull
        private final String message;
        @Nullable
        private final String actionText;
        @Nullable
        private final Runnable actionRunnable;

        public ShowSnackbar(@NonNull String message) {
            this(message, null, null);
        }

        public ShowSnackbar(@NonNull String message, @Nullable String actionText, @Nullable Runnable action) {
            this.message = message;
            this.actionText = actionText;
            this.actionRunnable = action;
        }

        @NonNull
        public String getMessage() {
            return message;
        }

        @Nullable
        public String getActionText() {
            return actionText;
        }

        @Nullable
        public Runnable getActionRunnable() {
            return actionRunnable;
        }
    }

    // ============ Dialog Events ============

    /**
     * Show confirm dialog
     */
    public static final class ShowConfirmDialog extends UiEvent {

        @NonNull
        private final String title;
        @NonNull
        private final String message;
        @Nullable
        private final String confirmText;
        @Nullable
        private final String cancelText;
        @Nullable
        private final Runnable onConfirm;
        @Nullable
        private final Runnable onCancel;

        public ShowConfirmDialog(@NonNull String title, @NonNull String message) {
            this(title, message, null, null, null, null);
        }

        public ShowConfirmDialog(
                @NonNull String title,
                @NonNull String message,
                @Nullable String confirmText,
                @Nullable String cancelText,
                @Nullable Runnable onConfirm,
                @Nullable Runnable onCancel) {
            this.title = title;
            this.message = message;
            this.confirmText = confirmText;
            this.cancelText = cancelText;
            this.onConfirm = onConfirm;
            this.onCancel = onCancel;
        }

        @NonNull
        public String getTitle() {
            return title;
        }

        @NonNull
        public String getMessage() {
            return message;
        }

        @Nullable
        public String getConfirmText() {
            return confirmText;
        }

        @Nullable
        public String getCancelText() {
            return cancelText;
        }

        @Nullable
        public Runnable getOnConfirm() {
            return onConfirm;
        }

        @Nullable
        public Runnable getOnCancel() {
            return onCancel;
        }
    }

    /**
     * Show loading dialog
     */
    public static final class ShowLoadingDialog extends UiEvent {

        @Nullable
        private final String message;

        public ShowLoadingDialog() {
            this(null);
        }

        public ShowLoadingDialog(@Nullable String message) {
            this.message = message;
        }

        @Nullable
        public String getMessage() {
            return message;
        }
    }

    /**
     * Hide loading dialog
     */
    public static final class HideLoadingDialog extends UiEvent {
    }

    // ============ Other Events ============

    /**
     * Show keyboard
     */
    public static final class ShowKeyboard extends UiEvent {

        private final boolean show;
        @Nullable
        private final android.view.View focusView;

        public ShowKeyboard() {
            this(true, null);
        }

        public ShowKeyboard(boolean show, @Nullable android.view.View focusView) {
            this.show = show;
            this.focusView = focusView;
        }

        public boolean shouldShow() {
            return show;
        }

        @Nullable
        public android.view.View getFocusView() {
            return focusView;
        }
    }

    /**
     * Hide keyboard
     */
    public static final class HideKeyboard extends UiEvent {
    }

    /**
     * Clear form fields
     */
    public static final class ClearForm extends UiEvent {
    }

    /**
     * Refresh current screen
     */
    public static final class Refresh extends UiEvent {
    }

    /**
     * Scroll to position (e.g., in RecyclerView)
     */
    public static final class ScrollTo extends UiEvent {

        private final int position;
        private final boolean smooth;

        public ScrollTo(int position) {
            this(position, true);
        }

        public ScrollTo(int position, boolean smooth) {
            this.position = position;
            this.smooth = smooth;
        }

        public int getPosition() {
            return position;
        }

        public boolean isSmooth() {
            return smooth;
        }
    }

    /**
     * Share content
     */
    public static final class Share extends UiEvent {

        @NonNull
        private final String title;
        @NonNull
        private final String content;

        public Share(@NonNull String title, @NonNull String content) {
            this.title = title;
            this.content = content;
        }

        @NonNull
        public String getTitle() {
            return title;
        }

        @NonNull
        public String getContent() {
            return content;
        }
    }

    /**
     * Open URL
     */
    public static final class OpenUrl extends UiEvent {

        @NonNull
        private final String url;
        private final boolean external;

        public OpenUrl(@NonNull String url) {
            this(url, true);
        }

        public OpenUrl(@NonNull String url, boolean external) {
            this.url = url;
            this.external = external;
        }

        @NonNull
        public String getUrl() {
            return url;
        }

        public boolean shouldOpenExternal() {
            return external;
        }
    }

    /**
     * Custom event with data
     */
    public static final class Custom<T> extends UiEvent {

        @NonNull
        private final String key;
        @NonNull
        private final T data;

        public Custom(@NonNull String key, @NonNull T data) {
            this.key = key;
            this.data = data;
        }

        @NonNull
        public String getKey() {
            return key;
        }

        @NonNull
        public T getData() {
            return data;
        }
    }

    // ============ Factory Methods ============

    public static Navigate navigateTo(@NonNull String destination) {
        return new Navigate(destination);
    }

    public static Navigate navigateTo(@NonNull String destination, @Nullable Bundle args) {
        return new Navigate(destination, args);
    }

    public static NavigateBack navigateBack() {
        return new NavigateBack();
    }

    public static NavigateToLogin navigateToLogin() {
        return new NavigateToLogin();
    }

    public static ShowToast showToast(@NonNull String message) {
        return new ShowToast(message);
    }

    public static ShowError showError(@NonNull String message) {
        return new ShowError(message);
    }

    public static ShowSuccess showSuccess(@NonNull String message) {
        return new ShowSuccess(message);
    }

    public static ShowSnackbar showSnackbar(@NonNull String message) {
        return new ShowSnackbar(message);
    }

    public static ShowConfirmDialog showConfirmDialog(@NonNull String title, @NonNull String message) {
        return new ShowConfirmDialog(title, message);
    }

    public static ShowLoadingDialog showLoading() {
        return new ShowLoadingDialog();
    }

    public static HideLoadingDialog hideLoading() {
        return new HideLoadingDialog();
    }

    public static ShowKeyboard showKeyboard() {
        return new ShowKeyboard();
    }

    public static HideKeyboard hideKeyboard() {
        return new HideKeyboard();
    }

    public static Refresh refresh() {
        return new Refresh();
    }
}
