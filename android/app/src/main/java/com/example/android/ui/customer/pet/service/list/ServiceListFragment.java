package com.example.android.ui.customer.pet.service.list;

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
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.R;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.service.Service;
import com.example.android.databinding.FragmentServiceListBinding;
import com.example.android.ui.customer.pet.service.detail.ServiceDetailFragment;

import java.util.List;

/**
 * Service List Fragment - Customer app
 * Displays a searchable and filterable list of pet services.
 */
public class ServiceListFragment extends Fragment {

    private FragmentServiceListBinding binding;
    private ServiceListViewModel viewModel;
    private ServiceAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentServiceListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(ServiceListViewModel.class);

        setupUI();
        setupRecyclerView();
        setupListeners();
        observeData();

        viewModel.loadServices();
    }

    private void setupUI() {
        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.refresh());
    }

    private void setupRecyclerView() {
        adapter = new ServiceAdapter(service -> navigateToDetail(service.getId()));

        binding.rvServices.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvServices.setAdapter(adapter);
    }

    private void setupListeners() {
        // Toolbar back button
        binding.toolbar.setNavigationOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });

        // Search logic
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                binding.ivSearchClear.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
                viewModel.searchServices(query);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.ivSearchClear.setOnClickListener(v -> {
            binding.etSearch.setText("");
            viewModel.loadServices();
        });

        // Category filter
        binding.chipGroupCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                viewModel.setCategoryFilter(null);
                return;
            }
            int id = checkedIds.get(0);
            if (id == R.id.chipAll) viewModel.setCategoryFilter(null);
            else if (id == R.id.chipGrooming) viewModel.setCategoryFilter("grooming");
            else if (id == R.id.chipSpa) viewModel.setCategoryFilter("spa");
            else if (id == R.id.chipMedical) viewModel.setCategoryFilter("medical");
            else if (id == R.id.chipTraining) viewModel.setCategoryFilter("training");
        });
    }

    private void observeData() {
        viewModel.getServicesState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            // Handle Loading state
            boolean isLoading = state.isLoading();
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.swipeRefresh.setRefreshing(isLoading);

            if (state.isSuccess()) {
                List<Service> services = state.getDataOrNull();
                if (services != null && !services.isEmpty()) {
                    showServices(services);
                } else {
                    showEmpty();
                }
            } else if (state.isError()) {
                showError(state.getMessageOrNull());
            } else if (state.isEmpty()) {
                showEmpty();
            }
        });
    }

    private void showServices(List<Service> services) {
        binding.emptyState.setVisibility(View.GONE);
        binding.rvServices.setVisibility(View.VISIBLE);
        adapter.submitList(services);
    }

    private void showEmpty() {
        binding.emptyState.setVisibility(View.VISIBLE);
        binding.rvServices.setVisibility(View.GONE);
    }

    private void showError(String message) {
        binding.emptyState.setVisibility(View.VISIBLE);
        binding.rvServices.setVisibility(View.GONE);
        // Toast or Snackbar could be added here
    }

    private void navigateToDetail(String serviceId) {
        if (getActivity() instanceof NavigationHost) {
            Bundle args = new Bundle();
            args.putString("serviceId", serviceId);
            ServiceDetailFragment fragment = new ServiceDetailFragment();
            fragment.setArguments(args);
            ((NavigationHost) getActivity()).navigateTo(fragment);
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

    /**
     * Interface for hosting activity to handle navigation
     */
    public interface NavigationHost {
        void navigateTo(Fragment fragment);
        void navigateToWithArgs(Fragment fragment, Bundle args);
    }
}
