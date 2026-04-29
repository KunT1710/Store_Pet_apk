package com.example.android.ui.customer.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.android.data.model.product.Product;
import com.example.android.data.repository.ProductRepository;
import com.example.android.databinding.FragmentProductListBinding;
import com.example.android.ui.customer.MainActivity;
import com.example.android.ui.customer.adapters.ProductAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment hiển thị danh sách sản phẩm cho khách hàng
 */
public class ProductListFragment extends Fragment implements ProductAdapter.OnProductClickListener {

    private FragmentProductListBinding binding;
    private ProductAdapter adapter;
    private ProductRepository repository;
    private List<Product> allProducts = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProductListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = ProductRepository.getInstance();

        setupViews();
        setupListeners();
        loadProducts();
    }

    private void setupViews() {
        adapter = new ProductAdapter();
        adapter.setOnProductClickListener(this);

        binding.rvProducts.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvProducts.setAdapter(adapter);
    }

    private void setupListeners() {
        // Search
        binding.etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        // Category chips
        binding.chipGroupCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            filterProducts();
        });

        // Swipe refresh
        binding.swipeRefresh.setOnRefreshListener(this::loadProducts);
    }

    private void loadProducts() {
        showLoading(true);

        repository.getProducts(new ProductRepository.ProductListCallback() {
            @Override
            public void onSuccess(List<Product> data) {
                showLoading(false);
                allProducts = data != null ? data : new ArrayList<>();
                filterProducts();
            }

            @Override
            public void onError(String message) {
                showLoading(false);
                // Có thể hiển thị thông báo lỗi ở đây
            }
        });
    }

    private void filterProducts() {
        String query = binding.etSearch.getText().toString().toLowerCase().trim();
        String selectedCategory = getSelectedCategory();

        List<Product> filtered = new ArrayList<>();

        for (Product product : allProducts) {
            boolean matchesSearch = query.isEmpty() ||
                    product.getName().toLowerCase().contains(query) ||
                    (product.getDescription() != null && product.getDescription().toLowerCase().contains(query));

            // So sánh theo category name hoặc ID tùy Backend
            boolean matchesCategory = selectedCategory.isEmpty() ||
                    (product.getCategoryName() != null && product.getCategoryName().toLowerCase().contains(selectedCategory.toLowerCase()));

            if (matchesSearch && matchesCategory) {
                filtered.add(product);
            }
        }

        adapter.submitList(filtered);
        updateEmptyState(filtered.isEmpty());
    }

    private String getSelectedCategory() {
        if (binding.chipFood.isChecked()) return "food";
        if (binding.chipAccessories.isChecked()) return "accessories";
        if (binding.chipMedicine.isChecked()) return "medicine";
        if (binding.chipToys.isChecked()) return "toys";
        return "";
    }

    private void showLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.swipeRefresh.setRefreshing(isLoading);
    }

    private void updateEmptyState(boolean isEmpty) {
        binding.emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.rvProducts.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onProductClick(Product product) {
        Bundle bundle = new Bundle();
        bundle.putString("productId", product.getId());

        ProductDetailFragment fragment = new ProductDetailFragment();
        fragment.setArguments(bundle);

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).replaceFragment(fragment, true);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
