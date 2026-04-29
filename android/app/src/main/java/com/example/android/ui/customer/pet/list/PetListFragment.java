package com.example.android.ui.customer.pet.list;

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
import com.example.android.data.model.pet.Pet;
import com.example.android.databinding.FragmentPetListBinding;
import com.example.android.ui.customer.pet.detail.PetDetailFragment;
import com.example.android.ui.customer.pet.form.PetFormFragment;

import java.util.List;

/**
 * Pet List Fragment - Customer app
 * Shows user's pets with add/edit/delete functionality
 */
public class PetListFragment extends Fragment {

    private FragmentPetListBinding binding;
    private PetListViewModel viewModel;
    private PetAdapter petAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPetListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(PetListViewModel.class);
        
        setupUI();
        setupRecyclerView();
        setupListeners();
        observeData();
        
        viewModel.loadPets();
    }

    private void setupUI() {
        // Toolbar
        binding.toolbar.setNavigationIcon(R.drawable.ic_back);
        binding.toolbar.setNavigationOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });

        // FAB and Empty State button
        binding.fabAddPet.setOnClickListener(v -> navigateToAddPet());
        binding.btnAddFirstPet.setOnClickListener(v -> navigateToAddPet());

        // Search
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Future implementation: filter pet list
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupRecyclerView() {
        petAdapter = new PetAdapter(pet -> navigateToPetDetail(pet.getId()));

        binding.rvPets.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPets.setAdapter(petAdapter);
    }

    private void setupListeners() {
        // Additional listeners if needed
    }

    private void observeData() {
        viewModel.getPetsState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            if (state.isLoading()) {
                binding.progressBar.setVisibility(View.VISIBLE);
                binding.rvPets.setVisibility(View.GONE);
                binding.emptyState.setVisibility(View.GONE);
            } else if (state.isSuccess()) {
                binding.progressBar.setVisibility(View.GONE);
                List<Pet> pets = state.getDataOrNull();
                if (pets != null && !pets.isEmpty()) {
                    binding.rvPets.setVisibility(View.VISIBLE);
                    binding.emptyState.setVisibility(View.GONE);
                    petAdapter.submitList(pets);
                } else {
                    binding.rvPets.setVisibility(View.GONE);
                    binding.emptyState.setVisibility(View.VISIBLE);
                }
            } else if (state.isError()) {
                binding.progressBar.setVisibility(View.GONE);
                binding.rvPets.setVisibility(View.GONE);
                binding.emptyState.setVisibility(View.VISIBLE);
                // In a real app, we might show a toast or a specific error layout
            }
        });
    }

    // Navigation
    private void navigateToPetDetail(String petId) {
        if (getActivity() instanceof NavigationHost) {
            Bundle args = new Bundle();
            args.putString("petId", petId);
            ((NavigationHost) getActivity()).navigateToWithArgs(new PetDetailFragment(), args);
        }
    }

    private void navigateToAddPet() {
        if (getActivity() instanceof NavigationHost) {
            ((NavigationHost) getActivity()).navigateTo(new PetFormFragment());
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        viewModel.loadPets(); // Refresh data on resume
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // Navigation host interface
    public interface NavigationHost {
        void navigateTo(Fragment fragment);
        void navigateToWithArgs(Fragment fragment, Bundle args);
    }
}
