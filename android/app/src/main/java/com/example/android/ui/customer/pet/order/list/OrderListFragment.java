package com.example.android.ui.customer.pet.order.list;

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
import com.example.android.core.ui.UiState;
import com.example.android.data.model.order.Order;
import com.example.android.databinding.FragmentOrderListBinding;
import com.example.android.ui.customer.pet.order.detail.OrderDetailFragment;

import java.util.List;

/**
 * Order List Fragment - Customer app
 */
public class OrderListFragment extends Fragment {

    private FragmentOrderListBinding binding;
    private OrderListViewModel viewModel;
    private OrderListAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOrderListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(OrderListViewModel.class);

        setupUI();
        setupRecyclerView();
        observeData();

        viewModel.loadOrders();
    }

    private void setupUI() {
        // Since swipeRefresh is missing from XML, we use other ways to refresh or just skip it
        // If layout_search_filter has a search edit text, we can link it here
    }

    private void setupRecyclerView() {
        adapter = new OrderListAdapter(order -> navigateToDetail(order.getId()));

        binding.rvOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvOrders.setAdapter(adapter);
    }

    private void observeData() {
        viewModel.getOrdersState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            if (state.isLoading()) {
                showLoading(true);
            } else if (state.isSuccess()) {
                showLoading(false);
                List<Order> orders = state.getDataOrNull();
                if (orders != null && !orders.isEmpty()) {
                    showOrders(orders);
                } else {
                    showEmpty();
                }
            } else if (state.isError()) {
                showLoading(false);
                showError(state.getMessageOrNull());
            } else if (state.isEmpty()) {
                showLoading(false);
                showEmpty();
            }
        });
    }

    private void showLoading(boolean show) {
        binding.layoutLoading.getRoot().setVisibility(show ? View.VISIBLE : View.GONE);
        if (show) {
            binding.layoutEmpty.getRoot().setVisibility(View.GONE);
            binding.layoutError.getRoot().setVisibility(View.GONE);
            binding.rvOrders.setVisibility(View.GONE);
        }
    }

    private void showOrders(List<Order> orders) {
        binding.layoutEmpty.getRoot().setVisibility(View.GONE);
        binding.layoutError.getRoot().setVisibility(View.GONE);
        binding.layoutLoading.getRoot().setVisibility(View.GONE);
        binding.rvOrders.setVisibility(View.VISIBLE);
        adapter.submitList(orders);
    }

    private void showEmpty() {
        binding.layoutEmpty.getRoot().setVisibility(View.VISIBLE);
        binding.layoutError.getRoot().setVisibility(View.GONE);
        binding.layoutLoading.getRoot().setVisibility(View.GONE);
        binding.rvOrders.setVisibility(View.GONE);
    }

    private void showError(String message) {
        binding.layoutError.getRoot().setVisibility(View.VISIBLE);
        binding.layoutEmpty.getRoot().setVisibility(View.GONE);
        binding.layoutLoading.getRoot().setVisibility(View.GONE);
        binding.rvOrders.setVisibility(View.GONE);
        // If layoutError has a textview for message, set it here
    }

    // Navigation
    private void navigateToDetail(String orderId) {
        if (getActivity() instanceof NavigationHost) {
            Bundle args = new Bundle();
            args.putString("order_id", orderId);
            ((NavigationHost) getActivity()).navigateToWithArgs(new OrderDetailFragment(), args);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        viewModel.loadOrders();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // Navigation host interface
    public interface NavigationHost {
        void navigateTo(Fragment fragment);
        void navigateToWithArgs(Fragment fragment, Bundle args);
    }
}
