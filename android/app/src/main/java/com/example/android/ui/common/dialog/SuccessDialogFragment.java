package com.example.android.ui.common.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.android.R;

/**
 * Success dialog fragment with animated checkmark icon
 * Usage:
 *   SuccessDialogFragment.newInstance("Thành công!", "Đơn hàng đã được tạo")
 *       .setOnDismissListener(() -> { ... })
 *       .show(getSupportFragmentManager(), "success");
 */
public class SuccessDialogFragment extends DialogFragment {

    private static final String ARG_TITLE = "title";
    private static final String ARG_MESSAGE = "message";
    private static final String ARG_BUTTON_TEXT = "button_text";
    private static final String ARG_SHOW_ANIMATION = "show_animation";

    private OnDismissListener dismissListener;

    public interface OnDismissListener {
        void onDismiss();
    }

    public static SuccessDialogFragment newInstance(String title, String message) {
        return newInstance(title, message, null, true);
    }

    public static SuccessDialogFragment newInstance(String title, String message, String buttonText) {
        return newInstance(title, message, buttonText, true);
    }

    public static SuccessDialogFragment newInstance(String title, String message, 
                                                    String buttonText, boolean showAnimation) {
        SuccessDialogFragment fragment = new SuccessDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TITLE, title);
        args.putString(ARG_MESSAGE, message);
        args.putString(ARG_BUTTON_TEXT, buttonText);
        args.putBoolean(ARG_SHOW_ANIMATION, showAnimation);
        fragment.setArguments(args);
        return fragment;
    }

    public SuccessDialogFragment setOnDismissListener(OnDismissListener listener) {
        this.dismissListener = listener;
        return this;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, 
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_success, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = getArguments();
        String title = args != null ? args.getString(ARG_TITLE, "Thành công!") : "Thành công!";
        String message = args != null ? args.getString(ARG_MESSAGE, "") : "";
        String buttonText = args != null ? args.getString(ARG_BUTTON_TEXT) : null;
        boolean showAnimation = args != null && args.getBoolean(ARG_SHOW_ANIMATION, true);

        // Bind views
        TextView tvTitle = view.findViewById(R.id.tv_title);
        TextView tvMessage = view.findViewById(R.id.tv_message);
        View btnOk = view.findViewById(R.id.btn_ok);
        View ivCheckmark = view.findViewById(R.id.iv_checkmark);
        View successCircle = view.findViewById(R.id.success_circle);

        // Set text
        tvTitle.setText(title);
        tvMessage.setText(message);

        if (buttonText != null) {
            ((TextView) btnOk.findViewById(R.id.tv_button_text)).setText(buttonText);
        }

        // Play animation
        if (showAnimation && successCircle != null) {
            Animation scaleAnimation = AnimationUtils.loadAnimation(requireContext(), 
                    android.R.anim.fade_in);
            scaleAnimation.setDuration(300);
            successCircle.startAnimation(scaleAnimation);

            if (ivCheckmark != null) {
                Animation checkAnimation = AnimationUtils.loadAnimation(requireContext(), 
                        android.R.anim.fade_in);
                checkAnimation.setStartOffset(200);
                checkAnimation.setDuration(400);
                ivCheckmark.startAnimation(checkAnimation);
            }
        }

        // Button click
        btnOk.setOnClickListener(v -> {
            if (dismissListener != null) {
                dismissListener.onDismiss();
            }
            dismiss();
        });

        // Cancel on outside click
        if (getDialog() != null) {
            getDialog().setCanceledOnTouchOutside(true);
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

    // ============ Factory methods for common scenarios ============

    public static SuccessDialogFragment orderCreated(Context context) {
        return newInstance(
                context.getString(R.string.order_created_title),
                context.getString(R.string.order_created_message)
        );
    }

    public static SuccessDialogFragment appointmentCreated(Context context) {
        return newInstance(
                context.getString(R.string.appointment_created_title),
                context.getString(R.string.appointment_created_message)
        );
    }

    public static SuccessDialogFragment paymentSuccess(Context context) {
        return newInstance(
                context.getString(R.string.payment_success_title),
                context.getString(R.string.payment_success_message)
        );
    }

    public static SuccessDialogFragment saved(Context context) {
        return newInstance(
                context.getString(R.string.saved_title),
                context.getString(R.string.saved_message)
        );
    }

    public static SuccessDialogFragment deleted(Context context) {
        return newInstance(
                context.getString(R.string.deleted_title),
                context.getString(R.string.deleted_message)
        );
    }
}
