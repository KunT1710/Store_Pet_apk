package com.example.android.ui.customer.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.data.model.product.Product;
import com.example.android.data.model.service.Service;
import com.example.android.data.repository.ProductRepository;
import com.example.android.data.repository.ServiceRepository;
import com.example.android.databinding.FragmentServicesBinding;
import com.example.android.ui.customer.MainActivity;
import com.example.android.ui.customer.adapters.ProductAdapter;
import com.example.android.ui.customer.adapters.ServiceAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Services Fragment - Hiển thị danh sách Dịch vụ và Sản phẩm
 */
public class ServicesFragment extends Fragment {

    private FragmentServicesBinding binding;
    private ServiceRepository serviceRepository;
    private ProductRepository productRepository;
    private ServiceAdapter serviceAdapter;
    private ProductAdapter productAdapter;
    
    private boolean isShowingServices = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentServicesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        serviceRepository = ServiceRepository.getInstance();
        productRepository = ProductRepository.getInstance();

        setupUI();
        loadServices();
    }

    private void setupUI() {
        // Setup Adapters
        serviceAdapter = new ServiceAdapter();
        productAdapter = new ProductAdapter();

        binding.rvServices.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvServices.setAdapter(serviceAdapter);

        // Handle Click Listeners
        serviceAdapter.setOnServiceClickListener(service -> {
            ServiceDetailFragment fragment = new ServiceDetailFragment();
            Bundle bundle = new Bundle();
            bundle.putString("serviceId", service.getId());
            fragment.setArguments(bundle);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).replaceFragment(fragment, true);
            }
        });

        productAdapter.setOnProductClickListener(product -> {
            ProductDetailFragment fragment = new ProductDetailFragment();
            Bundle bundle = new Bundle();
            bundle.putString("productId", product.getId());
            fragment.setArguments(bundle);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).replaceFragment(fragment, true);
            }
        });

        // Setup Tab Selection
        binding.tabLayout.addOnTabSelectedListener(new com.google.android.material.tabs.TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(com.google.android.material.tabs.TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    isShowingServices = true;
                    binding.rvServices.setAdapter(serviceAdapter);
                    binding.categoryScroll.setVisibility(View.VISIBLE);
                    loadServices();
                } else {
                    isShowingServices = false;
                    binding.rvServices.setAdapter(productAdapter);
                    binding.categoryScroll.setVisibility(View.GONE);
                    loadProducts();
                }
            }

            @Override
            public void onTabUnselected(com.google.android.material.tabs.TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(com.google.android.material.tabs.TabLayout.Tab tab) {}
        });

        // Filter chips for Services
        binding.chipAll.setOnClickListener(v -> loadServices());
        binding.chipGrooming.setOnClickListener(v -> loadServicesByCategory("Grooming"));
        binding.chipSpa.setOnClickListener(v -> loadServicesByCategory("Spa"));
        binding.chipMedical.setOnClickListener(v -> loadServicesByCategory("Medical"));
        binding.chipFood.setOnClickListener(v -> {
            binding.tabLayout.getTabAt(1).select();
        });
        
        // Search functionality
        binding.etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Implement search if needed
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void loadServices() {
        showLoading(true);
        serviceRepository.getServices(new ServiceRepository.ServiceListCallback() {
            @Override
            public void onSuccess(List<Service> services) {
                showLoading(false);
                serviceAdapter.submitList(services != null ? services : new ArrayList<>());
            }

            @Override
            public void onError(String message) {
                showLoading(false);
                showToast(message);
            }
        });
    }

    private void loadServicesByCategory(String category) {
        showLoading(true);
        serviceRepository.getServicesByCategory(category, new ServiceRepository.ServiceListCallback() {
            @Override
            public void onSuccess(List<Service> services) {
                showLoading(false);
                serviceAdapter.submitList(services != null ? services : new ArrayList<>());
            }

            @Override
            public void onError(String message) {
                showLoading(false);
                showToast(message);
            }
        });
    }

    private void loadProducts() {
        showLoading(true);
        productRepository.getProducts(new ProductRepository.ProductListCallback() {
            @Override
            public void onSuccess(List<Product> products) {
                showLoading(false);
                productAdapter.submitList(products != null ? products : new ArrayList<>());
            }

            @Override
            public void onError(String message) {
                showLoading(false);
                showToast(message);
            }
        });
    }

    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void showToast(String message) {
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
