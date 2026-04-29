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
import com.example.android.data.model.service.Service;
import com.example.android.core.utils.CurrencyFormatter;

/**
 * Adapter for Home Services horizontal list
 */
public class HomeServiceAdapter extends ListAdapter<Service, HomeServiceAdapter.ServiceViewHolder> {

    private final OnServiceClickListener listener;

    public interface OnServiceClickListener {
        void onServiceClick(Service service);
    }

    public HomeServiceAdapter(OnServiceClickListener listener) {
        super(new ServiceDiffCallback());
        this.listener = listener;
    }

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_service_horizontal, parent, false);
        return new ServiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        Service service = getItem(position);
        holder.bind(service);
    }

    class ServiceViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivService;
        private final TextView tvServiceName;
        private final TextView tvServicePrice;
        private final TextView tvServiceDuration;
        private final View ratingLayout;
        private final TextView tvRating;

        ServiceViewHolder(@NonNull View itemView) {
            super(itemView);
            ivService = itemView.findViewById(R.id.ivService);
            tvServiceName = itemView.findViewById(R.id.tvServiceName);
            tvServicePrice = itemView.findViewById(R.id.tvServicePrice);
            tvServiceDuration = itemView.findViewById(R.id.tvServiceDuration);
            ratingLayout = itemView.findViewById(R.id.ratingLayout);
            tvRating = itemView.findViewById(R.id.tvRating);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onServiceClick(getItem(position));
                }
            });
        }

        void bind(Service service) {
            tvServiceName.setText(service.getName());
            tvServicePrice.setText(service.getFormattedPrice());
            tvServiceDuration.setText(service.getDurationDisplay());

            // Load service image
            if (service.getImage() != null && !service.getImage().isEmpty()) {
                Glide.with(itemView.getContext())
                    .load(service.getImage())
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_placeholder)
                    .centerCrop()
                    .into(ivService);
            } else {
                ivService.setImageResource(R.drawable.ic_image_placeholder);
            }

            // Rating (if available)
            if (service.getAverageRating() > 0) {
                ratingLayout.setVisibility(View.VISIBLE);
                tvRating.setText(String.format("%.1f", service.getAverageRating()));
            } else {
                ratingLayout.setVisibility(View.GONE);
            }
        }
    }

    static class ServiceDiffCallback extends DiffUtil.ItemCallback<Service> {
        @Override
        public boolean areItemsTheSame(@NonNull Service oldItem, @NonNull Service newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Service oldItem, @NonNull Service newItem) {
            return oldItem.getName() != null && oldItem.getName().equals(newItem.getName());
        }
    }
}
