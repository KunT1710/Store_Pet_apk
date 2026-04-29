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

public class EmptyStateView extends FrameLayout {

    private TextView tvTitle;
    private TextView tvSubtitle;
    private View btnAction;

    public EmptyStateView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public EmptyStateView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public EmptyStateView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.layout_state_empty, this, true);
        tvTitle = findViewById(R.id.tvTitle);
        tvSubtitle = findViewById(R.id.tvSubtitle);
        btnAction = findViewById(R.id.btnAction);
    }

    public void setTitle(String title) {
        tvTitle.setText(title);
    }

    public void setSubtitle(String subtitle) {
        tvSubtitle.setText(subtitle);
    }

    public void setAction(String text, OnClickListener listener) {
        btnAction.setVisibility(View.VISIBLE);
        ((TextView) btnAction).setText(text);
        btnAction.setOnClickListener(listener);
    }

    public void hideAction() {
        btnAction.setVisibility(View.GONE);
    }
}
