package com.example.android.ui.customer.pet.list;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.session.SessionManager;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.pet.Pet;
import com.example.android.data.repository.PetRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for Pet List screen - Customer app
 */
public class PetListViewModel extends ViewModel {

    private final PetRepository petRepository;
    private final SessionManager sessionManager;

    // Pet list state
    private final MutableLiveData<UiState<List<Pet>>> petsState = new MutableLiveData<>();
    public LiveData<UiState<List<Pet>>> getPetsState() {
        return petsState;
    }

    // Current user's pets
    private List<Pet> currentPets;

    public PetListViewModel() {
        this.petRepository = PetRepository.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }

    public void loadPets() {
        petsState.setValue(UiState.loading());

        petRepository.getMyPets(new PetRepository.PetListCallback() {
            @Override
            public void onSuccess(List<Pet> pets) {
                currentPets = new ArrayList<>(pets);
                petsState.setValue(UiState.success(currentPets));
            }

            @Override
            public void onError(String message) {
                petsState.setValue(UiState.error(message));
            }
        });
    }

    public void refresh() {
        loadPets();
    }

    public void deletePet(String petId, PetRepository.SimpleCallback callback) {
        petRepository.deletePet(petId, new PetRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                // Remove from list
                if (currentPets != null) {
                    currentPets.removeIf(pet -> pet.getId().equals(petId));
                    petsState.setValue(UiState.success(new ArrayList<>(currentPets)));
                }
                if (callback != null) {
                    callback.onSuccess();
                }
            }

            @Override
            public void onError(String message) {
                if (callback != null) {
                    callback.onError(message);
                }
            }
        });
    }

    public int getPetCount() {
        return currentPets != null ? currentPets.size() : 0;
    }

    public boolean isEmpty() {
        return getPetCount() == 0;
    }
}
