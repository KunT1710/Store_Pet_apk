package com.example.android.ui.admin.pet;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.R;
import com.example.android.data.model.pet.Pet;
import com.example.android.databinding.ItemPetManageBinding;

public class PetManageAdapter extends ListAdapter<Pet, PetManageAdapter.PetViewHolder> {
    private final OnPetClickListener listener;
    public interface OnPetClickListener { void onPetClick(Pet pet); }
    public PetManageAdapter(OnPetClickListener listener) { super(DIFF_CALLBACK); this.listener = listener; }

    private static final DiffUtil.ItemCallback<Pet> DIFF_CALLBACK = new DiffUtil.ItemCallback<Pet>() {
        @Override public boolean areItemsTheSame(@NonNull Pet oldItem, @NonNull Pet newItem) { return oldItem.getId().equals(newItem.getId()); }
        @Override public boolean areContentsTheSame(@NonNull Pet oldItem, @NonNull Pet newItem) { 
            return oldItem.getName().equals(newItem.getName()) && 
                   oldItem.getUpdatedAt().equals(newItem.getUpdatedAt());
        }
    };

    @NonNull @Override
    public PetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new PetViewHolder(ItemPetManageBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull PetViewHolder holder, int position) { holder.bind(getItem(position)); }

    class PetViewHolder extends RecyclerView.ViewHolder {
        private final ItemPetManageBinding binding;
        PetViewHolder(ItemPetManageBinding binding) { super(binding.getRoot()); this.binding = binding; }
        void bind(Pet pet) {
            binding.tvName.setText(pet.getName());
            binding.tvInfo.setText(pet.getPetTypeName() + " - " + pet.getPetBreedName());
            binding.getRoot().setOnClickListener(v -> { if (listener != null) listener.onPetClick(pet); });
        }
    }
}
