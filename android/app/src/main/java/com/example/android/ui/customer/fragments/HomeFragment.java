package com.example.android.ui.customer.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.data.model.product.Product;
import com.example.android.data.model.service.Service;
import com.example.android.data.repository.ProductRepository;
import com.example.android.data.repository.ServiceRepository;
import com.example.android.databinding.FragmentHomeBinding;
import com.example.android.ui.customer.adapters.ProductAdapter;
import com.example.android.ui.customer.adapters.ServiceAdapter;
import com.example.android.ui.customer.MainActivity;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private ProductAdapter productAdapter;
    private ServiceAdapter serviceAdapter;
    private ProductRepository productRepository;
    private ServiceRepository serviceRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        productRepository = ProductRepository.getInstance();
        serviceRepository = ServiceRepository.getInstance();

        setupUI();
        loadData();
        setupAnimations();
    }

    private void setupUI() {
        // Setup SwipeRefreshLayout
        binding.swipeRefresh.setOnRefreshListener(this::loadData);
        binding.swipeRefresh.setColorSchemeResources(com.example.android.R.color.primary);

        // Setup Services RecyclerView (Horizontal)
        serviceAdapter = new ServiceAdapter();
        binding.rvServices.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvServices.setAdapter(serviceAdapter);
        serviceAdapter.setOnServiceClickListener(service -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).replaceFragment(new ServiceDetailFragment(), true);
            }
        });

        // Setup Products RecyclerView (Grid)
        productAdapter = new ProductAdapter();
        binding.rvProducts.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.rvProducts.setAdapter(productAdapter);
        productAdapter.setOnProductClickListener(product -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).replaceFragment(new ProductDetailFragment(), true);
            }
        });

        // View All listeners
        binding.btnViewAllServices.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).replaceFragment(new ServiceListFragment(), true);
            }
        });

        binding.btnViewAllProducts.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).replaceFragment(new ProductListFragment(), true);
            }
        });
    }

    private void loadData() {
        binding.swipeRefresh.setRefreshing(true);

        // Load Services
        serviceRepository.getServices(new ServiceRepository.ServiceListCallback() {
            @Override
            public void onSuccess(List<Service> services) {
                serviceAdapter.submitList(services);
                checkLoadingState();
            }

            @Override
            public void onError(String message) {
                showError(message);
                checkLoadingState();
            }
        });

        // Load Featured Products
        productRepository.getFeaturedProducts(new ProductRepository.ProductListCallback() {
            @Override
            public void onSuccess(List<Product> products) {
                productAdapter.submitList(products);
                checkLoadingState();
            }

            @Override
            public void onError(String message) {
                showError(message);
                checkLoadingState();
            }
        });
    }

    private void checkLoadingState() {
        binding.swipeRefresh.setRefreshing(false);
    }

    private void setupAnimations() {
        binding.tvWelcome.animate().alpha(1).translationY(0).setDuration(500).start();
        binding.tvSubtitle.animate().alpha(1).translationY(0).setDuration(500).setStartDelay(100).start();
        binding.tvServicesTitle.animate().alpha(1).translationX(0).setDuration(500).setStartDelay(200).start();
        binding.tvProductsTitle.animate().alpha(1).translationX(0).setDuration(500).setStartDelay(300).start();
    }

    private void showError(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
