package com.example.android.ui.customer.pet.order.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.R;
import com.example.android.core.utils.CurrencyFormatter;
import com.example.android.data.model.order.Order;
import com.example.android.databinding.FragmentOrderDetailBinding;

/**
 * Order Detail Fragment - Customer app
 */
public class OrderDetailFragment extends Fragment {

    private FragmentOrderDetailBinding binding;
    private OrderDetailViewModel viewModel;
    private OrderItemAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                            @Nullable Bundle savedInstanceState) {
        binding = FragmentOrderDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(OrderDetailViewModel.class);

        setupToolbar();
        setupRecyclerView();
        observeViewModel();
        loadData();
    }

    private void setupToolbar() {
        if (binding.toolbar != null && binding.toolbar.tvTitle != null) {
            binding.toolbar.tvTitle.setText("Chi tiết đơn hàng");
            binding.toolbar.ivBack.setOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
        }
    }

    private void setupRecyclerView() {
        adapter = new OrderItemAdapter();
        binding.rvItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvItems.setAdapter(adapter);
    }

    private void observeViewModel() {
        viewModel.getOrderState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            if (state.isLoading()) {
                binding.layoutLoading.getRoot().setVisibility(View.VISIBLE);
            } else if (state.isSuccess()) {
                binding.layoutLoading.getRoot().setVisibility(View.GONE);
                Order order = state.getDataOrNull();
                if (order != null) {
                    displayOrder(order);
                }
            } else if (state.isError()) {
                binding.layoutLoading.getRoot().setVisibility(View.GONE);
                // Handle error
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (binding.layoutLoading != null) {
                binding.layoutLoading.getRoot().setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void displayOrder(Order order) {
        binding.tvOrderId.setText("#" + order.getId());
        binding.tvDate.setText(order.getCreatedAt());
        binding.tvStatus.setText(order.getStatusDisplayName());
        
        binding.tvSubtotal.setText(CurrencyFormatter.format(order.getSubtotal()));
        binding.tvDiscount.setText("-" + CurrencyFormatter.format(order.getDiscountAmount()));
        binding.tvTotal.setText(CurrencyFormatter.format(order.getTotalAmount()));

        if (order.getItems() != null) {
            adapter.setItems(order.getItems());
        }
        
        // Actions
        binding.layoutActions.setVisibility(viewModel.canCancel() ? View.VISIBLE : View.GONE);
        binding.btnCancel.setOnClickListener(v -> viewModel.cancelOrder(order.getId()));
    }

    private void loadData() {
        String orderId = getArguments() != null ? getArguments().getString("order_id") : null;
        if (orderId != null) {
            viewModel.loadOrder(orderId);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
