package com.example.android.ui.admin.review;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.R;
import com.example.android.core.utils.DateTimeUtils;
import com.example.android.data.model.review.Review;
import com.example.android.databinding.ItemReviewManageBinding;

import java.util.Locale;

/**
 * Adapter for Review Management - Admin
 */
public class ReviewManageAdapter extends ListAdapter<Review, ReviewManageAdapter.ReviewViewHolder> {
    
    private OnReviewActionListener listener;

    public interface OnReviewActionListener {
        void onDeleteReview(Review review);
        void onReplyReview(Review review);
    }

    public ReviewManageAdapter(OnReviewActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Review> DIFF_CALLBACK = new DiffUtil.ItemCallback<Review>() {
        @Override 
        public boolean areItemsTheSame(@NonNull Review oldItem, @NonNull Review newItem) { 
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId()); 
        }
        
        @Override
        public boolean areContentsTheSame(@NonNull Review oldItem, @NonNull Review newItem) {
            return oldItem.getRating() == newItem.getRating() &&
                   (oldItem.getComment() != null && oldItem.getComment().equals(newItem.getComment())) &&
                   (oldItem.getUpdatedAt() != null && oldItem.getUpdatedAt().equals(newItem.getUpdatedAt()));
        }
    };

    @NonNull 
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ReviewViewHolder(ItemReviewManageBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) { 
        holder.bind(getItem(position)); 
    }

    class ReviewViewHolder extends RecyclerView.ViewHolder {
        private final ItemReviewManageBinding binding;
        
        ReviewViewHolder(ItemReviewManageBinding binding) { 
            super(binding.getRoot()); 
            this.binding = binding; 
        }

        void bind(Review review) {
            binding.tvUserName.setText(review.getCustomerName() != null ? review.getCustomerName() : "Unknown");
            binding.tvService.setText(review.getServiceName() != null ? review.getServiceName() : "Service");
            binding.tvComment.setText(review.getComment() != null ? review.getComment() : "");
            binding.tvRating.setText(String.format(Locale.getDefault(), "%.1f", (float)review.getRating()));
            
            // Format date if available
            binding.tvDate.setText(DateTimeUtils.formatDateTime(DateTimeUtils.parse(review.getCreatedAt())));

            // Update star icon color/style based on rating
            if (review.getRating() >= 4) {
                binding.ivStar.setImageResource(R.drawable.ic_star);
                binding.tvRating.setTextColor(itemView.getContext().getResources().getColor(R.color.success));
            } else if (review.getRating() <= 2) {
                binding.ivStar.setImageResource(R.drawable.ic_star);
                binding.tvRating.setTextColor(itemView.getContext().getResources().getColor(R.color.error));
            } else {
                binding.ivStar.setImageResource(R.drawable.ic_star);
                binding.tvRating.setTextColor(itemView.getContext().getResources().getColor(R.color.warning));
            }

            // Click listeners for Admin actions
            if (binding.btnDelete != null) {
                binding.btnDelete.setOnClickListener(v -> {
                    if (listener != null) listener.onDeleteReview(review);
                });
            }

            if (binding.btnReply != null) {
                binding.btnReply.setOnClickListener(v -> {
                    if (listener != null) listener.onReplyReview(review);
                });
            }
        }
    }
}
