package com.example.android.core.utils;

import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.TextView;
import android.widget.Toast;

import com.example.android.R;

/**
 * Utility class for showing various types of dialogs
 */
public class DialogUtils {

    private static ProgressDialog progressDialog;

    /**
     * Show loading dialog
     */
    public static void showLoading(Context context) {
        showLoading(context, "Vui lòng chờ...");
    }

    /**
     * Show loading dialog with custom message
     */
    public static void showLoading(Context context, String message) {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
        progressDialog = ProgressDialog.show(context, "", message, true);
        progressDialog.setCancelable(false);
    }

    /**
     * Hide loading dialog
     */
    public static void hideLoading() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
            progressDialog = null;
        }
    }

    /**
     * Show toast message
     */
    public static void showToast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    /**
     * Show long toast message
     */
    public static void showLongToast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
    }

    /**
     * Show toast at bottom
     */
    public static void showToastAtBottom(Context context, String message) {
        Toast toast = Toast.makeText(context, message, Toast.LENGTH_SHORT);
        toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 100);
        toast.show();
    }

    /**
     * Show alert dialog
     */
    public static void showAlert(Context context, String title, String message) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    /**
     * Show alert dialog with callback
     */
    public static void showAlert(Context context, String title, String message, Runnable onDismiss) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", (dialog, which) -> {
                    if (onDismiss != null) onDismiss.run();
                })
                .show();
    }

    /**
     * Show confirm dialog
     */
    public static void showConfirm(Context context, String title, String message,
                                   Runnable onConfirm) {
        showConfirm(context, title, message, "Đồng ý", "Hủy", onConfirm, null);
    }

    /**
     * Show confirm dialog with custom buttons
     */
    public static void showConfirm(Context context, String title, String message,
                                   String positiveText, String negativeText,
                                   Runnable onConfirm, Runnable onCancel) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(positiveText, (dialog, which) -> {
                    if (onConfirm != null) onConfirm.run();
                })
                .setNegativeButton(negativeText, (dialog, which) -> {
                    if (onCancel != null) onCancel.run();
                })
                .setCancelable(false)
                .show();
    }

    /**
     * Show error dialog
     */
    public static void showError(Context context, String message) {
        showAlert(context, "Lỗi", message);
    }

    /**
     * Show error dialog with callback
     */
    public static void showError(Context context, String message, Runnable onDismiss) {
        showAlert(context, "Lỗi", message, onDismiss);
    }

    /**
     * Show success dialog
     */
    public static void showSuccess(Context context, String message) {
        showAlert(context, "Thành công", message);
    }

    /**
     * Show success dialog with callback
     */
    public static void showSuccess(Context context, String message, Runnable onDismiss) {
        showAlert(context, "Thành công", message, onDismiss);
    }

    /**
     * Show warning dialog
     */
    public static void showWarning(Context context, String message) {
        new AlertDialog.Builder(context)
                .setTitle("Cảnh báo")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    /**
     * Show info dialog
     */
    public static void showInfo(Context context, String message) {
        new AlertDialog.Builder(context)
                .setTitle("Thông tin")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    /**
     * Show options dialog (single choice)
     */
    public static void showOptions(Context context, String title, String[] options,
                                   int selectedIndex, OnOptionSelectedListener listener) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setSingleChoiceItems(options, selectedIndex, (dialog, which) -> {
                    if (listener != null) {
                        listener.onOptionSelected(which, options[which]);
                    }
                    dialog.dismiss();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    /**
     * Show options dialog (multiple choice)
     */
    public static void showMultiOptions(Context context, String title, String[] options,
                                       boolean[] checkedItems, OnOptionsSelectedListener listener) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMultiChoiceItems(options, checkedItems, null)
                .setPositiveButton("Đồng ý", (dialog, which) -> {
                    if (listener != null) {
                        listener.onOptionsSelected(checkedItems);
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    /**
     * Show custom dialog
     */
    public static Dialog showCustomDialog(Context context, int layoutResId) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(layoutResId);
        dialog.setCancelable(true);
        dialog.show();
        return dialog;
    }

    /**
     * Show custom dialog without title
     */
    public static Dialog showCustomDialogNoTitle(Context context, int layoutResId) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(layoutResId);
        dialog.setCancelable(true);
        dialog.show();
        return dialog;
    }

    /**
     * Dismiss dialog safely
     */
    public static void dismissDialog(Dialog dialog) {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }

    /**
     * Check if dialog is showing
     */
    public static boolean isDialogShowing(Dialog dialog) {
        return dialog != null && dialog.isShowing();
    }

    // ============ Callbacks ============

    public interface OnOptionSelectedListener {
        void onOptionSelected(int index, String option);
    }

    public interface OnOptionsSelectedListener {
        void onOptionsSelected(boolean[] checkedItems);
    }
}
