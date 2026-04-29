package com.example.android.ui.common.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.data.model.user.Staff;
import com.example.android.databinding.ItemStaffCheckboxBinding;

import java.util.List;

/**
 * Staff Checkbox Adapter for selecting staff members
 * Used in picker bottom sheets
 */
public class StaffCheckboxAdapter extends ListAdapter<Staff, StaffCheckboxAdapter.StaffViewHolder> {

    private final List<Staff> selectedStaff;
    private OnStaffCheckedChangeListener listener;
    private boolean isSingleSelection = false;

    public interface OnStaffCheckedChangeListener {
        void onStaffCheckedChange(Staff staff, boolean isChecked);
    }

    public StaffCheckboxAdapter(List<Staff> selectedStaff) {
        super(DIFF_CALLBACK);
        this.selectedStaff = selectedStaff;
    }

    private static final DiffUtil.ItemCallback<Staff> DIFF_CALLBACK = new DiffUtil.ItemCallback<Staff>() {
        @Override
        public boolean areItemsTheSame(@NonNull Staff oldItem, @NonNull Staff newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Staff oldItem, @NonNull Staff newItem) {
            return (oldItem.getDisplayName() != null ? 
                    oldItem.getDisplayName().equals(newItem.getDisplayName()) : 
                    newItem.getDisplayName() == null);
        }
    };

    public void setOnStaffCheckedChangeListener(OnStaffCheckedChangeListener listener) {
        this.listener = listener;
    }

    public void setSingleSelection(boolean singleSelection) {
        this.isSingleSelection = singleSelection;
    }

    @NonNull
    @Override
    public StaffViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStaffCheckboxBinding binding = ItemStaffCheckboxBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new StaffViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull StaffViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class StaffViewHolder extends RecyclerView.ViewHolder {
        private final ItemStaffCheckboxBinding binding;

        StaffViewHolder(ItemStaffCheckboxBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Staff staff) {
            // Staff name
            binding.tvStaffName.setText(staff.getDisplayName());

            // Position
            binding.tvStaffPosition.setText(staff.getPositionDisplayName());

            // Avatar initials
            binding.tvInitials.setText(staff.getInitials());

            // Check if staff is selected
            boolean isSelected = selectedStaff.contains(staff);
            binding.cbStaff.setChecked(isSelected);

            // Click listener on checkbox
            binding.cbStaff.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) {
                    if (isSingleSelection && isChecked) {
                        // Clear other selections for single selection mode
                        selectedStaff.clear();
                    }
                    listener.onStaffCheckedChange(staff, isChecked);
                }
            });

            // Click listener on entire row
            binding.getRoot().setOnClickListener(v -> {
                binding.cbStaff.setChecked(!binding.cbStaff.isChecked());
            });
        }
    }
}
