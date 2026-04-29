package com.example.android.base;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewbinding.ViewBinding;

public abstract class BaseFragment<VB extends ViewBinding> extends Fragment {

    protected VB binding;

    protected abstract VB createBinding(LayoutInflater inflater, ViewGroup container);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = createBinding(inflater, container);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupViews();
        observeData();
    }

    protected abstract void setupViews();

    protected abstract void observeData();

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    protected void showLoading() {
        // Override in child classes
    }

    protected void hideLoading() {
        // Override in child classes
    }

    protected void showError(String message) {
        // Override in child classes
    }

    protected void showEmpty() {
        // Override in child classes
    }
}
