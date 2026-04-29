package com.example.android.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.android.databinding.WidgetEmptyStateBinding;

public class EmptyStateLayout extends androidx.constraintlayout.widget.ConstraintLayout {

    private WidgetEmptyStateBinding binding;
    private OnActionListener listener;

    public interface OnActionListener {
        void onActionClicked();
    }

    public EmptyStateLayout(@NonNull Context context) {
        super(context);
        init(context);
    }

    public EmptyStateLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public EmptyStateLayout(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        binding = WidgetEmptyStateBinding.inflate(LayoutInflater.from(context), this, true);

        binding.btnAction.setOnClickListener(v -> {
            if (listener != null) {
                listener.onActionClicked();
            }
        });
    }

    public void setIcon(int iconRes) {
        binding.ivEmpty.setImageResource(iconRes);
    }

    public void setTitle(String title) {
        binding.tvTitle.setText(title);
    }

    public void setSubtitle(String subtitle) {
        binding.tvSubtitle.setText(subtitle);
        binding.tvSubtitle.setVisibility(subtitle != null && !subtitle.isEmpty() ? View.VISIBLE : View.GONE);
    }

    public void setActionText(String text) {
        if (text != null && !text.isEmpty()) {
            binding.btnAction.setText(text);
            binding.btnAction.setVisibility(View.VISIBLE);
        } else {
            binding.btnAction.setVisibility(View.GONE);
        }
    }

    public void setActionIcon(int iconRes) {
        binding.btnAction.setIconResource(iconRes);
    }

    public void setOnActionListener(OnActionListener listener) {
        this.listener = listener;
    }

    public void hideIcon() {
        binding.ivEmpty.setVisibility(View.GONE);
    }

    public void hideAction() {
        binding.btnAction.setVisibility(View.GONE);
    }
}
