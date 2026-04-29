package com.example.android.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.android.databinding.WidgetCommonToolbarBinding;

public class CommonToolbar extends androidx.constraintlayout.widget.ConstraintLayout {

    private WidgetCommonToolbarBinding binding;
    private OnToolbarActionListener listener;

    public interface OnToolbarActionListener {
        void onBackPressed();
        void onActionPressed();
    }

    public CommonToolbar(@NonNull Context context) {
        super(context);
        init(context);
    }

    public CommonToolbar(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public CommonToolbar(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        binding = WidgetCommonToolbarBinding.inflate(LayoutInflater.from(context), this, true);

        binding.ivBack.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBackPressed();
            }
        });

        binding.ivAction.setOnClickListener(v -> {
            if (listener != null) {
                listener.onActionPressed();
            }
        });
    }

    public void setTitle(String title) {
        binding.tvTitle.setText(title);
    }

    public void showBackButton(boolean show) {
        binding.ivBack.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    public void showActionButton(boolean show) {
        binding.ivAction.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    public void setActionIcon(int iconRes) {
        binding.ivAction.setImageResource(iconRes);
    }

    public void setOnToolbarActionListener(OnToolbarActionListener listener) {
        this.listener = listener;
    }

    public View getBackButton() {
        return binding.ivBack;
    }

    public View getActionButton() {
        return binding.ivAction;
    }
}
