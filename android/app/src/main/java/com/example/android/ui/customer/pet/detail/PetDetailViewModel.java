package com.example.android.ui.customer.pet.detail;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.session.SessionManager;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.pet.Pet;
import com.example.android.data.model.pet.PetMedicalRecord;
import com.example.android.data.model.pet.Vaccination;
import com.example.android.data.model.review.Review;
import com.example.android.data.repository.PetRepository;
import com.example.android.data.repository.ReviewRepository;

import java.util.List;

/**
 * ViewModel for Pet Detail screen - Customer app
 */
public class PetDetailViewModel extends ViewModel {

    private final PetRepository petRepository;
    private final ReviewRepository reviewRepository;
    private final SessionManager sessionManager;

    // Pet detail state
    private final MutableLiveData<UiState<Pet>> petState = new MutableLiveData<>();
    public LiveData<UiState<Pet>> getPetState() {
        return petState;
    }

    // Medical records
    private final MutableLiveData<UiState<List<PetMedicalRecord>>> medicalRecordsState = new MutableLiveData<>();
    public LiveData<UiState<List<PetMedicalRecord>>> getMedicalRecordsState() {
        return medicalRecordsState;
    }

    // Vaccinations
    private final MutableLiveData<UiState<List<Vaccination>>> vaccinationsState = new MutableLiveData<>();
    public LiveData<UiState<List<Vaccination>>> getVaccinationsState() {
        return vaccinationsState;
    }

    // Reviews for pet services
    private final MutableLiveData<UiState<List<Review>>> reviewsState = new MutableLiveData<>();
    public LiveData<UiState<List<Review>>> getReviewsState() {
        return reviewsState;
    }

    // Loading state
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    // Delete result
    private final MutableLiveData<Boolean> deleteResult = new MutableLiveData<>();
    public LiveData<Boolean> getDeleteResult() {
        return deleteResult;
    }

    private String currentPetId;

    public PetDetailViewModel() {
        this.petRepository = PetRepository.getInstance();
        this.reviewRepository = ReviewRepository.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }

    public void loadPet(String petId) {
        this.currentPetId = petId;
        
        petState.setValue(UiState.loading());
        isLoading.setValue(true);

        petRepository.getPetById(petId, new PetRepository.PetCallback() {
            @Override
            public void onSuccess(Pet pet) {
                petState.setValue(UiState.success(pet));
                isLoading.setValue(false);
            }

            @Override
            public void onError(String message) {
                petState.setValue(UiState.error(message));
                isLoading.setValue(false);
            }
        });
    }

    public void loadMedicalRecords(String petId) {
        medicalRecordsState.setValue(UiState.loading());

        petRepository.getMedicalRecords(petId, new PetRepository.MedicalRecordListCallback() {
            @Override
            public void onSuccess(List<PetMedicalRecord> records) {
                if (records != null && !records.isEmpty()) {
                    medicalRecordsState.setValue(UiState.success(records));
                } else {
                    medicalRecordsState.setValue(UiState.empty());
                }
            }

            @Override
            public void onError(String message) {
                medicalRecordsState.setValue(UiState.error(message));
            }
        });
    }

    public void loadVaccinations(String petId) {
        vaccinationsState.setValue(UiState.loading());

        petRepository.getVaccinations(petId, new PetRepository.VaccinationListCallback() {
            @Override
            public void onSuccess(List<Vaccination> vaccinations) {
                if (vaccinations != null && !vaccinations.isEmpty()) {
                    vaccinationsState.setValue(UiState.success(vaccinations));
                } else {
                    vaccinationsState.setValue(UiState.empty());
                }
            }

            @Override
            public void onError(String message) {
                vaccinationsState.setValue(UiState.error(message));
            }
        });
    }

    public void loadReviews(String petId) {
        reviewsState.setValue(UiState.loading());

        reviewRepository.getReviewsByPet(petId, new ReviewRepository.ReviewCallback<List<Review>>() {
            @Override
            public void onSuccess(List<Review> reviews) {
                if (reviews != null && !reviews.isEmpty()) {
                    reviewsState.setValue(UiState.success(reviews));
                } else {
                    reviewsState.setValue(UiState.empty());
                }
            }

            @Override
            public void onError(String message) {
                reviewsState.setValue(UiState.error(message));
            }
        });
    }

    public void loadAllData(String petId) {
        loadPet(petId);
        loadMedicalRecords(petId);
        loadVaccinations(petId);
        loadReviews(petId);
    }

    public void deletePet(String petId, PetRepository.SimpleCallback callback) {
        petRepository.deletePet(petId, new PetRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                deleteResult.setValue(true);
                if (callback != null) {
                    callback.onSuccess();
                }
            }

            @Override
            public void onError(String message) {
                deleteResult.setValue(false);
                if (callback != null) {
                    callback.onError(message);
                }
            }
        });
    }

    public void refresh() {
        if (currentPetId != null) {
            loadAllData(currentPetId);
        }
    }

    public boolean canEdit() {
        // Customer can only edit their own pets
        Pet pet = petState.getValue() != null ? petState.getValue().getDataOrNull() : null;
        if (pet == null) return false;
        
        String currentUserId = sessionManager.getUserId();
        return pet.getCustomerId() != null && pet.getCustomerId().equals(currentUserId);
    }

    public boolean canDelete() {
        return canEdit();
    }

    public String getUserId() {
        return sessionManager.getUserId();
    }

    public String getCurrentPetId() {
        return currentPetId;
    }
}
