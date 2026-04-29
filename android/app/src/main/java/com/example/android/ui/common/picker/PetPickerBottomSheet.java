package com.example.android.ui.common.picker;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.R;
import com.example.android.base.BaseBottomSheetDialogFragment;
import com.example.android.data.model.pet.Pet;
import com.example.android.databinding.BottomSheetPetPickerBinding;
import com.example.android.ui.common.adapters.PetCheckboxAdapter;

import java.util.ArrayList;
import java.util.List;

public class PetPickerBottomSheet extends BaseBottomSheetDialogFragment {

    private BottomSheetPetPickerBinding binding;
    private PetCheckboxAdapter adapter;
    private final List<Pet> selectedPets = new ArrayList<>();
    private OnPetSelectedListener listener;

    public interface OnPetSelectedListener {
        void onPetSelected(Pet pet);
        void onAddNewPet();
    }

    public static PetPickerBottomSheet newInstance() {
        return new PetPickerBottomSheet();
    }

    public void setOnPetSelectedListener(OnPetSelectedListener listener) {
        this.listener = listener;
    }

    @Override
    protected int getLayoutResourceId() {
        return R.layout.bottom_sheet_pet_picker;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        // Khởi tạo binding từ view đã được lớp cha inflate
        binding = BottomSheetPetPickerBinding.bind(view);
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    protected void setupViews() {
        adapter = new PetCheckboxAdapter(selectedPets);
        binding.rvPets.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPets.setAdapter(adapter);

        // Load sample pets (replace with actual data)
        List<Pet> pets = getSamplePets();
        adapter.submitList(pets);
    }

    @Override
    protected void setupListeners() {
        binding.btnClose.setOnClickListener(v -> dismiss());

        binding.btnAddPet.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAddNewPet();
            }
            dismiss();
        });

        binding.btnConfirm.setOnClickListener(v -> {
            if (listener != null && !selectedPets.isEmpty()) {
                listener.onPetSelected(selectedPets.get(0));
            }
            dismiss();
        });

        adapter.setOnPetCheckedChangeListener((pet, isChecked) -> {
            if (isChecked) {
                selectedPets.clear();
                selectedPets.add(pet);
                adapter.setSingleSelection(true);
            }
            updateConfirmButton();
        });
    }

    private void updateConfirmButton() {
        binding.btnConfirm.setEnabled(!selectedPets.isEmpty());
        binding.btnConfirm.setText(selectedPets.isEmpty() ? "Chọn thú cưng" : "Xác nhận");
    }

    private List<Pet> getSamplePets() {
        // Replace with actual pet data
        return new ArrayList<>();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
