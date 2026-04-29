package com.example.android.ui.admin.order;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.data.model.order.Order;
import com.example.android.databinding.FragmentOrderManageBinding;
import com.example.android.databinding.LayoutStatCardBinding;
import com.example.android.ui.admin.order.OrderManageViewModel;
import com.example.android.R;

import java.util.List;
import java.util.Map;

public class OrderManageFragment extends Fragment {

    private FragmentOrderManageBinding binding;
    private OrderManageViewModel viewModel;
    private OrderManageAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOrderManageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(OrderManageViewModel.class);

        setupRecyclerView();
        setupTabs();
        setupSearch();
        setupStats();
        observeViewModel();
        loadData();
    }

    private void setupRecyclerView() {
        adapter = new OrderManageAdapter(order -> {
            // Navigate to detail
        });
        binding.rvOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvOrders.setAdapter(adapter);
    }

    private void setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(new com.google.android.material.tabs.TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(com.google.android.material.tabs.TabLayout.Tab tab) {
                String filter;
                switch (tab.getPosition()) {
                    case 1:
                        filter = "pending";
                        break;
                    case 2:
                        filter = "completed";
                        break;
                    default:
                        filter = null;
                        break;
                }
                viewModel.setFilter(filter);
            }

            @Override
            public void onTabUnselected(com.google.android.material.tabs.TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(com.google.android.material.tabs.TabLayout.Tab tab) {}
        });
    }

    private void setupSearch() {
        // etSearch không tồn tại trong fragment_order_manage.xml, nếu bạn muốn dùng search cần thêm vào XML
        // Tạm thời comment hoặc xóa nếu không dùng
        /*
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            ...
        });
        */
    }

    private void setupStats() {
        // Với ViewBinding, dùng trực tiếp thông qua ID của include
        LayoutStatCardBinding pendingBinding = LayoutStatCardBinding.bind(binding.statPending.getRoot());
        pendingBinding.tvLabel.setText(R.string.pending);
        
        LayoutStatCardBinding completedBinding = LayoutStatCardBinding.bind(binding.statCompleted.getRoot());
        completedBinding.tvLabel.setText(R.string.order_completed);
    }

    private void observeViewModel() {
        viewModel.getOrders().observe(getViewLifecycleOwner(), orders -> {
            adapter.submitList(orders);
            updateEmptyState(orders == null || orders.isEmpty());
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.layoutLoading.getRoot().setVisibility(isLoading != null && isLoading ? View.VISIBLE : View.GONE);
        });

        viewModel.getStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats != null) {
                LayoutStatCardBinding pendingBinding = LayoutStatCardBinding.bind(binding.statPending.getRoot());
                pendingBinding.tvValue.setText(String.valueOf(stats.pending));

                LayoutStatCardBinding completedBinding = LayoutStatCardBinding.bind(binding.statCompleted.getRoot());
                completedBinding.tvValue.setText(String.valueOf(stats.completed));
            }
        });
    }

    private void loadData() {
        viewModel.loadOrders();
    }

    private void updateEmptyState(boolean isEmpty) {
        binding.layoutEmpty.getRoot().setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.rvOrders.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
