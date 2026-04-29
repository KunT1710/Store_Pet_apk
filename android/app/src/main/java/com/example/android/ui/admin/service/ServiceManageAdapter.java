package com.example.android.ui.admin.service;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.R;
import com.example.android.data.model.service.Service;
import com.example.android.databinding.ItemServiceManageBinding;

import java.text.NumberFormat;
import java.util.Locale;

public class ServiceManageAdapter extends ListAdapter<Service, ServiceManageAdapter.ServiceViewHolder> {

    private final OnServiceClickListener listener;

    public interface OnServiceClickListener {
        void onServiceClick(Service service);
    }

    public ServiceManageAdapter(OnServiceClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Service> DIFF_CALLBACK = new DiffUtil.ItemCallback<Service>() {
        @Override
        public boolean areItemsTheSame(@NonNull Service oldItem, @NonNull Service newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Service oldItem, @NonNull Service newItem) {
            return oldItem.getName().equals(newItem.getName()) &&
                   oldItem.getBasePrice() == newItem.getBasePrice() &&
                   oldItem.getDurationMinutes().equals(newItem.getDurationMinutes()) &&
                   oldItem.isActive() == newItem.isActive();
        }
    };

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemServiceManageBinding binding = ItemServiceManageBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ServiceViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ServiceViewHolder extends RecyclerView.ViewHolder {
        private final ItemServiceManageBinding binding;

        ServiceViewHolder(ItemServiceManageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Service service) {
            NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

            binding.tvName.setText(service.getName());
            binding.tvPrice.setText(formatter.format(service.getBasePrice()));
            binding.tvDuration.setText(service.getDurationMinutes() + " phút");

            if (service.isActive()) {
                binding.tvStatus.setText("Đang hoạt động");
                binding.tvStatus.setBackgroundResource(R.drawable.bg_badge_success);
            } else {
                binding.tvStatus.setText("Tạm dừng");
                binding.tvStatus.setBackgroundResource(R.drawable.bg_badge_warning);
            }

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onServiceClick(service);
                }
            });
        }
    }
}
