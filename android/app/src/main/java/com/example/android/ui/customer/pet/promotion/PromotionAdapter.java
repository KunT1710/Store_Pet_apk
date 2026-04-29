package com.example.android.ui.customer.pet.promotion;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.android.R;
import com.example.android.data.model.promotion.Promotion;

/**
 * Adapter for Promotion List - Customer app
 */
public class PromotionAdapter extends ListAdapter<Promotion, PromotionAdapter.PromotionViewHolder> {

    private final OnPromotionClickListener listener;

    public interface OnPromotionClickListener {
        void onPromotionClick(Promotion promotion);
        void onApplyClick(Promotion promotion);
    }

    public PromotionAdapter(OnPromotionClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Promotion> DIFF_CALLBACK = new DiffUtil.ItemCallback<Promotion>() {
        @Override
        public boolean areItemsTheSame(@NonNull Promotion oldItem, @NonNull Promotion newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Promotion oldItem, @NonNull Promotion newItem) {
            return (oldItem.getCode() != null && oldItem.getCode().equals(newItem.getCode())) &&
                   (oldItem.getName() != null && oldItem.getName().equals(newItem.getName())) &&
                   oldItem.isActive() == newItem.isActive();
        }
    };

    @NonNull
    @Override
    public PromotionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_promotion, parent, false);
        return new PromotionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PromotionViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class PromotionViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivBanner;
        private final TextView tvTitle;
        private final TextView tvDescription;
        private final TextView tvDateRange;
        private final TextView tvStatus;
        private final TextView tvDiscountValue;
        private final ProgressBar progressUsage;
        private final TextView tvUsedCount;
        private final TextView tvUsagePercent;
        private final Button btnApply;

        PromotionViewHolder(@NonNull View itemView) {
            super(itemView);
            ivBanner = itemView.findViewById(R.id.ivBanner);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvDateRange = itemView.findViewById(R.id.tvDateRange);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDiscountValue = itemView.findViewById(R.id.tvDiscountValue);
            progressUsage = itemView.findViewById(R.id.progressUsage);
            tvUsedCount = itemView.findViewById(R.id.tvUsedCount);
            tvUsagePercent = itemView.findViewById(R.id.tvUsagePercent);
            btnApply = itemView.findViewById(R.id.btnApply); // Customer app uses Apply button

            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onPromotionClick(getItem(pos));
                }
            });

            if (btnApply != null) {
                btnApply.setOnClickListener(v -> {
                    int pos = getAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION && listener != null) {
                        listener.onApplyClick(getItem(pos));
                    }
                });
            }
        }

        void bind(Promotion promotion) {
            tvTitle.setText(promotion.getName() != null ? promotion.getName() : "");
            tvDiscountValue.setText(promotion.getDiscountDisplay());

            if (promotion.getDescription() != null && !promotion.getDescription().isEmpty()) {
                tvDescription.setText(promotion.getDescription());
                tvDescription.setVisibility(View.VISIBLE);
            } else {
                tvDescription.setVisibility(View.GONE);
            }

            tvDateRange.setText(promotion.getDateRangeDisplay());

            // Status Badge
            tvStatus.setText(promotion.isActive() ? R.string.active : R.string.inactive);
            tvStatus.setBackgroundResource(promotion.isActive() ? 
                R.drawable.bg_badge_success : R.drawable.bg_badge_error);

            // Usage stats
            if (progressUsage != null) {
                progressUsage.setProgress(promotion.getUsagePercent());
            }
            if (tvUsedCount != null) {
                tvUsedCount.setText(promotion.getUsageDisplay());
            }
            if (tvUsagePercent != null) {
                tvUsagePercent.setText(promotion.getUsagePercent() + "%");
            }

            // Load banner image
            Glide.with(itemView.getContext())
                .load(promotion.getImage())
                .placeholder(R.drawable.ic_promotion)
                .error(R.drawable.ic_promotion)
                .centerCrop()
                .into(ivBanner);

            // Handle apply button state
            if (btnApply != null) {
                boolean canApply = promotion.isActive() && promotion.getUsagePercent() < 100;
                btnApply.setEnabled(canApply);
                btnApply.setAlpha(canApply ? 1.0f : 0.5f);
            }
        }
    }
}
