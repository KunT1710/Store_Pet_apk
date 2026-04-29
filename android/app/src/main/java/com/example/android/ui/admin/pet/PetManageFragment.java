package com.example.android.ui.admin.pet;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.databinding.FragmentPetManageBinding;

public class PetManageFragment extends Fragment {

    private FragmentPetManageBinding binding;
    private PetManageViewModel viewModel;
    private PetManageAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPetManageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new androidx.lifecycle.ViewModelProvider(this).get(PetManageViewModel.class);

        setupRecyclerView();
        setupFab();
        observeViewModel();
        loadData();
    }

    private void setupRecyclerView() {
        adapter = new PetManageAdapter(pet -> {});
        binding.rvPets.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPets.setAdapter(adapter);
    }

    private void setupFab() {
        binding.fabAdd.setOnClickListener(v -> {});
    }

    private void observeViewModel() {
        viewModel.getPets().observe(getViewLifecycleOwner(), pets -> {
            adapter.submitList(pets);
            binding.layoutEmpty.getRoot().setVisibility(pets == null || pets.isEmpty() ? View.VISIBLE : View.GONE);
            binding.rvPets.setVisibility(pets == null || pets.isEmpty() ? View.GONE : View.VISIBLE);
        });
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading ->
                binding.layoutLoading.getRoot().setVisibility(isLoading ? View.VISIBLE : View.GONE));
        viewModel.getStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats != null) binding.tvTotalPets.setText(String.valueOf(stats.total));
        });
    }

    private void loadData() {
        viewModel.loadPets();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
