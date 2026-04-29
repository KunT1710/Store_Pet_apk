package com.example.android.ui.customer.pet.medical_record;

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
import com.example.android.databinding.FragmentMedicalRecordListBinding;

import java.util.List;

/**
 * Medical Record List Fragment - displays pet's medical history
 */
public class MedicalRecordListFragment extends Fragment {

    private FragmentMedicalRecordListBinding binding;
    private MedicalRecordViewModel viewModel;
    private MedicalRecordAdapter adapter;

    private String petId;

    public static MedicalRecordListFragment newInstance(String petId) {
        MedicalRecordListFragment fragment = new MedicalRecordListFragment();
        Bundle args = new Bundle();
        args.putString("pet_id", petId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            petId = getArguments().getString("pet_id");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMedicalRecordListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(MedicalRecordViewModel.class);

        setupViews();
        setupRecyclerView();
        observeData();

        if (petId != null && !petId.isEmpty()) {
            viewModel.loadMedicalRecords(petId);
        }
    }

    private void setupViews() {
        // Back button
        binding.toolbar.setNavigationOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());

        // Swipe to refresh
        binding.swipeRefresh.setOnRefreshListener(() -> {
            if (petId != null && !petId.isEmpty()) {
                viewModel.refresh(petId);
            } else {
                binding.swipeRefresh.setRefreshing(false);
            }
        });
    }

    private void setupRecyclerView() {
        adapter = new MedicalRecordAdapter();
        adapter.setOnMedicalRecordClickListener(this::onMedicalRecordClick);

        binding.rvMedicalRecords.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvMedicalRecords.setAdapter(adapter);
    }

    private void observeData() {
        viewModel.getMedicalRecordsState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;
            
            binding.swipeRefresh.setRefreshing(false);

            if (state.isLoading()) {
                binding.progressBar.setVisibility(View.VISIBLE);
                binding.rvMedicalRecords.setVisibility(View.GONE);
                binding.layoutEmpty.setVisibility(View.GONE);
            } else if (state.isSuccess()) {
                binding.progressBar.setVisibility(View.GONE);
                List<com.example.android.data.model.pet.PetMedicalRecord> data = state.getDataOrNull();
                if (data != null && !data.isEmpty()) {
                    binding.rvMedicalRecords.setVisibility(View.VISIBLE);
                    binding.layoutEmpty.setVisibility(View.GONE);
                    adapter.submitList(data);
                } else {
                    showEmpty(getString(R.string.no_medical_records));
                }
            } else if (state.isError()) {
                binding.progressBar.setVisibility(View.GONE);
                showEmpty(state.getMessageOrNull());
            } else if (state.isEmpty()) {
                binding.progressBar.setVisibility(View.GONE);
                showEmpty(getString(R.string.no_medical_records));
            }
        });
    }

    private void showEmpty(String message) {
        binding.rvMedicalRecords.setVisibility(View.GONE);
        binding.layoutEmpty.setVisibility(View.VISIBLE);
        binding.tvEmpty.setText(message != null ? message : getString(R.string.no_medical_records));
    }

    private void onMedicalRecordClick(com.example.android.data.model.pet.PetMedicalRecord record) {
        // Navigate to medical record detail
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
