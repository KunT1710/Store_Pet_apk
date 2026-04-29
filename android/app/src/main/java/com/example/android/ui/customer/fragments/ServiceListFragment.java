package com.example.android.ui.customer.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.data.model.service.Service;
import com.example.android.data.repository.ServiceRepository;
import com.example.android.databinding.FragmentServiceListBinding;
import com.example.android.ui.customer.MainActivity;
import com.example.android.ui.customer.adapters.ServiceAdapter;

import java.util.ArrayList;
import java.util.List;

public class ServiceListFragment extends Fragment implements ServiceAdapter.OnServiceClickListener {

    private FragmentServiceListBinding binding;
    private ServiceAdapter adapter;
    private ServiceRepository repository;
    private List<Service> allServices = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentServiceListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = ServiceRepository.getInstance();

        setupViews();
        setupListeners();
        loadServices();
    }

    private void setupViews() {
        adapter = new ServiceAdapter();
        adapter.setOnServiceClickListener(this);

        binding.rvServices.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvServices.setAdapter(adapter);
    }

    private void setupListeners() {
        // Search
        binding.etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterServices();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        // Category chips
        binding.chipGroupCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            filterServices();
        });

        // Swipe refresh
        binding.swipeRefresh.setOnRefreshListener(this::loadServices);
    }

    private void loadServices() {
        showLoading(true);

        repository.getServices(new ServiceRepository.ServiceListCallback() {
            @Override
            public void onSuccess(List<Service> data) {
                showLoading(false);
                allServices = data != null ? data : new ArrayList<>();
                filterServices();
            }

            @Override
            public void onError(String message) {
                showLoading(false);
                // Handle error if needed
            }
        });
    }

    private void filterServices() {
        String query = binding.etSearch.getText().toString().toLowerCase().trim();
        String selectedCategory = getSelectedCategory();

        List<Service> filtered = new ArrayList<>();

        for (Service service : allServices) {
            boolean matchesSearch = query.isEmpty() ||
                    service.getName().toLowerCase().contains(query) ||
                    (service.getDescription() != null && service.getDescription().toLowerCase().contains(query));

            boolean matchesCategory = selectedCategory.isEmpty() ||
                    (service.getCategoryName() != null && service.getCategoryName().toLowerCase().contains(selectedCategory.toLowerCase()));

            if (matchesSearch && matchesCategory) {
                filtered.add(service);
            }
        }

        adapter.submitList(filtered);
        updateEmptyState(filtered.isEmpty());
    }

    private String getSelectedCategory() {
        if (binding.chipGrooming.isChecked()) return "Grooming";
        if (binding.chipSpa.isChecked()) return "Spa";
        if (binding.chipMedical.isChecked()) return "Medical";
        if (binding.chipTraining.isChecked()) return "Training";
        return "";
    }

    private void showLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.swipeRefresh.setRefreshing(isLoading);
    }

    private void updateEmptyState(boolean isEmpty) {
        binding.emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.rvServices.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onServiceClick(Service service) {
        if (getActivity() instanceof MainActivity) {
            MainActivity activity = (MainActivity) getActivity();

            if (!activity.isLoggedIn()) {
                showLoginPrompt();
                return;
            }

            Bundle bundle = new Bundle();
            bundle.putString("serviceId", service.getId());

            ServiceDetailFragment fragment = new ServiceDetailFragment();
            fragment.setArguments(bundle);

            activity.replaceFragment(fragment, true);
        }
    }

    private void showLoginPrompt() {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Đăng nhập để tiếp tục")
                .setMessage("Bạn cần đăng nhập để đặt dịch vụ. Bạn có muốn đăng nhập ngay không?")
                .setPositiveButton("Đăng nhập", (dialog, which) -> {
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).showLoginScreen();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
