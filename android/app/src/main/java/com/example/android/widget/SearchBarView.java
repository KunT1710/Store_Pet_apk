package com.example.android.widget;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.android.databinding.WidgetSearchBarBinding;

public class SearchBarView extends androidx.constraintlayout.widget.ConstraintLayout {

    private WidgetSearchBarBinding binding;
    private OnSearchListener listener;

    public interface OnSearchListener {
        void onSearch(String query);
        void onClear();
    }

    public SearchBarView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public SearchBarView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public SearchBarView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        binding = WidgetSearchBarBinding.inflate(LayoutInflater.from(context), this, true);

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.ivClear.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                if (listener != null) {
                    listener.onSearch(s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.ivClear.setOnClickListener(v -> {
            binding.etSearch.setText("");
            if (listener != null) {
                listener.onClear();
            }
        });
    }

    public void setHint(String hint) {
        binding.etSearch.setHint(hint);
    }

    public void setListener(OnSearchListener listener) {
        this.listener = listener;
    }

    public String getText() {
        return binding.etSearch.getText().toString();
    }

    public void setText(String text) {
        binding.etSearch.setText(text);
        binding.etSearch.setSelection(text.length());
    }

    public void clear() {
        binding.etSearch.setText("");
    }
}
