package com.example.android.ui.customer.pet.medical_record;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.ui.UiState;
import com.example.android.data.model.pet.PetMedicalRecord;
import com.example.android.data.repository.PetRepository;

import java.util.List;

/**
 * ViewModel for Medical Record List
 */
public class MedicalRecordViewModel extends ViewModel {

    private final MutableLiveData<UiState<List<PetMedicalRecord>>> medicalRecordsState = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    private final PetRepository petRepository;

    public MedicalRecordViewModel() {
        this.petRepository = PetRepository.getInstance();
    }

    public LiveData<UiState<List<PetMedicalRecord>>> getMedicalRecordsState() {
        return medicalRecordsState;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void loadMedicalRecords(String petId) {
        medicalRecordsState.setValue(UiState.loading());
        isLoading.setValue(true);

        petRepository.getMedicalRecords(petId, new PetRepository.MedicalRecordListCallback() {
            @Override
            public void onSuccess(List<PetMedicalRecord> records) {
                isLoading.postValue(false);
                if (records == null || records.isEmpty()) {
                    medicalRecordsState.postValue(UiState.empty());
                } else {
                    medicalRecordsState.postValue(UiState.success(records));
                }
            }

            @Override
            public void onError(String message) {
                isLoading.postValue(false);
                medicalRecordsState.postValue(UiState.error(message));
            }
        });
    }

    public void refresh(String petId) {
        loadMedicalRecords(petId);
    }
}
