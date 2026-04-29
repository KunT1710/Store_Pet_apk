package com.example.android.ui.customer.pet.appointment.list;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.R;
import com.example.android.data.model.appointment.Appointment;
import com.example.android.databinding.ItemAppointmentListBinding;

public class AppointmentListAdapter extends ListAdapter<Appointment, AppointmentListAdapter.AppointmentViewHolder> {
    
    private final OnAppointmentClickListener listener;

    public interface OnAppointmentClickListener {
        void onAppointmentClick(Appointment appointment);
    }

    public AppointmentListAdapter(OnAppointmentClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Appointment> DIFF_CALLBACK = new DiffUtil.ItemCallback<Appointment>() {
        @Override
        public boolean areItemsTheSame(@NonNull Appointment oldItem, @NonNull Appointment newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Appointment oldItem, @NonNull Appointment newItem) {
            return oldItem.getStatus().equals(newItem.getStatus()) && 
                   oldItem.getAppointmentDate().equals(newItem.getAppointmentDate());
        }
    };

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new AppointmentViewHolder(
            ItemAppointmentListBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false)
        );
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class AppointmentViewHolder extends RecyclerView.ViewHolder {
        private final ItemAppointmentListBinding binding;

        AppointmentViewHolder(ItemAppointmentListBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Appointment appointment) {
            // Hiển thị số lượng dịch vụ hoặc tên dịch vụ đầu tiên
            if (appointment.getServices() != null && !appointment.getServices().isEmpty()) {
                binding.tvServiceName.setText(appointment.getServices().get(0).getServiceName());
            } else {
                binding.tvServiceName.setText(R.string.unknown_service);
            }

            binding.tvPetName.setText(appointment.getPetName());
            binding.tvDate.setText(appointment.getAppointmentDate() + " - " + appointment.getAppointmentTime());
            
            // Sử dụng logic hiển thị từ Model
            binding.tvStatus.setText(appointment.getStatusDisplayName());
            binding.tvStatus.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(appointment.getStatusColor())
            );

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAppointmentClick(appointment);
                }
            });
        }
    }
}
