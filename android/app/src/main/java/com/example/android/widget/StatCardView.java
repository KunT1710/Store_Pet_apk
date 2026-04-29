package com.example.android.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.android.databinding.WidgetStatCardBinding;

public class StatCardView extends androidx.constraintlayout.widget.ConstraintLayout {

    private WidgetStatCardBinding binding;

    public StatCardView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public StatCardView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public StatCardView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        binding = WidgetStatCardBinding.inflate(LayoutInflater.from(context), this, true);
    }

    public void setLabel(String label) {
        binding.tvLabel.setText(label);
    }

    public void setValue(String value) {
        binding.tvValue.setText(value);
    }

    public void setChange(String change) {
        binding.tvChange.setText(change);
        binding.tvChange.setVisibility(change != null && !change.isEmpty() ? VISIBLE : GONE);
    }

    public void setChangeIcon(int iconRes) {
        binding.ivChangeIcon.setImageResource(iconRes);
    }

    public void setIndicatorColor(int color) {
        binding.viewIndicator.setBackgroundColor(color);
    }

    public void setValueColor(int color) {
        binding.tvValue.setTextColor(color);
    }

    public void setIcon(int iconRes) {
        binding.ivIcon.setImageResource(iconRes);
        binding.ivIcon.setVisibility(VISIBLE);
    }
}
