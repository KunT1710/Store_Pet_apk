package com.example.android.ui.common.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.data.model.service.Service;
import com.example.android.databinding.ItemServiceCheckboxBinding;

import java.util.List;

public class ServiceCheckboxAdapter extends ListAdapter<Service, ServiceCheckboxAdapter.ViewHolder> {

    private final List<Service> selectedServices;
    private OnServiceCheckedChangeListener listener;

    public interface OnServiceCheckedChangeListener {
        void onServiceCheckedChange(Service service, boolean isChecked);
    }

    public ServiceCheckboxAdapter(List<Service> selectedServices) {
        super(DIFF_CALLBACK);
        this.selectedServices = selectedServices;
    }

    private static final DiffUtil.ItemCallback<Service> DIFF_CALLBACK = new DiffUtil.ItemCallback<Service>() {
        @Override
        public boolean areItemsTheSame(@NonNull Service oldItem, @NonNull Service newItem) {
            if (oldItem.getId() == null || newItem.getId() == null) return false;
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Service oldItem, @NonNull Service newItem) {
            return oldItem.getName().equals(newItem.getName()) &&
                   oldItem.getBasePrice() == newItem.getBasePrice();
        }
    };

    public void setOnServiceCheckedChangeListener(OnServiceCheckedChangeListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemServiceCheckboxBinding binding = ItemServiceCheckboxBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Service service = getItem(position);
        holder.bind(service);
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemServiceCheckboxBinding binding;

        ViewHolder(ItemServiceCheckboxBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Service service) {
            binding.tvServiceName.setText(service.getName());
            binding.tvServiceInfo.setText(service.getDurationDisplay() + " • " + service.getCategoryName());
            binding.tvPrice.setText(service.getFormattedPrice());

            // Check if service is selected
            // Using ID for comparison as object references might be different
            boolean isSelected = false;
            for (Service s : selectedServices) {
                if (s.getId() != null && s.getId().equals(service.getId())) {
                    isSelected = true;
                    break;
                }
            }
            
            binding.cbService.setOnCheckedChangeListener(null); // Clear previous listener
            binding.cbService.setChecked(isSelected);

            binding.cbService.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) {
                    listener.onServiceCheckedChange(service, isChecked);
                }
            });

            binding.getRoot().setOnClickListener(v -> {
                binding.cbService.setChecked(!binding.cbService.isChecked());
            });
        }
    }
}
