package com.example.android.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.android.databinding.WidgetStatusChipBinding;

public class StatusChipView extends androidx.constraintlayout.widget.ConstraintLayout {

    private WidgetStatusChipBinding binding;

    public StatusChipView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public StatusChipView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public StatusChipView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        binding = WidgetStatusChipBinding.inflate(LayoutInflater.from(context), this, true);
    }

    public void setStatus(Status status) {
        switch (status) {
            case PENDING:
                setStatus("Chờ xử lý", com.example.android.R.drawable.bg_badge_warning, com.example.android.R.color.warning);
                break;
            case CONFIRMED:
                setStatus("Đã xác nhận", com.example.android.R.drawable.bg_status_confirmed, com.example.android.R.color.info);
                break;
            case IN_PROGRESS:
                setStatus("Đang thực hiện", com.example.android.R.drawable.bg_status_inprogress, com.example.android.R.color.secondary);
                break;
            case COMPLETED:
                setStatus("Hoàn thành", com.example.android.R.drawable.bg_badge_success, com.example.android.R.color.success);
                break;
            case CANCELLED:
                setStatus("Đã hủy", com.example.android.R.drawable.bg_status_cancelled, com.example.android.R.color.error);
                break;
        }
    }

    public void setStatus(String text, int bgRes, int textColorRes) {
        binding.tvStatus.setText(text);
        binding.tvStatus.setBackgroundResource(bgRes);
        binding.tvStatus.setTextColor(getContext().getColor(textColorRes));
    }

    public void setText(String text) {
        binding.tvStatus.setText(text);
    }

    public void setTextColor(int colorRes) {
        binding.tvStatus.setTextColor(getContext().getColor(colorRes));
    }

    public void setBackground(int bgRes) {
        binding.tvStatus.setBackgroundResource(bgRes);
    }

    public enum Status {
        PENDING, CONFIRMED, IN_PROGRESS, COMPLETED, CANCELLED
    }
}
