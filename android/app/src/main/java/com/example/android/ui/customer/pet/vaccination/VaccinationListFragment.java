package com.example.android.ui.customer.pet.vaccination;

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
import com.example.android.data.model.pet.Vaccination;
import com.example.android.databinding.FragmentVaccinationListBinding;

import java.util.List;

/**
 * Vaccination List Fragment - Customer app
 * Shows pet's vaccination records
 */
public class VaccinationListFragment extends Fragment {

    private FragmentVaccinationListBinding binding;
    private VaccinationListViewModel viewModel;
    private VaccinationAdapter adapter;
    private String petId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentVaccinationListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            petId = getArguments().getString("petId");
        }

        viewModel = new ViewModelProvider(this).get(VaccinationListViewModel.class);
        viewModel.init(petId);

        setupUI();
        setupRecyclerView();
        setupListeners();
        observeData();

        viewModel.loadVaccinations();
    }

    private void setupUI() {
        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.refresh());
    }

    private void setupRecyclerView() {
        adapter = new VaccinationAdapter();
        binding.rvVaccinations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvVaccinations.setAdapter(adapter);
    }

    private void setupListeners() {
        // Corrected: use toolbar navigation icon instead of btnBack
        binding.toolbar.setNavigationOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });

        binding.fabAdd.setOnClickListener(v -> {
            // Navigate to add vaccination
        });
    }

    private void observeData() {
        viewModel.getVaccinationsState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            // Handle loading state
            showLoading(state.isLoading());
            binding.swipeRefresh.setRefreshing(state.isLoading());

            if (state.isSuccess()) {
                List<Vaccination> vaccinations = state.getDataOrNull();
                if (vaccinations != null && !vaccinations.isEmpty()) {
                    showVaccinations(vaccinations);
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

    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void showVaccinations(List<Vaccination> vaccinations) {
        binding.layoutEmpty.getRoot().setVisibility(View.GONE);
        binding.rvVaccinations.setVisibility(View.VISIBLE);
        adapter.submitList(vaccinations);
    }

    private void showEmpty() {
        binding.layoutEmpty.getRoot().setVisibility(View.VISIBLE);
        binding.rvVaccinations.setVisibility(View.GONE);
        // Corrected: layoutEmpty has its own TextViews based on layout_state_empty
        binding.layoutEmpty.tvTitle.setText(R.string.no_data);
    }

    private void showError(String message) {
        binding.layoutEmpty.getRoot().setVisibility(View.VISIBLE);
        binding.rvVaccinations.setVisibility(View.GONE);
        binding.layoutEmpty.tvTitle.setText(R.string.error_loading);
        binding.layoutEmpty.tvSubtitle.setText(message != null ? message : getString(R.string.error_network, ""));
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
