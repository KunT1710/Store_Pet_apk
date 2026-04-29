package com.example.android.ui.customer.pet.form;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.session.SessionManager;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.pet.Pet;
import com.example.android.data.model.pet.PetType;
import com.example.android.data.model.pet.PetBreed;
import com.example.android.data.repository.PetRepository;

import java.util.List;

/**
 * ViewModel for Pet Form screen (Add/Edit Pet) - Customer app
 */
public class PetFormViewModel extends ViewModel {

    private final PetRepository petRepository;
    private final SessionManager sessionManager;

    // Form state
    private final MutableLiveData<UiState<Pet>> saveState = new MutableLiveData<>();
    public LiveData<UiState<Pet>> getSaveState() {
        return saveState;
    }

    // Pet types for dropdown
    private final MutableLiveData<UiState<List<PetType>>> petTypesState = new MutableLiveData<>();
    public LiveData<UiState<List<PetType>>> getPetTypesState() {
        return petTypesState;
    }

    // Pet breeds for dropdown (filtered by type)
    private final MutableLiveData<UiState<List<PetBreed>>> petBreedsState = new MutableLiveData<>();
    public LiveData<UiState<List<PetBreed>>> getPetBreedsState() {
        return petBreedsState;
    }

    // Loading state
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    // Current pet (for edit mode)
    private final MutableLiveData<Pet> currentPet = new MutableLiveData<>();
    public LiveData<Pet> getCurrentPet() {
        return currentPet;
    }

    // Form data
    private String petId;
    private boolean isEditMode = false;
    private String selectedPetTypeId;
    private String selectedBreedId;

    public PetFormViewModel() {
        this.petRepository = PetRepository.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }

    public void init(String petId) {
        this.petId = petId;
        this.isEditMode = petId != null && !petId.isEmpty();

        if (isEditMode) {
            loadPet(petId);
        }
        loadPetTypes();
    }

    private void loadPet(String petId) {
        isLoading.setValue(true);

        petRepository.getPetById(petId, new PetRepository.PetCallback() {
            @Override
            public void onSuccess(Pet pet) {
                currentPet.setValue(pet);
                selectedPetTypeId = pet.getPetTypeId();
                selectedBreedId = pet.getPetBreedId();
                isLoading.setValue(false);
            }

            @Override
            public void onError(String message) {
                isLoading.setValue(false);
                saveState.setValue(UiState.error(message));
            }
        });
    }

    public void loadPetTypes() {
        petTypesState.setValue(UiState.loading());

        petRepository.getPetTypes(new PetRepository.PetTypeListCallback() {
            @Override
            public void onSuccess(List<PetType> types) {
                petTypesState.setValue(UiState.success(types));
            }

            @Override
            public void onError(String message) {
                petTypesState.setValue(UiState.error(message));
            }
        });
    }

    public void loadPetBreeds(String petTypeId) {
        this.selectedPetTypeId = petTypeId;
        petBreedsState.setValue(UiState.loading());

        petRepository.getPetBreeds(petTypeId, new PetRepository.PetBreedListCallback() {
            @Override
            public void onSuccess(List<PetBreed> breeds) {
                petBreedsState.setValue(UiState.success(breeds));
            }

            @Override
            public void onError(String message) {
                petBreedsState.setValue(UiState.error(message));
            }
        });
    }

    public void savePet(PetFormData formData) {
        // Validation
        String validationError = validateForm(formData);
        if (validationError != null) {
            saveState.setValue(UiState.error(validationError));
            return;
        }

        saveState.setValue(UiState.loading());
        isLoading.setValue(true);

        if (isEditMode) {
            updatePet(formData);
        } else {
            createPet(formData);
        }
    }

    private void createPet(PetFormData formData) {
        String customerId = sessionManager.getUserId();
        if (customerId == null) {
            saveState.setValue(UiState.error("Vui lòng đăng nhập"));
            isLoading.setValue(false);
            return;
        }

        // Prepare pet object
        Pet pet = new Pet();
        pet.setCustomerId(customerId);
        pet.setName(formData.name);
        pet.setPetTypeId(formData.petTypeId);
        pet.setPetBreedId(formData.breedId);
        pet.setGender(formData.gender);
        pet.setDateOfBirth(formData.dateOfBirth);
        pet.setWeight(formData.weight);
        pet.setColor(formData.color);
        pet.setHealthStatus(formData.healthStatus);
        pet.setNotes(formData.notes);
        pet.setImage(formData.imageUrl);

        petRepository.createPet(pet, new PetRepository.PetCallback() {
            @Override
            public void onSuccess(Pet createdPet) {
                saveState.setValue(UiState.success(createdPet));
                isLoading.setValue(false);
            }

            @Override
            public void onError(String message) {
                saveState.setValue(UiState.error(message));
                isLoading.setValue(false);
            }
        });
    }

    private void updatePet(PetFormData formData) {
        // Prepare pet object
        Pet pet = new Pet();
        pet.setId(petId);
        pet.setName(formData.name);
        pet.setPetTypeId(formData.petTypeId);
        pet.setPetBreedId(formData.breedId);
        pet.setGender(formData.gender);
        pet.setDateOfBirth(formData.dateOfBirth);
        pet.setWeight(formData.weight);
        pet.setColor(formData.color);
        pet.setHealthStatus(formData.healthStatus);
        pet.setNotes(formData.notes);
        pet.setImage(formData.imageUrl);

        petRepository.updatePet(petId, pet, new PetRepository.PetCallback() {
            @Override
            public void onSuccess(Pet updatedPet) {
                saveState.setValue(UiState.success(updatedPet));
                isLoading.setValue(false);
            }

            @Override
            public void onError(String message) {
                saveState.setValue(UiState.error(message));
                isLoading.setValue(false);
            }
        });
    }

    private String validateForm(PetFormData formData) {
        if (formData.name == null || formData.name.trim().isEmpty()) {
            return "Vui lòng nhập tên thú cưng";
        }
        if (formData.petTypeId == null || formData.petTypeId.isEmpty()) {
            return "Vui lòng chọn loại thú cưng";
        }
        if (formData.gender == null || formData.gender.isEmpty()) {
            return "Vui lòng chọn giới tính";
        }
        return null;
    }

    public boolean isEditMode() {
        return isEditMode;
    }

    public String getSelectedPetTypeId() {
        return selectedPetTypeId;
    }

    public String getSelectedBreedId() {
        return selectedBreedId;
    }

    // Form data class
    public static class PetFormData {
        public String name;
        public String petTypeId;
        public String breedId;
        public String gender;
        public String dateOfBirth;
        public Double weight;
        public String color;
        public String healthStatus;
        public String notes;
        public String imageUrl;

        public PetFormData() {}

        public static PetFormData fromPet(Pet pet) {
            PetFormData data = new PetFormData();
            data.name = pet.getName();
            data.petTypeId = pet.getPetTypeId();
            data.breedId = pet.getPetBreedId();
            data.gender = pet.getGender();
            data.dateOfBirth = pet.getDateOfBirth();
            data.weight = pet.getWeight();
            data.color = pet.getColor();
            data.healthStatus = pet.getHealthStatus();
            data.notes = pet.getNotes();
            data.imageUrl = pet.getImage();
            return data;
        }
    }
}
