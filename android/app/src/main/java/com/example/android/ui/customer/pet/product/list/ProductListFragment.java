package com.example.android.ui.customer.pet.product.list;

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
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.android.R;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.product.Product;
import com.example.android.databinding.FragmentProductListBinding;
import com.example.android.ui.customer.pet.product.detail.ProductDetailFragment;

import java.util.List;

/**
 * Product List Fragment - Customer app
 */
public class ProductListFragment extends Fragment {

    private FragmentProductListBinding binding;
    private ProductListViewModel viewModel;
    private ProductAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProductListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(ProductListViewModel.class);

        setupUI();
        setupRecyclerView();
        setupListeners();
        observeData();

        viewModel.loadProducts();
    }

    private void setupUI() {
        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.refresh());
    }

    private void setupRecyclerView() {
        adapter = new ProductAdapter(product -> navigateToDetail(product.getId()));

        binding.rvProducts.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvProducts.setAdapter(adapter);
    }

    private void setupListeners() {
        // Search
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                viewModel.searchProducts(s.toString().trim());
            }
        });

        // Category chips
        binding.chipAll.setOnClickListener(v -> {
            viewModel.clearCategory();
            viewModel.loadProducts();
        });
        
        // You can add more listeners for food, accessories chips etc.
    }

    private void observeData() {
        viewModel.getProductsState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            if (state.isLoading()) {
                showLoading(true);
            } else if (state.isSuccess()) {
                showLoading(false);
                binding.swipeRefresh.setRefreshing(false);
                List<Product> products = state.getDataOrNull();
                if (products != null && !products.isEmpty()) {
                    showProducts(products);
                } else {
                    showEmpty();
                }
            } else if (state.isError()) {
                showLoading(false);
                binding.swipeRefresh.setRefreshing(false);
                showError(state.getMessageOrNull());
            } else if (state.isEmpty()) {
                showLoading(false);
                binding.swipeRefresh.setRefreshing(false);
                showEmpty();
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });
    }

    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show) {
            binding.emptyState.setVisibility(View.GONE);
        }
    }

    private void showProducts(List<Product> products) {
        binding.emptyState.setVisibility(View.GONE);
        binding.rvProducts.setVisibility(View.VISIBLE);
        adapter.submitList(products);
    }

    private void showEmpty() {
        binding.emptyState.setVisibility(View.VISIBLE);
        binding.rvProducts.setVisibility(View.GONE);
    }

    private void showError(String message) {
        binding.emptyState.setVisibility(View.VISIBLE);
        binding.rvProducts.setVisibility(View.GONE);
        // Optionally show toast or error message in empty state
    }

    // Navigation
    private void navigateToDetail(String productId) {
        if (getActivity() instanceof NavigationHost) {
            Bundle args = new Bundle();
            args.putString("productId", productId);
            ((NavigationHost) getActivity()).navigateToWithArgs(new ProductDetailFragment(), args);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        viewModel.refresh();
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
