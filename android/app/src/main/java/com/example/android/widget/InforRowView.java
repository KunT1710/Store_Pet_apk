package com.example.android.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.android.databinding.WidgetInforRowBinding;

public class InforRowView extends androidx.constraintlayout.widget.ConstraintLayout {

    private WidgetInforRowBinding binding;

    public InforRowView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public InforRowView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public InforRowView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        binding = WidgetInforRowBinding.inflate(LayoutInflater.from(context), this, true);
    }

    public void setLabel(String label) {
        binding.tvLabel.setText(label);
    }

    public void setValue(String value) {
        binding.tvValue.setText(value);
    }

    public void setIcon(int iconRes) {
        binding.ivIcon.setImageResource(iconRes);
        binding.ivIcon.setVisibility(VISIBLE);
    }

    public void hideIcon() {
        binding.ivIcon.setVisibility(GONE);
    }

    public void setOnClickListener(OnClickListener listener) {
        binding.getRoot().setOnClickListener(listener);
        binding.ivArrow.setVisibility(VISIBLE);
    }

    public void setValueColor(int color) {
        binding.tvValue.setTextColor(color);
    }
}
