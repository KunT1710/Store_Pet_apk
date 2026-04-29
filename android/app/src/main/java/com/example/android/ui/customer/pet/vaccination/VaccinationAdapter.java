package com.example.android.ui.customer.pet.vaccination;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.R;
import com.example.android.data.model.pet.Vaccination;

/**
 * Adapter for Vaccination List - Customer app
 */
public class VaccinationAdapter extends ListAdapter<Vaccination, VaccinationAdapter.VaccinationViewHolder> {

    public VaccinationAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<Vaccination> DIFF_CALLBACK = new DiffUtil.ItemCallback<Vaccination>() {
        @Override
        public boolean areItemsTheSame(@NonNull Vaccination oldItem, @NonNull Vaccination newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Vaccination oldItem, @NonNull Vaccination newItem) {
            return oldItem.getVaccineName() != null && 
                   oldItem.getVaccineName().equals(newItem.getVaccineName()) &&
                   oldItem.getVaccinationDate() != null && 
                   oldItem.getVaccinationDate().equals(newItem.getVaccinationDate());
        }
    };

    @NonNull
    @Override
    public VaccinationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_vaccination, parent, false);
        return new VaccinationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VaccinationViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class VaccinationViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivIcon;
        private final TextView tvVaccineName;
        private final TextView tvVaccinationDate;
        private final TextView tvNextDate;
        private final TextView tvStatus;
        private final View statusIndicator;

        VaccinationViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivIcon);
            tvVaccineName = itemView.findViewById(R.id.tvVaccineName);
            tvVaccinationDate = itemView.findViewById(R.id.tvVaccinationDate);
            tvNextDate = itemView.findViewById(R.id.tvNextDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            statusIndicator = itemView.findViewById(R.id.statusIndicator);
        }

        void bind(Vaccination vaccination) {
            // Vaccine name
            tvVaccineName.setText(vaccination.getVaccineName());

            // Vaccination date
            if (vaccination.getVaccinationDate() != null) {
                tvVaccinationDate.setText(itemView.getContext().getString(
                    R.string.vaccinated_on, vaccination.getFormattedVaccinationDate()));
            }

            // Next vaccination date
            if (vaccination.hasNextDueDate()) {
                tvNextDate.setText(itemView.getContext().getString(
                    R.string.next_dose, vaccination.getFormattedNextDate()));
                tvNextDate.setVisibility(View.VISIBLE);
            } else {
                tvNextDate.setVisibility(View.GONE);
            }

            // Status
            String status = vaccination.getStatus();
            if (status != null) {
                switch (status.toLowerCase()) {
                    case "completed":
                        tvStatus.setText(R.string.completed);
                        tvStatus.setTextColor(itemView.getContext().getColor(R.color.status_completed));
                        statusIndicator.setBackgroundTintList(
                            itemView.getContext().getColorStateList(R.color.status_completed));
                        break;
                    case "pending":
                        tvStatus.setText(R.string.pending);
                        tvStatus.setTextColor(itemView.getContext().getColor(R.color.status_pending));
                        statusIndicator.setBackgroundTintList(
                            itemView.getContext().getColorStateList(R.color.status_pending));
                        break;
                    case "overdue":
                        tvStatus.setText(R.string.overdue);
                        tvStatus.setTextColor(itemView.getContext().getColor(R.color.status_overdue));
                        statusIndicator.setBackgroundTintList(
                            itemView.getContext().getColorStateList(R.color.status_overdue));
                        break;
                    default:
                        tvStatus.setText(status);
                        tvStatus.setTextColor(itemView.getContext().getColor(R.color.text_secondary));
                        statusIndicator.setBackgroundTintList(
                            itemView.getContext().getColorStateList(R.color.text_secondary));
                }
            }
        }
    }
}
