package com.example.android.ui.customer.pet.vaccination;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.ui.UiState;
import com.example.android.data.model.pet.Vaccination;
import com.example.android.data.repository.PetRepository;

import java.util.List;

/**
 * ViewModel for Vaccination List screen - Customer app
 */
public class VaccinationListViewModel extends ViewModel {

    private final PetRepository petRepository;

    private final MutableLiveData<UiState<List<Vaccination>>> vaccinationsState = new MutableLiveData<>();
    public LiveData<UiState<List<Vaccination>>> getVaccinationsState() {
        return vaccinationsState;
    }

    private String petId;

    public VaccinationListViewModel() {
        this.petRepository = PetRepository.getInstance();
    }

    public void init(String petId) {
        this.petId = petId;
    }

    public void loadVaccinations() {
        if (petId == null) {
            vaccinationsState.setValue(UiState.error("Không tìm thấy thú cưng"));
            return;
        }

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

    public void refresh() {
        loadVaccinations();
    }

    public String getPetId() {
        return petId;
    }
}
