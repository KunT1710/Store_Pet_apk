package com.example.android.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.android.databinding.WidgetQuantityStepperBinding;

public class QuantityStepperView extends androidx.constraintlayout.widget.ConstraintLayout {

    private WidgetQuantityStepperBinding binding;
    private OnQuantityChangeListener listener;
    private int quantity = 1;
    private int minQuantity = 1;
    private int maxQuantity = 99;

    public interface OnQuantityChangeListener {
        void onQuantityChanged(int quantity);
    }

    public QuantityStepperView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public QuantityStepperView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public QuantityStepperView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        binding = WidgetQuantityStepperBinding.inflate(LayoutInflater.from(context), this, true);

        binding.btnMinus.setOnClickListener(v -> decrement());
        binding.btnPlus.setOnClickListener(v -> increment());

        updateUI();
    }

    public void setQuantity(int quantity) {
        this.quantity = Math.max(minQuantity, Math.min(maxQuantity, quantity));
        updateUI();
    }

    public int getQuantity() {
        return quantity;
    }

    public void setMinQuantity(int min) {
        this.minQuantity = min;
        if (quantity < minQuantity) {
            quantity = minQuantity;
            updateUI();
        }
    }

    public void setMaxQuantity(int max) {
        this.maxQuantity = max;
        if (quantity > maxQuantity) {
            quantity = maxQuantity;
            updateUI();
        }
    }

    public void setOnQuantityChangeListener(OnQuantityChangeListener listener) {
        this.listener = listener;
    }

    private void increment() {
        if (quantity < maxQuantity) {
            quantity++;
            updateUI();
            notifyChange();
        }
    }

    private void decrement() {
        if (quantity > minQuantity) {
            quantity--;
            updateUI();
            notifyChange();
        }
    }

    private void updateUI() {
        binding.tvQuantity.setText(String.valueOf(quantity));
        binding.btnMinus.setEnabled(quantity > minQuantity);
        binding.btnPlus.setEnabled(quantity < maxQuantity);

        binding.btnMinus.setAlpha(quantity > minQuantity ? 1.0f : 0.5f);
        binding.btnPlus.setAlpha(quantity < maxQuantity ? 1.0f : 0.5f);
    }

    private void notifyChange() {
        if (listener != null) {
            listener.onQuantityChanged(quantity);
        }
    }
}
