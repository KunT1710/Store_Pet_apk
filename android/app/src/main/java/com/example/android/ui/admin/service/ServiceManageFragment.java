package com.example.android.ui.admin.service;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.databinding.FragmentServiceManageBinding;

public class ServiceManageFragment extends Fragment {

    private FragmentServiceManageBinding binding;
    private ServiceManageViewModel viewModel;
    private ServiceManageAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentServiceManageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ServiceManageViewModel.class);

        setupRecyclerView();
        setupFab();
        observeViewModel();
        loadData();
    }

    private void setupRecyclerView() {
        adapter = new ServiceManageAdapter(service -> {
            // Navigate to service edit
        });
        binding.rvServices.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvServices.setAdapter(adapter);
    }

    private void setupFab() {
        binding.fabAdd.setOnClickListener(v -> {
            // Navigate to create service
        });
    }

    private void observeViewModel() {
        viewModel.getServices().observe(getViewLifecycleOwner(), services -> {
            adapter.submitList(services);
            updateEmptyState(services == null || services.isEmpty());
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.layoutLoading.getRoot().setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        viewModel.getStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats != null) {
                binding.tvTotalServices.setText(String.valueOf(stats.total));
            }
        });
    }

    private void loadData() {
        viewModel.loadServices();
    }

    private void updateEmptyState(boolean isEmpty) {
        binding.layoutEmpty.getRoot().setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.rvServices.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
