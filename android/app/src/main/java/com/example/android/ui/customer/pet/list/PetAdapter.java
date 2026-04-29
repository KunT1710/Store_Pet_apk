package com.example.android.ui.customer.pet.list;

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

/**
 * Adapter for Pet List - Customer app
 */
public class PetAdapter extends ListAdapter<Pet, PetAdapter.PetViewHolder> {

    private final OnPetClickListener listener;

    public interface OnPetClickListener {
        void onPetClick(Pet pet);
    }

    public PetAdapter(OnPetClickListener listener) {
        super(new PetDiffCallback());
        this.listener = listener;
    }

    @NonNull
    @Override
    public PetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_pet, parent, false);
        return new PetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PetViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class PetViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivPetImage;
        private final TextView tvPetName;
        private final TextView tvPetInfo;
        private final TextView tvHealthStatus;

        PetViewHolder(@NonNull View itemView) {
            super(itemView);
            // Ánh xạ ID theo file item_pet.xml của bạn
            ivPetImage = itemView.findViewById(R.id.ivPetImage);
            tvPetName = itemView.findViewById(R.id.tvPetName);
            tvPetInfo = itemView.findViewById(R.id.tvPetInfo);
            tvHealthStatus = itemView.findViewById(R.id.tvHealthStatus);

            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onPetClick(getItem(pos));
                }
            });
        }

        void bind(Pet pet) {
            tvPetName.setText(pet.getDisplayName());
            
            // Kết hợp thông tin: Loại - Giống - Giới tính
            StringBuilder info = new StringBuilder();
            String typeName = pet.getPetTypeName();
            String breedName = pet.getPetBreedName();
            String genderName = pet.getGenderDisplayName();

            if (!typeName.isEmpty()) info.append(typeName);
            if (!breedName.isEmpty()) {
                if (info.length() > 0) info.append(" • ");
                info.append(breedName);
            }
            if (genderName != null && !genderName.isEmpty()) {
                if (info.length() > 0) info.append(" • ");
                info.append(genderName);
            }
            tvPetInfo.setText(info.toString());

            // Load ảnh
            Glide.with(itemView.getContext())
                .load(pet.getImage())
                .placeholder(R.drawable.ic_pet)
                .error(R.drawable.ic_pet)
                .circleCrop()
                .into(ivPetImage);

            // Trạng thái sức khỏe
            if (pet.hasHealthStatus()) {
                tvHealthStatus.setVisibility(View.VISIBLE);
                tvHealthStatus.setText(pet.getHealthStatus());
                setHealthBadgeStyle(pet.getHealthStatus());
            } else {
                tvHealthStatus.setVisibility(View.GONE);
            }
        }

        private void setHealthBadgeStyle(String status) {
            String lowerStatus = status.toLowerCase();
            int bgRes;
            if (lowerStatus.contains("khỏe") || lowerStatus.contains("good") || lowerStatus.contains("healthy")) {
                bgRes = R.drawable.bg_badge_success;
            } else if (lowerStatus.contains("trung bình") || lowerStatus.contains("fair") || lowerStatus.contains("warning")) {
                bgRes = R.drawable.bg_badge_warning;
            } else {
                bgRes = R.drawable.bg_badge_error;
            }
            tvHealthStatus.setBackgroundResource(bgRes);
        }
    }

    static class PetDiffCallback extends DiffUtil.ItemCallback<Pet> {
        @Override
        public boolean areItemsTheSame(@NonNull Pet oldItem, @NonNull Pet newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Pet oldItem, @NonNull Pet newItem) {
            return oldItem.getName().equals(newItem.getName()) && 
                   (oldItem.getHealthStatus() == null ? newItem.getHealthStatus() == null : oldItem.getHealthStatus().equals(newItem.getHealthStatus())) &&
                   (oldItem.getImage() == null ? newItem.getImage() == null : oldItem.getImage().equals(newItem.getImage()));
        }
    }
}
