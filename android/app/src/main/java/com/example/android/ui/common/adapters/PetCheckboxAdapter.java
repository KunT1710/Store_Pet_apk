package com.example.android.ui.common.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.data.model.pet.Pet;
import com.example.android.databinding.ItemPetCheckboxBinding;

import java.util.List;

public class PetCheckboxAdapter extends ListAdapter<Pet, PetCheckboxAdapter.ViewHolder> {

    private final List<Pet> selectedPets;
    private OnPetCheckedChangeListener listener;
    private boolean isSingleSelection = false;

    public interface OnPetCheckedChangeListener {
        void onPetCheckedChange(Pet pet, boolean isChecked);
    }

    public PetCheckboxAdapter(List<Pet> selectedPets) {
        super(DIFF_CALLBACK);
        this.selectedPets = selectedPets;
    }

    private static final DiffUtil.ItemCallback<Pet> DIFF_CALLBACK = new DiffUtil.ItemCallback<Pet>() {
        @Override
        public boolean areItemsTheSame(@NonNull Pet oldItem, @NonNull Pet newItem) {
            if (oldItem.getId() == null || newItem.getId() == null) return false;
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Pet oldItem, @NonNull Pet newItem) {
            return oldItem.getName().equals(newItem.getName()) &&
                   oldItem.getPetTypeId().equals(newItem.getPetTypeId());
        }
    };

    public void setOnPetCheckedChangeListener(OnPetCheckedChangeListener listener) {
        this.listener = listener;
    }

    public void setSingleSelection(boolean singleSelection) {
        this.isSingleSelection = singleSelection;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPetCheckboxBinding binding = ItemPetCheckboxBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pet pet = getItem(position);
        holder.bind(pet);
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemPetCheckboxBinding binding;

        ViewHolder(ItemPetCheckboxBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Pet pet) {
            binding.tvPetName.setText(pet.getName());
            binding.tvPetInfo.setText(pet.getPetTypeName() + " • " + pet.getGenderDisplayName());

            // Load pet image if available
            if (pet.getImage() != null && !pet.getImage().isEmpty()) {
                // Use Glide or Coil to load image
                // Glide.with(binding.ivPetImage).load(pet.getImage()).into(binding.ivPetImage);
            }

            // Check if pet is selected
            binding.cbPet.setChecked(selectedPets.contains(pet));

            binding.cbPet.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) {
                    listener.onPetCheckedChange(pet, isChecked);
                }
            });

            binding.getRoot().setOnClickListener(v -> {
                binding.cbPet.setChecked(!binding.cbPet.isChecked());
            });
        }
    }
}
