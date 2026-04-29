package com.example.android.ui.admin.staff;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.R;
import com.example.android.data.model.user.Staff;
import com.example.android.databinding.ItemStaffManageBinding;

/**
 * Staff Management Adapter
 */
public class StaffManageAdapter extends ListAdapter<Staff, StaffManageAdapter.StaffViewHolder> {

    private OnStaffClickListener clickListener;
    private OnEditClickListener editListener;
    private OnToggleActiveListener toggleActiveListener;

    public interface OnStaffClickListener {
        void onStaffClick(Staff staff);
    }

    public interface OnEditClickListener {
        void onEditClick(Staff staff);
    }

    public interface OnToggleActiveListener {
        void onToggleActive(Staff staff);
    }

    public StaffManageAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<Staff> DIFF_CALLBACK = new DiffUtil.ItemCallback<Staff>() {
        @Override
        public boolean areItemsTheSame(@NonNull Staff oldItem, @NonNull Staff newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Staff oldItem, @NonNull Staff newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }
    };

    public void setOnStaffClickListener(OnStaffClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnEditClickListener(OnEditClickListener listener) {
        this.editListener = listener;
    }

    public void setOnToggleActiveListener(OnToggleActiveListener listener) {
        this.toggleActiveListener = listener;
    }

    @NonNull
    @Override
    public StaffViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStaffManageBinding binding = ItemStaffManageBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new StaffViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull StaffViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class StaffViewHolder extends RecyclerView.ViewHolder {
        private final ItemStaffManageBinding binding;

        StaffViewHolder(ItemStaffManageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Staff staff) {
            binding.tvName.setText(staff.getDisplayName());
            binding.tvPosition.setText(staff.getPositionDisplayName());
            binding.tvEmail.setText(staff.getEmail());
            binding.tvInitials.setText(staff.getInitials());

            // Active status
            if (staff.isWorking()) {
                binding.tvStatus.setText("Đang hoạt động");
                binding.tvStatus.setBackgroundResource(R.drawable.bg_badge_success);
                binding.chipStatus.setText("Đang hoạt động");
                binding.chipStatus.setChecked(true);
            } else {
                binding.tvStatus.setText("Tạm ngưng");
                binding.tvStatus.setBackgroundResource(R.drawable.bg_badge_warning);
                binding.chipStatus.setText("Tạm ngưng");
                binding.chipStatus.setChecked(false);
            }

            // Click listeners
            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onStaffClick(staff);
                }
            });

            binding.btnEdit.setOnClickListener(v -> {
                if (editListener != null) {
                    editListener.onEditClick(staff);
                }
            });

            binding.chipStatus.setOnClickListener(v -> {
                if (toggleActiveListener != null) {
                    toggleActiveListener.onToggleActive(staff);
                }
            });
        }
    }
}
