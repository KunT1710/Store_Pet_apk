package com.example.android.ui.admin.dashboard.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.android.R;
import com.example.android.data.model.dashboard.TopService;

/**
 * Adapter for Top Services list in Dashboard
 */
public class TopServiceAdapter extends ListAdapter<TopService, TopServiceAdapter.ViewHolder> {

    public TopServiceAdapter() {
        super(new DiffCallback());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_top_service, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position), position + 1);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvRank;
        private final ImageView ivService;
        private final TextView tvServiceName;
        private final TextView tvBookingCount;
        private final TextView tvRevenue;
        private final TextView tvRating;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRank = itemView.findViewById(R.id.tvRank);
            ivService = itemView.findViewById(R.id.ivService);
            tvServiceName = itemView.findViewById(R.id.tvServiceName);
            tvBookingCount = itemView.findViewById(R.id.tvBookingCount);
            tvRevenue = itemView.findViewById(R.id.tvRevenue);
            tvRating = itemView.findViewById(R.id.tvRating);
        }

        void bind(TopService item, int rank) {
            tvRank.setText(String.valueOf(rank));
            tvServiceName.setText(item.getService() != null ? item.getService().getName() : "N/A");
            tvBookingCount.setText(itemView.getContext().getString(R.string.booking_count, item.getBookingCount()));
            tvRevenue.setText(item.getFormattedRevenue());

            if (item.getRating() > 0) {
                tvRating.setVisibility(View.VISIBLE);
                tvRating.setText(String.format("%.1f", item.getRating()));
            } else {
                tvRating.setVisibility(View.GONE);
            }

            if (item.getService() != null && item.getService().getImage() != null) {
                Glide.with(itemView.getContext())
                    .load(item.getService().getImage())
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_placeholder)
                    .centerCrop()
                    .into(ivService);
            } else {
                ivService.setImageResource(R.drawable.ic_image_placeholder);
            }
        }
    }

    static class DiffCallback extends DiffUtil.ItemCallback<TopService> {
        @Override
        public boolean areItemsTheSame(@NonNull TopService oldItem, @NonNull TopService newItem) {
            return oldItem.getService() != null && oldItem.getService().getId() != null &&
                   oldItem.getService().getId().equals(newItem.getService().getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull TopService oldItem, @NonNull TopService newItem) {
            return oldItem.getBookingCount() == newItem.getBookingCount() &&
                   oldItem.getRevenue() == newItem.getRevenue();
        }
    }
}
