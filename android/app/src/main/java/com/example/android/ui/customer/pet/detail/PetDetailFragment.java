package com.example.android.ui.customer.pet.detail;

import android.os.Bundle;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.android.R;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.pet.Pet;
import com.example.android.data.model.pet.PetMedicalRecord;
import com.example.android.data.model.pet.Vaccination;
import com.example.android.databinding.FragmentPetDetailBinding;
import com.example.android.ui.customer.pet.appointment.create.AppointmentCreateFragment;
import com.example.android.ui.customer.pet.form.PetFormFragment;
import com.example.android.ui.customer.pet.medical_record.MedicalRecordAdapter;
import com.example.android.ui.customer.pet.vaccination.VaccinationAdapter;

import java.util.List;

/**
 * Pet Detail Fragment - Customer app
 * Shows pet info, medical records, vaccinations
 */
public class PetDetailFragment extends Fragment {

    private FragmentPetDetailBinding binding;
    private PetDetailViewModel viewModel;
    private VaccinationAdapter vaccinationAdapter;
    private MedicalRecordAdapter medicalRecordAdapter;
    private String petId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPetDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Get pet ID from arguments
        if (getArguments() != null) {
            petId = getArguments().getString("petId");
        }

        if (petId == null) {
            Toast.makeText(requireContext(), R.string.error_pet_not_found, Toast.LENGTH_SHORT).show();
            return;
        }

        viewModel = new ViewModelProvider(this).get(PetDetailViewModel.class);

        setupUI();
        setupRecyclerViews();
        setupListeners();
        observeData();

        viewModel.loadAllData(petId);
    }

    private void setupUI() {
        // Toolbar setup
        binding.toolbar.setNavigationOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });
    }

    private void setupRecyclerViews() {
        // Vaccinations list
        vaccinationAdapter = new VaccinationAdapter();
        binding.rvVaccinations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvVaccinations.setAdapter(vaccinationAdapter);

        // Medical records list
        medicalRecordAdapter = new MedicalRecordAdapter();
        binding.rvMedicalRecords.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvMedicalRecords.setAdapter(medicalRecordAdapter);
    }

    private void setupListeners() {
        // Edit button
        binding.btnEdit.setOnClickListener(v -> navigateToEditPet());

        // Book service button
        binding.btnBookService.setOnClickListener(v -> navigateToBookService());

        // Add vaccination label/button
        binding.tvAddVaccination.setOnClickListener(v -> {
            // TODO: Navigate to add vaccination
        });

        // Add medical record label/button
        binding.tvAddMedicalRecord.setOnClickListener(v -> {
            // TODO: Navigate to add medical record
        });
        
        // Edit Image FAB
        binding.fabEditImage.setOnClickListener(v -> {
            // TODO: Handle image edit
        });
    }

    private void observeData() {
        viewModel.getPetState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            if (state.isLoading()) {
                // show loading if needed (e.g. shimmering)
            } else if (state.isSuccess()) {
                Pet pet = state.getDataOrNull();
                if (pet != null) {
                    displayPetInfo(pet);
                }
            } else if (state.isError()) {
                Toast.makeText(requireContext(), state.getMessageOrNull(), Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getVaccinationsState().observe(getViewLifecycleOwner(), state -> {
            if (state != null && state.isSuccess()) {
                List<Vaccination> vaccinations = state.getDataOrNull();
                if (vaccinations != null) {
                    vaccinationAdapter.submitList(vaccinations);
                }
            }
        });

        viewModel.getMedicalRecordsState().observe(getViewLifecycleOwner(), state -> {
            if (state != null && state.isSuccess()) {
                List<PetMedicalRecord> records = state.getDataOrNull();
                if (records != null) {
                    medicalRecordAdapter.submitList(records);
                }
            }
        });

        viewModel.getDeleteResult().observe(getViewLifecycleOwner(), result -> {
            if (result != null && result) {
                Toast.makeText(requireContext(), R.string.pet_deleted, Toast.LENGTH_SHORT).show();
                navigateBack();
            }
        });
    }

    private void displayPetInfo(Pet pet) {
        // Pet image
        if (pet.hasImage()) {
            Glide.with(this)
                .load(pet.getImage())
                .placeholder(R.drawable.ic_image_placeholder)
                .into(binding.ivPetImage);
        } else {
            binding.ivPetImage.setImageResource(R.drawable.ic_pet);
        }

        // Pet name
        binding.tvPetName.setText(pet.getDisplayName());

        // Health status
        if (pet.hasHealthStatus()) {
            binding.tvHealthStatus.setText(getHealthStatusDisplay(pet.getHealthStatus()));
            binding.tvHealthStatus.setVisibility(View.VISIBLE);
        } else {
            binding.tvHealthStatus.setVisibility(View.GONE);
        }

        // Chips
        binding.chipType.setText(pet.getPetTypeName());
        binding.chipBreed.setText(pet.getPetBreedName());
        binding.chipGender.setText(pet.getGenderDisplayName());
        
        String age = pet.getAgeString();
        if (age != null && !age.isEmpty()) {
            binding.chipAge.setText(age);
            binding.chipAge.setVisibility(View.VISIBLE);
        } else {
            binding.chipAge.setVisibility(View.GONE);
        }

        if (pet.hasWeight()) {
            binding.chipWeight.setText(String.format("%.1f kg", pet.getWeight()));
            binding.chipWeight.setVisibility(View.VISIBLE);
        } else {
            binding.chipWeight.setVisibility(View.GONE);
        }

        // Color
        if (pet.getColor() != null && !pet.getColor().isEmpty()) {
            binding.tvColor.setText(pet.getColor());
            binding.layoutColor.setVisibility(View.VISIBLE);
        } else {
            binding.layoutColor.setVisibility(View.GONE);
        }

        // Notes
        if (pet.getNotes() != null && !pet.getNotes().isEmpty()) {
            binding.tvNotes.setText(pet.getNotes());
            binding.tvNotes.setVisibility(View.VISIBLE);
        } else {
            binding.tvNotes.setVisibility(View.GONE);
        }

        // Show/hide edit button based on ownership
        boolean canEdit = viewModel.canEdit();
        binding.btnEdit.setVisibility(canEdit ? View.VISIBLE : View.GONE);
        binding.fabEditImage.setVisibility(canEdit ? View.VISIBLE : View.GONE);
    }

    private String getHealthStatusDisplay(String status) {
        if (status == null) return "";
        switch (status.toLowerCase()) {
            case "good":
            case "healthy":
            case "tốt":
                return "Tốt";
            case "warning":
            case "cảnh báo":
                return "Cần theo dõi";
            case "critical":
            case "bad":
            case "nguy hiểm":
                return "Cần chăm sóc đặc biệt";
            default:
                return status;
        }
    }

    // Navigation
    private void navigateToEditPet() {
        if (getActivity() instanceof NavigationHost) {
            Bundle args = new Bundle();
            args.putString("petId", petId);
            args.putBoolean("isEdit", true);
            ((NavigationHost) getActivity()).navigateToWithArgs(new PetFormFragment(), args);
        }
    }

    private void navigateToBookService() {
        if (getActivity() instanceof NavigationHost) {
            Bundle args = new Bundle();
            args.putString("petId", petId);
            ((NavigationHost) getActivity()).navigateToWithArgs(new AppointmentCreateFragment(), args);
        }
    }

    private void navigateBack() {
        if (getActivity() != null) {
            getActivity().onBackPressed();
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

    // Navigation host interface
    public interface NavigationHost {
        void navigateTo(Fragment fragment);
        void navigateToWithArgs(Fragment fragment, Bundle args);
    }
}
