package com.example.android.ui.admin.dashboard;

import android.os.Bundle;
import android.widget.Toast;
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
import com.example.android.data.model.dashboard.DashboardSummary;
import com.example.android.data.model.dashboard.LowStockProduct;
import com.example.android.data.model.dashboard.TopService;
import com.example.android.data.repository.DashboardRepository;
import com.example.android.databinding.FragmentDashboardBinding;
import com.example.android.ui.admin.dashboard.adapter.LowStockAdapter;
import com.example.android.ui.admin.dashboard.adapter.TopServiceAdapter;

import java.util.List;

/**
 * Dashboard Fragment - Admin app
 * Shows overview statistics, revenue charts, and alerts
 */
public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private DashboardViewModel viewModel;
    private TopServiceAdapter topServiceAdapter;
    private LowStockAdapter lowStockAdapter;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DashboardRepository.init(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
        
        setupUI();
        setupRecyclerViews();
        setupListeners();
        observeData();
        
        viewModel.loadDashboard();
    }

    private void setupUI() {
        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.refresh());
    }

    private void setupRecyclerViews() {
        // Top services
        topServiceAdapter = new TopServiceAdapter();
        binding.rvTopServices.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTopServices.setAdapter(topServiceAdapter);

        // Low stock products
        lowStockAdapter = new LowStockAdapter();
        binding.rvLowStock.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvLowStock.setAdapter(lowStockAdapter);
    }

    private void setupListeners() {
        // Period selector
        binding.chipWeek.setOnClickListener(v -> {
            binding.chipWeek.setChecked(true);
            binding.chipMonth.setChecked(false);
            binding.chipYear.setChecked(false);
            viewModel.loadRevenueStats("week");
        });

        binding.chipMonth.setOnClickListener(v -> {
            binding.chipWeek.setChecked(false);
            binding.chipMonth.setChecked(true);
            binding.chipYear.setChecked(false);
            viewModel.loadRevenueStats("month");
        });

        binding.chipYear.setOnClickListener(v -> {
            binding.chipWeek.setChecked(false);
            binding.chipMonth.setChecked(false);
            binding.chipYear.setChecked(true);
            viewModel.loadRevenueStats("year");
        });

        // Export button
        binding.fabExport.setOnClickListener(v -> {
            if (viewModel.hasExportPermission()) {
                exportReport();
            }
        });
    }

    private void observeData() {
        viewModel.getDashboardState().observe(getViewLifecycleOwner(), state -> {
            if (state.isLoading()) {
                showLoading(true);
            } else if (state.isSuccess()) {
                showLoading(false);
                binding.swipeRefresh.setRefreshing(false);
                DashboardSummary summary = state.getDataOrNull();
                if (summary != null) {
                    displaySummary(summary);
                }
            } else if (state.isError()) {
                showLoading(false);
                binding.swipeRefresh.setRefreshing(false);
                showError(state.getErrorMessageOrDefault(getString(R.string.error_loading)));
            }
        });

        viewModel.getTopServicesState().observe(getViewLifecycleOwner(), state -> {
            if (state.isSuccess()) {
                displayTopServices(state.getDataOrNull());
            }
        });

        viewModel.getLowStockState().observe(getViewLifecycleOwner(), state -> {
            if (state.isSuccess()) {
                displayLowStock(state.getDataOrNull());
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });
    }

    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.contentLayout.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    private void displaySummary(DashboardSummary summary) {
        binding.contentLayout.setVisibility(View.VISIBLE);
        
        // Total orders
        binding.tvTotalOrders.setText(String.valueOf(summary.getTotalOrders()));
        
        // Total revenue
        binding.tvTotalRevenue.setText(summary.getFormattedRevenue());
        
        // Total customers
        binding.tvTotalCustomers.setText(String.valueOf(summary.getTotalCustomers()));
        
        // Total pets
        binding.tvTotalPets.setText(String.valueOf(summary.getTotalPets()));
        
        // Pending orders badge
        if (summary.getPendingOrders() > 0) {
            binding.tvPendingOrdersBadge.setVisibility(View.VISIBLE);
            binding.tvPendingOrdersBadge.setText(String.valueOf(summary.getPendingOrders()));
        } else {
            binding.tvPendingOrdersBadge.setVisibility(View.GONE);
        }
        
        // Today's appointments
        binding.tvTodayAppointments.setText(String.valueOf(summary.getTodayAppointments()));
        
        // Low stock warning
        if (summary.getLowStockProducts() > 0) {
            binding.cardLowStockAlert.setVisibility(View.VISIBLE);
            binding.tvLowStockCount.setText(String.valueOf(summary.getLowStockProducts()));
        } else {
            binding.cardLowStockAlert.setVisibility(View.GONE);
        }
    }

    private void displayTopServices(List<TopService> services) {
        if (services != null && !services.isEmpty()) {
            binding.cardTopServices.setVisibility(View.VISIBLE);
            topServiceAdapter.submitList(services);
        } else {
            binding.cardTopServices.setVisibility(View.GONE);
        }
    }

    private void displayLowStock(List<LowStockProduct> products) {
        if (products != null && !products.isEmpty()) {
            binding.cardLowStock.setVisibility(View.VISIBLE);
            lowStockAdapter.submitList(products);
        } else {
            binding.cardLowStock.setVisibility(View.GONE);
        }
    }

    private void showError(String message) {
        binding.contentLayout.setVisibility(View.GONE);
        binding.tvError.setVisibility(View.VISIBLE);
        
        String displayMessage = message;
        if ("error_no_permission".equals(message)) {
            displayMessage = getString(R.string.error_no_permission);
        } else if ("error_loading_dashboard".equals(message)) {
            displayMessage = getString(R.string.error_loading_dashboard);
        }
        
        binding.tvError.setText(displayMessage != null ? displayMessage : getString(R.string.error_loading));
    }

    private void exportReport() {
        // TODO: Implement export functionality
        android.widget.Toast.makeText(requireContext(), 
            R.string.exporting, android.widget.Toast.LENGTH_SHORT).show();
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
}
