package com.example.android.ui.admin.staff;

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
import com.example.android.data.model.user.Staff;
import com.example.android.databinding.FragmentStaffManageBinding;
import com.example.android.ui.common.dialog.ConfirmDialogFragment;

import java.util.ArrayList;

/**
 * Staff Management Fragment for Admin
 * Displays list of staff members with search and filtering
 */
public class StaffManageFragment extends Fragment {

    private FragmentStaffManageBinding binding;
    private StaffManageViewModel viewModel;
    private StaffManageAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                            @Nullable Bundle savedInstanceState) {
        binding = FragmentStaffManageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(StaffManageViewModel.class);

        setupViews();
        setupRecyclerView();
        setupFab();
        observeData();
        viewModel.loadStaff();
    }

    private void setupViews() {
        // Search
        binding.etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.search(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        // Filter tabs
        binding.chipAll.setOnClickListener(v -> viewModel.filterByPosition(null));
        binding.chipVeterinarian.setOnClickListener(v -> viewModel.filterByPosition("veterinarian"));
        binding.chipReceptionist.setOnClickListener(v -> viewModel.filterByPosition("receptionist"));
        binding.chipGroomer.setOnClickListener(v -> viewModel.filterByPosition("groomer"));

        // Swipe refresh
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.loadStaff());
    }

    private void setupRecyclerView() {
        adapter = new StaffManageAdapter();
        adapter.setOnStaffClickListener(this::onStaffClick);
        adapter.setOnEditClickListener(this::onEditStaff);
        adapter.setOnToggleActiveListener(this::onToggleStaffActive);

        binding.rvStaff.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvStaff.setAdapter(adapter);
    }

    private void setupFab() {
        binding.fabAdd.setOnClickListener(v -> onAddStaff());
    }

    private void observeData() {
        viewModel.getStaffListState().observe(getViewLifecycleOwner(), state -> {
            binding.swipeRefresh.setRefreshing(false);
            if (state == null) return;

            if (state.isLoading()) {
                binding.progressBar.setVisibility(View.VISIBLE);
                binding.rvStaff.setVisibility(View.GONE);
                binding.layoutEmpty.getRoot().setVisibility(View.GONE);
            } else if (state.isSuccess()) {
                binding.progressBar.setVisibility(View.GONE);
                java.util.List<com.example.android.data.model.user.Staff> data = state.getDataOrNull();
                if (data != null && !data.isEmpty()) {
                    binding.rvStaff.setVisibility(View.VISIBLE);
                    binding.layoutEmpty.getRoot().setVisibility(View.GONE);
                    adapter.submitList(data);
                } else {
                    binding.rvStaff.setVisibility(View.GONE);
                    binding.layoutEmpty.getRoot().setVisibility(View.VISIBLE);
                }
            } else if (state.isError()) {
                binding.progressBar.setVisibility(View.GONE);
                binding.rvStaff.setVisibility(View.GONE);
                binding.layoutEmpty.getRoot().setVisibility(View.VISIBLE);
                binding.tvEmpty.setText(state.getMessage() != null ? state.getMessage() : getString(R.string.error_loading));
            }
        });
    }

    private void onStaffClick(Staff staff) {
        // Navigate to staff detail
    }

    private void onEditStaff(Staff staff) {
        // Show edit dialog
    }

    private void onToggleStaffActive(Staff staff) {
        String action = staff.isWorking() ? "tạm ngưng" : "kích hoạt";
        ConfirmDialogFragment dialog = ConfirmDialogFragment.newInstance(
                staff.isWorking() ? "Tạm ngưng nhân viên" : "Kích hoạt nhân viên",
                "Bạn có muốn " + action + " nhân viên \"" + staff.getDisplayName() + "\" không?",
                staff.isWorking() ? "Tạm ngưng" : "Kích hoạt",
                getString(R.string.cancel)
        );
        dialog.setOnConfirmListener(() -> viewModel.toggleStaffActive(staff.getId()));
        dialog.show(getChildFragmentManager(), "toggle_active");
    }

    private void onAddStaff() {
        // Navigate to add staff screen
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
