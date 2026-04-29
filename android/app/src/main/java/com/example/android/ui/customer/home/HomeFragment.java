package com.example.android.ui.customer.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.R;
import com.example.android.core.ui.UiState;
import com.example.android.databinding.FragmentHomeBinding;
import com.example.android.ui.customer.MainActivity;
import com.example.android.ui.customer.home.adapter.HomeServiceAdapter;
import com.example.android.ui.customer.fragments.ProductDetailFragment;
import com.example.android.ui.customer.fragments.ProductListFragment;
import com.example.android.ui.customer.fragments.ServiceDetailFragment;
import com.example.android.ui.customer.fragments.ServiceListFragment;

/**
 * Home Fragment - Customer app
 * Shows featured products and popular services
 */
public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private HomeViewModel viewModel;
    private HomeServiceAdapter serviceAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        
        setupUI();
        setupRecyclerViews();
        setupListeners();
        observeData();
        
        viewModel.loadHomeData();
    }

    private void setupUI() {
        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.refresh());
    }

    private void setupRecyclerViews() {
        // Services horizontal list
        serviceAdapter = new HomeServiceAdapter(service -> {
            navigateToServiceDetail(service.getId());
        });
        binding.rvServices.setLayoutManager(
            new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvServices.setAdapter(serviceAdapter);

        // Products grid
        binding.rvProducts.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvProducts.setNestedScrollingEnabled(false);
    }

    private void setupListeners() {
        // "View all" clicks
        binding.btnViewAllProducts.setOnClickListener(v -> navigateToProductList());
        binding.btnViewAllServices.setOnClickListener(v -> navigateToServiceList());
    }

    private void observeData() {
        viewModel.getFeaturedProductsState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            if (state.isLoading()) {
                showShimmer(true);
            } else if (state.isSuccess()) {
                showShimmer(false);
                binding.swipeRefresh.setRefreshing(false);
                java.util.List<com.example.android.data.model.product.Product> products = state.getDataOrNull();
                if (products != null && !products.isEmpty()) {
                    binding.rvProducts.setAdapter(new ProductGridAdapter(products, (product, position) -> {
                        navigateToProductDetail(product.getId());
                    }));
                }
            } else if (state.isError()) {
                showShimmer(false);
                binding.swipeRefresh.setRefreshing(false);
            }
        });

        viewModel.getPopularServicesState().observe(getViewLifecycleOwner(), state -> {
            if (state != null && state.isSuccess()) {
                java.util.List<com.example.android.data.model.service.Service> services = state.getDataOrNull();
                if (services != null) {
                    serviceAdapter.submitList(services);
                }
            }
        });

        viewModel.getWelcomeMessage().observe(getViewLifecycleOwner(), message -> {
            binding.tvWelcome.setText(message);
        });
    }

    private void showShimmer(boolean show) {
        if (binding.shimmerLayout != null) {
            binding.shimmerLayout.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        binding.swipeRefresh.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    // Navigation methods
    private void navigateToProductList() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).replaceFragment(new ProductListFragment(), true);
        }
    }

    private void navigateToServiceList() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).replaceFragment(new ServiceListFragment(), true);
        }
    }

    private void navigateToProductDetail(String productId) {
        Bundle bundle = new Bundle();
        bundle.putString("productId", productId);
        ProductDetailFragment fragment = new ProductDetailFragment();
        fragment.setArguments(bundle);
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).replaceFragment(fragment, true);
        }
    }

    private void navigateToServiceDetail(String serviceId) {
        Bundle bundle = new Bundle();
        bundle.putString("serviceId", serviceId);
        ServiceDetailFragment fragment = new ServiceDetailFragment();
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

    // Simple adapter for product grid
    private static class ProductGridAdapter extends com.example.android.base.BaseAdapter<com.example.android.data.model.product.Product, com.example.android.databinding.ItemProductGridBinding, ProductGridAdapter.ViewHolder> {

        ProductGridAdapter(java.util.List<com.example.android.data.model.product.Product> products, OnItemClickListener<com.example.android.data.model.product.Product> listener) {
            setItems(products);
            setOnItemClickListener(listener);
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(com.example.android.databinding.ItemProductGridBinding.inflate(android.view.LayoutInflater.from(parent.getContext()), parent, false));
        }

        static class ViewHolder extends com.example.android.base.BaseViewHolder<com.example.android.data.model.product.Product, com.example.android.databinding.ItemProductGridBinding> {
            ViewHolder(@NonNull com.example.android.databinding.ItemProductGridBinding binding) {
                super(binding);
            }

            @Override
            public void bind(com.example.android.data.model.product.Product item, int position) {
                binding.tvProductName.setText(item.getName());
                binding.tvPrice.setText(item.getFormattedPrice());
                
                com.bumptech.glide.Glide.with(itemView.getContext())
                        .load(item.getImage())
                        .placeholder(R.drawable.ic_image_placeholder)
                        .into(binding.ivProductImage);
            }
        }
    }
}
