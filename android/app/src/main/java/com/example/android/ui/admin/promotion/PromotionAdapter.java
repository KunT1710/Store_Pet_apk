package com.example.android.ui.admin.promotion;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.data.model.promotion.Promotion;
import com.example.android.databinding.ItemPromotionBinding;

public class PromotionAdapter extends ListAdapter<Promotion, PromotionAdapter.PromotionViewHolder> {

    private OnPromotionClickListener listener;

    public interface OnPromotionClickListener {
        void onEditClick(Promotion promotion);
        void onDeleteClick(Promotion promotion);
        void onPromotionClick(Promotion promotion);
    }

    public PromotionAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<Promotion> DIFF_CALLBACK = new DiffUtil.ItemCallback<Promotion>() {
        @Override
        public boolean areItemsTheSame(@NonNull Promotion oldItem, @NonNull Promotion newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Promotion oldItem, @NonNull Promotion newItem) {
            return oldItem.getName().equals(newItem.getName()) &&
                   oldItem.isActive() == newItem.isActive();
        }
    };

    public void setOnPromotionClickListener(OnPromotionClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public PromotionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPromotionBinding binding = ItemPromotionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PromotionViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PromotionViewHolder holder, int position) {
        Promotion promotion = getItem(position);
        holder.bind(promotion);
    }

    class PromotionViewHolder extends RecyclerView.ViewHolder {
        private final ItemPromotionBinding binding;

        PromotionViewHolder(ItemPromotionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Promotion promotion) {
            // Title & Description
            binding.tvTitle.setText(promotion.getName());
            binding.tvDescription.setText(promotion.getDescription());

            // Discount badge
            binding.tvDiscountValue.setText(promotion.getDiscountDisplay());
            binding.tvDiscountLabel.setText(promotion.isPercentage() ? "GIẢM" : "GIẢM");

            // Date range
            binding.tvDateRange.setText(promotion.getDateRangeDisplay());

            // Usage stats
            binding.tvUsedCount.setText(promotion.getUsageDisplay());
            binding.progressUsage.setProgress(promotion.getUsagePercent());
            binding.tvUsagePercent.setText(promotion.getUsagePercent() + "%");

            // Status badge
            if (promotion.isActive()) {
                binding.tvStatus.setText("Đang hoạt động");
                binding.tvStatus.setBackgroundResource(
                        com.example.android.R.drawable.bg_badge_success);
            } else {
                binding.tvStatus.setText("Tạm dừng");
                binding.tvStatus.setBackgroundResource(
                        com.example.android.R.drawable.bg_badge_warning);
            }

            // Click listeners
            binding.btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(promotion);
                }
            });

            binding.btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(promotion);
                }
            });

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPromotionClick(promotion);
                }
            });
        }
    }
}
