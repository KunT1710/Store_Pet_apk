package com.example.android.ui.customer.pet.medical_record;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.R;
import com.example.android.data.model.pet.PetMedicalRecord;
import com.example.android.databinding.ItemMedicalRecordBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Medical Record Adapter for displaying pet medical history
 * Shows visit date, symptoms, diagnosis, and treatment summary
 */
public class MedicalRecordAdapter extends ListAdapter<PetMedicalRecord, MedicalRecordAdapter.MedicalRecordViewHolder> {

    private OnMedicalRecordClickListener listener;

    public interface OnMedicalRecordClickListener {
        void onMedicalRecordClick(PetMedicalRecord record);
    }

    public MedicalRecordAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<PetMedicalRecord> DIFF_CALLBACK = new DiffUtil.ItemCallback<PetMedicalRecord>() {
        @Override
        public boolean areItemsTheSame(@NonNull PetMedicalRecord oldItem, @NonNull PetMedicalRecord newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull PetMedicalRecord oldItem, @NonNull PetMedicalRecord newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId()) &&
                   (oldItem.getVisitDate() != null ? oldItem.getVisitDate().equals(newItem.getVisitDate()) : newItem.getVisitDate() == null);
        }
    };

    public void setOnMedicalRecordClickListener(OnMedicalRecordClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public MedicalRecordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMedicalRecordBinding binding = ItemMedicalRecordBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new MedicalRecordViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicalRecordViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class MedicalRecordViewHolder extends RecyclerView.ViewHolder {
        private final ItemMedicalRecordBinding binding;

        MedicalRecordViewHolder(ItemMedicalRecordBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(PetMedicalRecord record) {
            // Visit date
            binding.tvVisitDate.setText(formatDate(record.getVisitDate()));

            // Diagnosis
            if (record.hasDiagnosis()) {
                binding.tvDiagnosis.setText(record.getDiagnosis());
            } else {
                binding.tvDiagnosis.setText(R.string.no_diagnosis);
            }

            // Symptoms summary
            if (record.hasSymptoms()) {
                binding.tvSymptoms.setText(record.getSymptoms());
                binding.tvSymptoms.setVisibility(android.view.View.VISIBLE);
            } else {
                binding.tvSymptoms.setVisibility(android.view.View.GONE);
            }

            // Treatment summary
            if (record.hasTreatment()) {
                binding.tvTreatment.setText(record.getTreatment());
                binding.tvTreatment.setVisibility(android.view.View.VISIBLE);
                binding.tvTreatmentLabel.setVisibility(android.view.View.VISIBLE);
            } else {
                binding.tvTreatment.setVisibility(android.view.View.GONE);
                binding.tvTreatmentLabel.setVisibility(android.view.View.GONE);
            }

            // Staff name
            binding.tvStaff.setText(record.getStaffName());

            // Notes indicator
            binding.ivHasNotes.setVisibility(record.hasNotes() ? android.view.View.VISIBLE : android.view.View.GONE);

            // Click listener
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onMedicalRecordClick(record);
                }
            });
        }

        private String formatDate(String dateString) {
            if (dateString == null || dateString.isEmpty()) {
                return "";
            }
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", new Locale("vi", "VN"));
                Date date = inputFormat.parse(dateString);
                return date != null ? outputFormat.format(date) : dateString;
            } catch (Exception e) {
                return dateString;
            }
        }
    }
}
