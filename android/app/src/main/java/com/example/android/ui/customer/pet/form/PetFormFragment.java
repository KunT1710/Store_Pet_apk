package com.example.android.ui.customer.pet.form;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.android.R;
import com.example.android.data.model.pet.Pet;
import com.example.android.data.model.pet.PetBreed;
import com.example.android.data.model.pet.PetType;
import com.example.android.databinding.FragmentPetFormBinding;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Pet Form Fragment - Add/Edit Pet - Customer app
 */
public class PetFormFragment extends Fragment {

    private FragmentPetFormBinding binding;
    private PetFormViewModel viewModel;

    private List<PetType> petTypes = new ArrayList<>();
    private List<PetBreed> petBreeds = new ArrayList<>();
    private String selectedPetTypeId;
    private String selectedBreedId;
    private String selectedGender;
    private String imageUrl;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPetFormBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(PetFormViewModel.class);

        // Get pet ID from arguments
        String petId = null;
        if (getArguments() != null) {
            petId = getArguments().getString("petId");
        }

        viewModel.init(petId);

        setupUI();
        setupListeners();
        observeData();
    }

    private void setupUI() {
        // Set title and button text based on mode
        if (viewModel.isEditMode()) {
            binding.toolbar.setTitle(getString(R.string.edit_pet));
            binding.btnSubmit.setText(R.string.update);
        } else {
            binding.toolbar.setTitle(getString(R.string.add_pet));
            binding.btnSubmit.setText(R.string.save);
        }

        // Setup gender chip group
        binding.chipGroupGender.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipMale) {
                selectedGender = "male";
            } else if (checkedId == R.id.chipFemale) {
                selectedGender = "female";
            } else {
                selectedGender = null;
            }
        });
    }

    private void setupListeners() {
        // Back button
        binding.toolbar.setNavigationOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });

        // Pet type dropdown (AutoCompleteTextView)
        binding.actvPetType.setOnItemClickListener((parent, view, position, id) -> {
            PetType type = petTypes.get(position);
            selectedPetTypeId = type.getId();
            viewModel.loadPetBreeds(type.getId());
            binding.actvBreed.setText(""); // Reset breed when type changes
            selectedBreedId = null;
        });

        // Breed dropdown (AutoCompleteTextView)
        binding.actvBreed.setOnItemClickListener((parent, view, position, id) -> {
            selectedBreedId = petBreeds.get(position).getId();
        });

        // Date of birth picker
        binding.etDateOfBirth.setOnClickListener(v -> showDatePicker());

        // Image picker
        binding.fabUploadImage.setOnClickListener(v -> pickImage());
        binding.ivPetImage.setOnClickListener(v -> pickImage());

        // Save button
        binding.btnSubmit.setOnClickListener(v -> savePet());
    }

    private void observeData() {
        viewModel.getPetTypesState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;
            if (state.isLoading()) {
                binding.progressBar.setVisibility(View.VISIBLE);
            } else if (state.isSuccess()) {
                binding.progressBar.setVisibility(View.GONE);
                List<PetType> types = state.getDataOrNull();
                if (types != null) {
                    displayPetTypes(types);
                }
            } else if (state.isError()) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), state.getMessageOrNull(), Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getPetBreedsState().observe(getViewLifecycleOwner(), state -> {
            if (state != null && state.isSuccess()) {
                petBreeds = state.getDataOrNull();
                if (petBreeds != null) {
                    displayPetBreeds(petBreeds);
                }
            }
        });

        viewModel.getCurrentPet().observe(getViewLifecycleOwner(), pet -> {
            if (pet != null) {
                populateForm(pet);
            }
        });

        viewModel.getSaveState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;
            if (state.isLoading()) {
                setLoading(true);
            } else if (state.isSuccess()) {
                setLoading(false);
                Toast.makeText(requireContext(), R.string.saved_message, Toast.LENGTH_SHORT).show();
                navigateBack();
            } else if (state.isError()) {
                setLoading(false);
                Toast.makeText(requireContext(), state.getMessageOrNull(), Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });
    }

    private void displayPetTypes(List<PetType> types) {
        petTypes = types;
        List<String> names = new ArrayList<>();
        for (PetType type : types) {
            names.add(type.getDisplayName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            names
        );
        binding.actvPetType.setAdapter(adapter);

        // Re-select type if in edit mode
        if (selectedPetTypeId != null) {
            for (int i = 0; i < types.size(); i++) {
                if (types.get(i).getId().equals(selectedPetTypeId)) {
                    binding.actvPetType.setText(types.get(i).getDisplayName(), false);
                    break;
                }
            }
        }
    }

    private void displayPetBreeds(List<PetBreed> breeds) {
        this.petBreeds = breeds;
        List<String> names = new ArrayList<>();
        for (PetBreed breed : breeds) {
            names.add(breed.getDisplayName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            names
        );
        binding.actvBreed.setAdapter(adapter);

        // Re-select breed if in edit mode
        if (selectedBreedId != null) {
            for (int i = 0; i < breeds.size(); i++) {
                if (breeds.get(i).getId().equals(selectedBreedId)) {
                    binding.actvBreed.setText(breeds.get(i).getDisplayName(), false);
                    break;
                }
            }
        }
    }

    private void populateForm(Pet pet) {
        binding.etPetName.setText(pet.getName());
        selectedPetTypeId = pet.getPetTypeId();
        selectedBreedId = pet.getPetBreedId();
        selectedGender = pet.getGender();

        // Select gender chip
        if ("male".equals(selectedGender)) {
            binding.chipMale.setChecked(true);
        } else if ("female".equals(selectedGender)) {
            binding.chipFemale.setChecked(true);
        }

        // Date of birth
        if (pet.getDateOfBirth() != null && !pet.getDateOfBirth().isEmpty()) {
            binding.etDateOfBirth.setText(pet.getDateOfBirth());
        }

        // Weight
        if (pet.getWeight() != null && pet.getWeight() > 0) {
            binding.etWeight.setText(String.valueOf(pet.getWeight()));
        }

        // Color
        if (pet.getColor() != null) {
            binding.etColor.setText(pet.getColor());
        }

        // Notes
        if (pet.getNotes() != null) {
            binding.etNotes.setText(pet.getNotes());
        }

        // Image
        if (pet.hasImage()) {
            imageUrl = pet.getImage();
            Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.ic_pet)
                .circleCrop()
                .into(binding.ivPetImage);
        }

        // Load breeds for the selected type
        if (selectedPetTypeId != null) {
            viewModel.loadPetBreeds(selectedPetTypeId);
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            requireContext(),
            (view, year, month, dayOfMonth) -> {
                String date = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                binding.etDateOfBirth.setText(date);
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void pickImage() {
        Toast.makeText(requireContext(), "Chụp hoặc chọn ảnh từ thư viện", Toast.LENGTH_SHORT).show();
    }

    private void savePet() {
        String name = binding.etPetName.getText().toString().trim();
        String dateOfBirth = binding.etDateOfBirth.getText().toString().trim();
        String weightStr = binding.etWeight.getText().toString().trim();
        String color = binding.etColor.getText().toString().trim();
        String notes = binding.etNotes.getText().toString().trim();

        if (name.isEmpty()) {
            binding.tilPetName.setError(getString(R.string.error_name_required));
            return;
        } else {
            binding.tilPetName.setError(null);
        }

        Double weight = null;
        if (!weightStr.isEmpty()) {
            try {
                weight = Double.parseDouble(weightStr);
            } catch (NumberFormatException e) {
                // Ignore
            }
        }

        PetFormViewModel.PetFormData formData = new PetFormViewModel.PetFormData();
        formData.name = name;
        formData.petTypeId = selectedPetTypeId;
        formData.breedId = selectedBreedId;
        formData.gender = selectedGender;
        formData.dateOfBirth = dateOfBirth;
        formData.weight = weight;
        formData.color = color;
        formData.notes = notes;
        formData.imageUrl = imageUrl;

        viewModel.savePet(formData);
    }

    private void setLoading(boolean loading) {
        binding.btnSubmit.setEnabled(!loading);
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void navigateBack() {
        if (getActivity() != null) {
            getActivity().onBackPressed();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
