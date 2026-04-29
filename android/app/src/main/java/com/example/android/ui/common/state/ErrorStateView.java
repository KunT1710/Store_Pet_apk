package com.example.android.ui.common.state;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.android.R;

public class ErrorStateView extends FrameLayout {

    private TextView tvMessage;
    private View btnRetry;

    public ErrorStateView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public ErrorStateView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public ErrorStateView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.layout_state_error, this, true);
        tvMessage = findViewById(R.id.tvMessage);
        btnRetry = findViewById(R.id.btnRetry);
    }

    public void setMessage(String message) {
        tvMessage.setText(message);
    }

    public void setRetryListener(OnClickListener listener) {
        btnRetry.setOnClickListener(listener);
    }
}
