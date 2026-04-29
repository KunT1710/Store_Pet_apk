package com.example.android.ui.common.dialog;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.android.R;

/**
 * Reusable confirmation dialog fragment
 * Usage:
 *   ConfirmDialogFragment.newInstance("Title", "Message")
 *       .setOnConfirmListener(() -> { ... })
 *       .show(getSupportFragmentManager(), "confirm");
 */
public class ConfirmDialogFragment extends DialogFragment {

    private static final String ARG_TITLE = "title";
    private static final String ARG_MESSAGE = "message";
    private static final String ARG_CONFIRM_TEXT = "confirm_text";
    private static final String ARG_CANCEL_TEXT = "cancel_text";
    private static final String ARG_IS_DESTRUCTIVE = "is_destructive";

    private OnConfirmListener confirmListener;
    private OnCancelListener cancelListener;

    public interface OnConfirmListener {
        void onConfirm();
    }

    public interface OnCancelListener {
        void onCancel();
    }

    public static ConfirmDialogFragment newInstance(String title, String message) {
        return newInstance(title, message, null, null, false);
    }

    public static ConfirmDialogFragment newInstance(String title, String message, boolean isDestructive) {
        return newInstance(title, message, null, null, isDestructive);
    }

    public static ConfirmDialogFragment newInstance(String title, String message, 
                                                    String confirmText, String cancelText) {
        return newInstance(title, message, confirmText, cancelText, false);
    }

    public static ConfirmDialogFragment newInstance(String title, String message,
                                                    String confirmText, String cancelText,
                                                    boolean isDestructive) {
        ConfirmDialogFragment fragment = new ConfirmDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TITLE, title);
        args.putString(ARG_MESSAGE, message);
        args.putString(ARG_CONFIRM_TEXT, confirmText);
        args.putString(ARG_CANCEL_TEXT, cancelText);
        args.putBoolean(ARG_IS_DESTRUCTIVE, isDestructive);
        fragment.setArguments(args);
        return fragment;
    }

    public ConfirmDialogFragment setOnConfirmListener(OnConfirmListener listener) {
        this.confirmListener = listener;
        return this;
    }

    public ConfirmDialogFragment setOnCancelListener(OnCancelListener listener) {
        this.cancelListener = listener;
        return this;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Bundle args = getArguments();
        String title = args != null ? args.getString(ARG_TITLE, "") : "";
        String message = args != null ? args.getString(ARG_MESSAGE, "") : "";
        String confirmText = args != null ? args.getString(ARG_CONFIRM_TEXT) : null;
        String cancelText = args != null ? args.getString(ARG_CANCEL_TEXT) : null;
        boolean isDestructive = args != null && args.getBoolean(ARG_IS_DESTRUCTIVE, false);

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext())
                .setTitle(title)
                .setMessage(message);

        // Set confirm button
        if (confirmText != null) {
            builder.setPositiveButton(confirmText, (dialog, which) -> {
                if (confirmListener != null) {
                    confirmListener.onConfirm();
                }
            });
        } else {
            builder.setPositiveButton(R.string.confirm, (dialog, which) -> {
                if (confirmListener != null) {
                    confirmListener.onConfirm();
                }
            });
        }

        // Set cancel button
        if (cancelText != null) {
            builder.setNegativeButton(cancelText, (dialog, which) -> {
                if (cancelListener != null) {
                    cancelListener.onCancel();
                }
            });
        } else {
            builder.setNegativeButton(R.string.cancel, (dialog, which) -> {
                if (cancelListener != null) {
                    cancelListener.onCancel();
                }
            });
        }

        // Set destructive button style (red text)
        AlertDialog dialog = builder.create();
        if (isDestructive) {
            dialog.setOnShowListener(dialogInterface -> {
                dialog.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(
                        getResources().getColor(R.color.error, null));
            });
        }

        return dialog;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

    // ============ Factory methods for common dialogs ============

    public static ConfirmDialogFragment deleteConfirmation(Context context, String itemName) {
        return newInstance(
                context.getString(R.string.delete),
                context.getString(R.string.delete_confirmation_message, itemName),
                true
        );
    }

    public static ConfirmDialogFragment cancelConfirmation(Context context, String itemName) {
        return newInstance(
                context.getString(R.string.cancel),
                context.getString(R.string.cancel_confirmation_message, itemName),
                false
        );
    }

    public static ConfirmDialogFragment logoutConfirmation(Context context) {
        return newInstance(
                context.getString(R.string.logout),
                context.getString(R.string.logout_confirmation_message),
                false
        );
    }

    public static ConfirmDialogFragment unsavedChangesConfirmation(Context context) {
        return newInstance(
                context.getString(R.string.unsaved_changes),
                context.getString(R.string.unsaved_changes_message),
                false
        );
    }
}
