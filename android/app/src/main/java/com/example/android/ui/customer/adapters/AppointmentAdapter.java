package com.example.android.ui.customer.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.R;
import com.example.android.data.model.appointment.Appointment;
import com.example.android.databinding.ItemAppointmentBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Appointment Adapter - Hiển thị danh sách lịch hẹn
 */
public class AppointmentAdapter extends ListAdapter<Appointment, AppointmentAdapter.AppointmentViewHolder> {

    private OnAppointmentClickListener listener;
    private final SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final SimpleDateFormat dayFormat = new SimpleDateFormat("dd", Locale.getDefault());
    private final SimpleDateFormat monthFormat = new SimpleDateFormat("MMM", new Locale("vi", "VN"));

    public interface OnAppointmentClickListener {
        void onAppointmentClick(Appointment appointment);
    }

    public AppointmentAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<Appointment> DIFF_CALLBACK = new DiffUtil.ItemCallback<Appointment>() {
        @Override
        public boolean areItemsTheSame(@NonNull Appointment oldItem, @NonNull Appointment newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Appointment oldItem, @NonNull Appointment newItem) {
            return oldItem.getStatus() != null && oldItem.getStatus().equals(newItem.getStatus()) &&
                   oldItem.getAppointmentDate() != null && oldItem.getAppointmentDate().equals(newItem.getAppointmentDate());
        }
    };

    public void setOnAppointmentClickListener(OnAppointmentClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAppointmentBinding binding = ItemAppointmentBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new AppointmentViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class AppointmentViewHolder extends RecyclerView.ViewHolder {
        private final ItemAppointmentBinding binding;

        AppointmentViewHolder(ItemAppointmentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Appointment appointment) {
            // Parse date
            try {
                Date date = inputFormat.parse(appointment.getAppointmentDate());
                if (date != null) {
                    binding.tvDay.setText(dayFormat.format(date));
                    binding.tvMonth.setText("Thg " + monthFormat.format(date).replace(".", ""));
                }
            } catch (Exception e) {
                binding.tvDay.setText("--");
                binding.tvMonth.setText("---");
            }

            // Time
            binding.tvAppointmentTime.setText(appointment.getAppointmentTime());

            // Services list
            StringBuilder services = new StringBuilder();
            if (appointment.getServices() != null) {
                for (int i = 0; i < appointment.getServices().size(); i++) {
                    if (i > 0) services.append(", ");
                    services.append(appointment.getServices().get(i).getServiceName());
                }
            }
            binding.tvServices.setText(services.length() > 0 ? services.toString() : "Không có dịch vụ");

            // Pet info
            binding.tvPetName.setText(appointment.getPetName());

            // Status
            binding.tvStatus.setText(appointment.getStatusDisplayName());
            
            // Set status background (logic simplifies using colors or specific drawables)
            String status = appointment.getStatus();
            int backgroundRes = R.drawable.bg_badge_pending;
            if (Appointment.STATUS_CONFIRMED.equals(status)) {
                backgroundRes = R.drawable.bg_status_confirmed;
            } else if (Appointment.STATUS_IN_PROGRESS.equals(status)) {
                backgroundRes = R.drawable.bg_status_inprogress;
            } else if (Appointment.STATUS_COMPLETED.equals(status)) {
                backgroundRes = R.drawable.bg_badge_success;
            } else if (Appointment.STATUS_CANCELLED.equals(status)) {
                backgroundRes = R.drawable.bg_status_cancelled;
            }
            binding.tvStatus.setBackgroundResource(backgroundRes);

            // Total price using formatter
            binding.tvTotalPrice.setText("Tổng: " + com.example.android.core.utils.CurrencyFormatter.format(appointment.getTotalPrice()));

            // Action button
            binding.btnAction.setText("Chi tiết");

            // Click listener
            if (listener != null) {
                binding.getRoot().setOnClickListener(v -> listener.onAppointmentClick(appointment));
                binding.btnAction.setOnClickListener(v -> listener.onAppointmentClick(appointment));
            }
        }
    }
}
