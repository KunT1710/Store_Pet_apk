package com.example.android.ui.customer.home.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.android.R;
import com.example.android.data.model.pet.Pet;
import com.example.android.core.utils.DateTimeUtils;

/**
 * Adapter for Home Pet horizontal list
 */
public class HomePetAdapter extends ListAdapter<Pet, HomePetAdapter.PetViewHolder> {

    private final OnPetClickListener listener;

    public interface OnPetClickListener {
        void onPetClick(Pet pet);
    }

    public HomePetAdapter(OnPetClickListener listener) {
        super(new PetDiffCallback());
        this.listener = listener;
    }

    @NonNull
    @Override
    public PetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_pet_horizontal, parent, false);
        return new PetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PetViewHolder holder, int position) {
        Pet pet = getItem(position);
        holder.bind(pet);
    }

    class PetViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivPet;
        private final TextView tvPetName;
        private final TextView tvPetBreed;
        private final TextView tvPetAge;
        private final View healthIndicator;

        PetViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPet = itemView.findViewById(R.id.ivPet);
            tvPetName = itemView.findViewById(R.id.tvPetName);
            tvPetBreed = itemView.findViewById(R.id.tvPetBreed);
            tvPetAge = itemView.findViewById(R.id.tvPetAge);
            healthIndicator = itemView.findViewById(R.id.healthIndicator);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onPetClick(getItem(position));
                }
            });
        }

        void bind(Pet pet) {
            tvPetName.setText(pet.getName());
            tvPetBreed.setText(pet.getPetBreedName());
            tvPetAge.setText(pet.getAgeString());

            // Load pet image
            if (pet.getImage() != null && !pet.getImage().isEmpty()) {
                Glide.with(itemView.getContext())
                    .load(pet.getImage())
                    .placeholder(R.drawable.ic_pet)
                    .circleCrop()
                    .into(ivPet);
            } else {
                ivPet.setImageResource(R.drawable.ic_pet);
            }

            // Health status indicator
            if (pet.getHealthStatus() != null) {
                healthIndicator.setVisibility(View.VISIBLE);
                switch (pet.getHealthStatus()) {
                    case "good":
                        healthIndicator.setBackgroundResource(R.drawable.bg_indicator_good);
                        break;
                    case "warning":
                        healthIndicator.setBackgroundResource(R.drawable.bg_indicator_warning);
                        break;
                    case "critical":
                        healthIndicator.setBackgroundResource(R.drawable.bg_indicator_critical);
                        break;
                    default:
                        healthIndicator.setVisibility(View.GONE);
                }
            } else {
                healthIndicator.setVisibility(View.GONE);
            }
        }
    }

    static class PetDiffCallback extends DiffUtil.ItemCallback<Pet> {
        @Override
        public boolean areItemsTheSame(@NonNull Pet oldItem, @NonNull Pet newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Pet oldItem, @NonNull Pet newItem) {
            return oldItem.getName() != null && oldItem.getName().equals(newItem.getName());
        }
    }
}
