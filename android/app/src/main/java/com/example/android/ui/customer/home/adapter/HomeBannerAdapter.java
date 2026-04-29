package com.example.android.ui.customer.home.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.android.R;

/**
 * Adapter for Home Banner ViewPager
 */
public class HomeBannerAdapter extends ListAdapter<String, HomeBannerAdapter.BannerViewHolder> {

    private final OnBannerClickListener listener;

    public interface OnBannerClickListener {
        void onBannerClick(String banner);
    }

    public HomeBannerAdapter(OnBannerClickListener listener) {
        super(new BannerDiffCallback());
        this.listener = listener;
    }

    @NonNull
    @Override
    public BannerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_banner, parent, false);
        return new BannerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BannerViewHolder holder, int position) {
        String banner = getItem(position);
        holder.bind(banner);
    }

    class BannerViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivBanner;
        private final View indicatorDot;

        BannerViewHolder(@NonNull View itemView) {
            super(itemView);
            ivBanner = itemView.findViewById(R.id.ivBanner);
            indicatorDot = itemView.findViewById(R.id.indicatorDot);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onBannerClick(getItem(position));
                }
            });
        }

        void bind(String banner) {
            // Load banner image
            Glide.with(itemView.getContext())
                .load(banner)
                .placeholder(R.drawable.placeholder_banner)
                .error(R.drawable.placeholder_banner)
                .centerCrop()
                .into(ivBanner);
        }
    }

    static class BannerDiffCallback extends DiffUtil.ItemCallback<String> {
        @Override
        public boolean areItemsTheSame(@NonNull String oldItem, @NonNull String newItem) {
            return oldItem.equals(newItem);
        }

        @Override
        public boolean areContentsTheSame(@NonNull String oldItem, @NonNull String newItem) {
            return oldItem.equals(newItem);
        }
    }
}
