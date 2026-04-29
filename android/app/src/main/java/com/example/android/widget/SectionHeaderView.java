package com.example.android.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.android.databinding.WidgetSectionHeaderBinding;

public class SectionHeaderView extends androidx.constraintlayout.widget.ConstraintLayout {

    private WidgetSectionHeaderBinding binding;

    public SectionHeaderView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public SectionHeaderView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public SectionHeaderView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        binding = WidgetSectionHeaderBinding.inflate(LayoutInflater.from(context), this, true);
    }

    public void setTitle(String title) {
        binding.tvTitle.setText(title);
    }

    public void setSubtitle(String subtitle) {
        if (subtitle != null && !subtitle.isEmpty()) {
            binding.tvSubtitle.setText(subtitle);
            binding.tvSubtitle.setVisibility(VISIBLE);
        } else {
            binding.tvSubtitle.setVisibility(GONE);
        }
    }

    public void setActionText(String actionText) {
        if (actionText != null && !actionText.isEmpty()) {
            binding.tvAction.setText(actionText);
            binding.tvAction.setVisibility(VISIBLE);
        } else {
            binding.tvAction.setVisibility(GONE);
        }
    }

    public void setOnActionClickListener(OnClickListener listener) {
        binding.tvAction.setOnClickListener(listener);
    }

    public void showDivider(boolean show) {
        binding.viewDivider.setVisibility(show ? VISIBLE : GONE);
    }
}
