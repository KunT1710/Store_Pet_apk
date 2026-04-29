package com.example.android.ui.admin.product;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.data.model.product.Product;
import com.example.android.databinding.FragmentProductManageBinding;

import java.util.List;

public class ProductManageFragment extends Fragment {

    private FragmentProductManageBinding binding;
    private ProductManageViewModel viewModel;
    private ProductManageAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProductManageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ProductManageViewModel.class);

        setupRecyclerView();
        setupFab();
        observeViewModel();
        loadData();
    }

    private void setupRecyclerView() {
        adapter = new ProductManageAdapter(new ProductManageAdapter.OnProductClickListener() {
            @Override
            public void onProductClick(Product product) {
                // Navigate to product detail
            }

            @Override
            public void onProductEdit(Product product) {
                // Navigate to product edit
            }

            @Override
            public void onProductDelete(Product product) {
                // Handle delete
            }
        });
        binding.rvProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvProducts.setAdapter(adapter);
    }

    private void setupFab() {
        binding.fabAdd.setOnClickListener(v -> {
            // Navigate to create product
        });
    }

    private void observeViewModel() {
        viewModel.getProductsState().observe(getViewLifecycleOwner(), state -> {
            if (state != null) {
                if (state.isLoading()) {
                    binding.layoutLoading.getRoot().setVisibility(View.VISIBLE);
                } else if (state.isSuccess()) {
                    binding.layoutLoading.getRoot().setVisibility(View.GONE);
                    List<Product> products = state.getDataOrNull();
                    adapter.submitList(products);
                    updateEmptyState(products == null || products.isEmpty());
                } else if (state.isError()) {
                    binding.layoutLoading.getRoot().setVisibility(View.GONE);
                    // Show error
                } else if (state.isEmpty()) {
                    binding.layoutLoading.getRoot().setVisibility(View.GONE);
                    updateEmptyState(true);
                }
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            // Đã xử lý trong ProductsState
        });

        viewModel.getStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats != null) {
                binding.tvTotalProducts.setText(String.valueOf(stats.total));
                binding.tvInStock.setText(String.valueOf(stats.inStock));
                binding.tvLowStock.setText(String.valueOf(stats.lowStock));
                binding.tvOutOfStock.setText(String.valueOf(stats.outOfStock));
            }
        });
    }

    private void loadData() {
        viewModel.loadProducts();
    }

    private void updateEmptyState(boolean isEmpty) {
        binding.layoutEmpty.getRoot().setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.rvProducts.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
