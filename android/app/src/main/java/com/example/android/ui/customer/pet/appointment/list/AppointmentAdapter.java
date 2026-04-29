package com.example.android.ui.customer.pet.appointment.list;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.R;
import com.example.android.core.utils.CurrencyFormatter;
import com.example.android.data.model.appointment.Appointment;
import com.example.android.databinding.ItemAppointmentBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Appointment Adapter for customer appointment list
 * Displays appointment date, time, services, pet info, and status
 */
public class AppointmentAdapter extends ListAdapter<Appointment, AppointmentAdapter.AppointmentViewHolder> {

    private OnAppointmentClickListener listener;

    public interface OnAppointmentClickListener {
        void onAppointmentClick(Appointment appointment);
        void onCancelClick(Appointment appointment);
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
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId()) &&
                   (oldItem.getStatus() != null ? oldItem.getStatus().equals(newItem.getStatus()) : newItem.getStatus() == null);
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
            // Date and time
            binding.tvAppointmentTime.setText(getDateTimeDisplay(appointment));

            // Services
            binding.tvServices.setText(getServicesDisplay(appointment));

            // Pet name
            binding.tvPetName.setText(getPetDisplay(appointment));

            // Status
            binding.tvStatus.setText(appointment.getStatusDisplayName());
            binding.tvStatus.setBackgroundResource(getStatusBackground(appointment.getStatus()));

            // Total price
            binding.tvTotalPrice.setText("Tổng: " + CurrencyFormatter.format(appointment.getTotalPrice()));

            // Action button
            updateActionButton(appointment);

            // Date circle (day and month)
            updateDateCircle(appointment);

            // Click listeners
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAppointmentClick(appointment);
                }
            });

            binding.btnAction.setOnClickListener(v -> {
                if (listener != null) {
                    if (appointment.isPending()) {
                        listener.onCancelClick(appointment);
                    } else {
                        listener.onAppointmentClick(appointment);
                    }
                }
            });
        }

        private String getDateTimeDisplay(Appointment appointment) {
            String date = formatDate(appointment.getAppointmentDate());
            String time = appointment.getAppointmentTime() != null ? appointment.getAppointmentTime() : "";
            return date + " - " + time;
        }

        private String formatDate(String dateString) {
            if (dateString == null || dateString.isEmpty()) {
                return "";
            }
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM", new Locale("vi", "VN"));
                Date date = inputFormat.parse(dateString);
                return date != null ? outputFormat.format(date) : dateString;
            } catch (Exception e) {
                return dateString;
            }
        }

        private String getServicesDisplay(Appointment appointment) {
            if (appointment.getServices() != null && !appointment.getServices().isEmpty()) {
                StringBuilder sb = new StringBuilder();
                int count = 0;
                for (var service : appointment.getServices()) {
                    if (count > 0) sb.append(", ");
                    sb.append(service.getServiceName() != null ? service.getServiceName() : "Dịch vụ");
                    count++;
                    if (count >= 3) {
                        sb.append("...");
                        break;
                    }
                }
                return sb.toString();
            }
            return "Chưa có dịch vụ";
        }

        private String getPetDisplay(Appointment appointment) {
            String petName = appointment.getPetName();
            if (petName == null || petName.isEmpty()) {
                return "Thú cưng";
            }
            return petName;
        }

        private void updateDateCircle(Appointment appointment) {
            String dateString = appointment.getAppointmentDate();
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date date = inputFormat.parse(dateString);
                if (date != null) {
                    SimpleDateFormat dayFormat = new SimpleDateFormat("dd", Locale.getDefault());
                    SimpleDateFormat monthFormat = new SimpleDateFormat("MMM", Locale.getDefault());
                    binding.tvDay.setText(dayFormat.format(date));
                    binding.tvMonth.setText(monthFormat.format(date));
                }
            } catch (Exception e) {
                binding.tvDay.setText("--");
                binding.tvMonth.setText("");
            }
        }

        private void updateActionButton(Appointment appointment) {
            if (appointment.isPending()) {
                binding.btnAction.setText(R.string.cancel);
                binding.btnAction.setTextColor(binding.getRoot().getContext().getColor(R.color.error));
            } else if (appointment.isCompleted()) {
                binding.btnAction.setText(R.string.reorder);
                binding.btnAction.setTextColor(binding.getRoot().getContext().getColor(R.color.primary));
            } else {
                binding.btnAction.setText(R.string.view_detail);
                binding.btnAction.setTextColor(binding.getRoot().getContext().getColor(R.color.primary));
            }
        }

        private int getStatusBackground(String status) {
            if (status == null) return R.drawable.bg_badge_pending;
            switch (status) {
                case Appointment.STATUS_PENDING:
                    return R.drawable.bg_badge_pending;
                case Appointment.STATUS_CONFIRMED:
                    return R.drawable.bg_status_confirmed;
                case Appointment.STATUS_IN_PROGRESS:
                    return R.drawable.bg_status_inprogress;
                case Appointment.STATUS_COMPLETED:
                    return R.drawable.bg_badge_success;
                case Appointment.STATUS_CANCELLED:
                    return R.drawable.bg_status_cancelled;
                default:
                    return R.drawable.bg_badge_pending;
            }
        }
    }
}
