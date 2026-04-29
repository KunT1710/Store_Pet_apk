package com.example.android.ui.admin.customer;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.R;
import com.example.android.data.model.pet.Pet;
import com.example.android.databinding.ItemPetManageBinding;

public class CustomerPetAdapter extends ListAdapter<Pet, CustomerPetAdapter.PetViewHolder> {
    public CustomerPetAdapter() { super(DIFF_CALLBACK); }

    private static final DiffUtil.ItemCallback<Pet> DIFF_CALLBACK = new DiffUtil.ItemCallback<Pet>() {
        @Override
        public boolean areItemsTheSame(@NonNull Pet oldItem, @NonNull Pet newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Pet oldItem, @NonNull Pet newItem) {
            return oldItem.getName() != null && oldItem.getName().equals(newItem.getName()) &&
                   oldItem.getPetTypeId() != null && oldItem.getPetTypeId().equals(newItem.getPetTypeId());
        }
    };

    @NonNull @Override
    public PetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int v) {
        return new PetViewHolder(ItemPetManageBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override public void onBindViewHolder(@NonNull PetViewHolder h, int p) { h.bind(getItem(p)); }

    static class PetViewHolder extends RecyclerView.ViewHolder {
        private final ItemPetManageBinding binding;
        PetViewHolder(ItemPetManageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        void bind(Pet pet) {
            binding.tvName.setText(pet.getDisplayName());
            binding.tvInfo.setText(pet.getFullBreedName());
        }
    }
}
