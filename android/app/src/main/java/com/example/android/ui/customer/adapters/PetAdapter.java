package com.example.android.ui.customer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.R;
import com.example.android.data.model.pet.Pet;
import com.example.android.databinding.ItemPetBinding;

/**
 * Pet Adapter - Hiển thị danh sách thú cưng
 */
public class PetAdapter extends ListAdapter<Pet, PetAdapter.PetViewHolder> {

    private OnPetClickListener listener;

    public interface OnPetClickListener {
        void onPetClick(Pet pet);
        void onPetEditClick(Pet pet);
        void onPetDeleteClick(Pet pet);
    }

    public PetAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<Pet> DIFF_CALLBACK = new DiffUtil.ItemCallback<Pet>() {
        @Override
        public boolean areItemsTheSame(@NonNull Pet oldItem, @NonNull Pet newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Pet oldItem, @NonNull Pet newItem) {
            return oldItem.getName().equals(newItem.getName()) &&
                   oldItem.getPetTypeName().equals(newItem.getPetTypeName());
        }
    };

    public void setOnPetClickListener(OnPetClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public PetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPetBinding binding = ItemPetBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PetViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PetViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class PetViewHolder extends RecyclerView.ViewHolder {
        private final ItemPetBinding binding;

        PetViewHolder(ItemPetBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Pet pet) {
            binding.tvPetName.setText(pet.getDisplayName());
            
            // Pet info: Type • Breed • Gender
            StringBuilder info = new StringBuilder(pet.getPetTypeName());
            String breedName = pet.getPetBreedName();
            if (breedName != null && !breedName.isEmpty()) {
                if (info.length() > 0) info.append(" • ");
                info.append(breedName);
            }
            
            String gender = pet.getGenderDisplayName();
            if (info.length() > 0) info.append(" • ");
            info.append(gender);
            
            binding.tvPetInfo.setText(info.toString());

            // Health status
            String healthStatus = pet.getHealthStatus();
            if (healthStatus != null) {
                switch (healthStatus.toLowerCase()) {
                    case "good":
                        binding.tvHealthStatus.setText("Khỏe mạnh");
                        binding.tvHealthStatus.setBackgroundResource(R.drawable.bg_badge_success);
                        break;
                    case "fair":
                        binding.tvHealthStatus.setText("Trung bình");
                        binding.tvHealthStatus.setBackgroundResource(R.drawable.bg_badge_warning);
                        break;
                    case "poor":
                        binding.tvHealthStatus.setText("Cần chú ý");
                        binding.tvHealthStatus.setBackgroundResource(R.drawable.bg_badge_discount);
                        break;
                    default:
                        binding.tvHealthStatus.setText(healthStatus);
                        binding.tvHealthStatus.setBackgroundResource(R.drawable.bg_badge_success);
                }
            }

            // Click listeners
            if (listener != null) {
                binding.getRoot().setOnClickListener(v -> listener.onPetClick(pet));
            }
        }
    }
}
