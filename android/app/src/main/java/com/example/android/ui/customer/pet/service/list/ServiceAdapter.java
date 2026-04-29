package com.example.android.ui.customer.pet.service.list;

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
import com.example.android.data.model.service.Service;

import java.util.Locale;

/**
 * Adapter for Service List - Customer app
 */
public class ServiceAdapter extends ListAdapter<Service, ServiceAdapter.ServiceViewHolder> {

    private final OnServiceClickListener listener;

    public interface OnServiceClickListener {
        void onServiceClick(Service service);
    }

    public ServiceAdapter(OnServiceClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Service> DIFF_CALLBACK = new DiffUtil.ItemCallback<Service>() {
        @Override
        public boolean areItemsTheSame(@NonNull Service oldItem, @NonNull Service newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Service oldItem, @NonNull Service newItem) {
            return (oldItem.getName() != null && oldItem.getName().equals(newItem.getName())) &&
                   oldItem.getBasePrice() == newItem.getBasePrice() &&
                   oldItem.getAverageRating() == newItem.getAverageRating();
        }
    };

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Corrected layout name to item_service
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_service, parent, false);
        return new ServiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ServiceViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivService;
        private final TextView tvName;
        private final TextView tvCategory;
        private final TextView tvPrice;
        private final TextView tvDuration;
        private final View ratingLayout;
        private final TextView tvRating;

        ServiceViewHolder(@NonNull View itemView) {
            super(itemView);
            // Updated IDs to match item_service.xml
            ivService = itemView.findViewById(R.id.ivServiceImage);
            tvName = itemView.findViewById(R.id.tvServiceName);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            ratingLayout = itemView.findViewById(R.id.ratingLayout);
            tvRating = itemView.findViewById(R.id.tvRating);

            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onServiceClick(getItem(pos));
                }
            });
        }

        void bind(Service service) {
            tvName.setText(service.getName() != null ? service.getName() : "");
            tvPrice.setText(service.getFormattedPrice());
            
            // Duration
            if (service.hasDuration()) {
                tvDuration.setText(service.getDurationDisplay());
                tvDuration.setVisibility(View.VISIBLE);
            } else {
                tvDuration.setVisibility(View.GONE);
            }

            // Category
            if (service.getCategory() != null) {
                tvCategory.setText(service.getCategory().getDisplayName());
                tvCategory.setVisibility(View.VISIBLE);
            } else {
                tvCategory.setVisibility(View.GONE);
            }

            // Load image using centralized placeholder
            Glide.with(itemView.getContext())
                .load(service.getImage())
                .placeholder(R.drawable.ic_image_placeholder)
                .error(R.drawable.ic_image_placeholder)
                .centerCrop()
                .into(ivService);

            // Rating logic - now using the newly added getAverageRating()
            if (service.getAverageRating() > 0) {
                if (ratingLayout != null) ratingLayout.setVisibility(View.VISIBLE);
                if (tvRating != null) {
                    tvRating.setText(String.format(Locale.getDefault(), "%.1f", service.getAverageRating()));
                }
            } else {
                if (ratingLayout != null) ratingLayout.setVisibility(View.GONE);
            }
        }
    }
}
