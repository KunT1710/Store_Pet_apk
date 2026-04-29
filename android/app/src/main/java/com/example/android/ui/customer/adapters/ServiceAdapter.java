package com.example.android.ui.customer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.data.model.service.Service;
import com.example.android.databinding.ItemServiceHorizontalBinding;

/**
 * Service Adapter - Hiển thị danh sách dịch vụ theo chiều ngang
 */
public class ServiceAdapter extends ListAdapter<Service, ServiceAdapter.ServiceViewHolder> {

    private OnServiceClickListener listener;

    public interface OnServiceClickListener {
        void onServiceClick(Service service);
    }

    public ServiceAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<Service> DIFF_CALLBACK = new DiffUtil.ItemCallback<Service>() {
        @Override
        public boolean areItemsTheSame(@NonNull Service oldItem, @NonNull Service newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Service oldItem, @NonNull Service newItem) {
            return oldItem.getName() != null && oldItem.getName().equals(newItem.getName()) &&
                   oldItem.getBasePrice() == newItem.getBasePrice();
        }
    };

    public void setOnServiceClickListener(OnServiceClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemServiceHorizontalBinding binding = ItemServiceHorizontalBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ServiceViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ServiceViewHolder extends RecyclerView.ViewHolder {
        private final ItemServiceHorizontalBinding binding;

        ServiceViewHolder(ItemServiceHorizontalBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Service service) {
            binding.tvServiceName.setText(service.getName());
            binding.tvServiceDuration.setText(service.getDurationDisplay());
            binding.tvServicePrice.setText(service.getFormattedPrice());
            binding.tvServiceCategory.setText(service.getCategoryName());

            // Rating - Giả định mặc định 5.0 vì model chưa có trường rating
            binding.tvRating.setText("5.0");
            binding.ratingContainer.setVisibility(View.VISIBLE);

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onServiceClick(service);
                }
            });
        }
    }
}
