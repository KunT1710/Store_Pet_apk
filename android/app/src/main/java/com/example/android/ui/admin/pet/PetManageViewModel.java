package com.example.android.ui.admin.pet;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.data.model.pet.Pet;

import java.util.ArrayList;
import java.util.List;

public class PetManageViewModel extends ViewModel {
    private final MutableLiveData<List<Pet>> pets = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<PetStats> stats = new MutableLiveData<>();

    public LiveData<List<Pet>> getPets() { return pets; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<PetStats> getStats() { return stats; }

    public void loadPets() {
        isLoading.setValue(true);
        new android.os.Handler().postDelayed(() -> {
            List<Pet> mockPets = generateMockPets();
            pets.setValue(mockPets);
            stats.setValue(new PetStats(mockPets.size()));
            isLoading.setValue(false);
        }, 500);
    }

    private List<Pet> generateMockPets() {
        List<Pet> petsList = new ArrayList<>();
        String[] names = {"Buddy", "Max", "Luna", "Charlie", "Bella"};
        String[] types = {"Chó", "Chó", "Mèo", "Chó", "Mèo"};
        String[] breeds = {"Golden Retriever", "Poodle", "Persian", "Beagle", "Siamese"};

        for (int i = 0; i < names.length; i++) {
            Pet pet = new Pet();
            pet.setId("PET" + (i + 1));
            pet.setName(names[i]);
            pet.setPetTypeId(types[i]);
            pet.setPetBreedId(breeds[i]);
            petsList.add(pet);
        }
        return petsList;
    }

    public static class PetStats {
        public final int total;
        public PetStats(int total) { this.total = total; }
    }
}
