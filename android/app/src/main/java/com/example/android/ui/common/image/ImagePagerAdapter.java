package com.example.android.ui.common.image;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.example.android.R;
import com.example.android.base.BaseAdapter;
import com.example.android.base.BaseViewHolder;
import com.example.android.databinding.ItemImageFullscreenBinding;

import java.util.ArrayList;
import java.util.List;

public class ImagePagerAdapter extends BaseAdapter<String, ItemImageFullscreenBinding, ImagePagerAdapter.ImageViewHolder> {

    public ImagePagerAdapter(List<String> images) {
        setItems(new ArrayList<>(images));
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ImageViewHolder(ItemImageFullscreenBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    public String getImageUrl(int position) {
        return getItem(position);
    }

    static class ImageViewHolder extends BaseViewHolder<String, ItemImageFullscreenBinding> {
        
        ImageViewHolder(@NonNull ItemImageFullscreenBinding binding) {
            super(binding);
        }

        @Override
        public void bind(String imageUrl, int position) {
            if (imageUrl.startsWith("http")) {
                Glide.with(binding.getRoot().getContext())
                        .load(imageUrl)
                        .placeholder(R.drawable.ic_image_placeholder)
                        .into(binding.ivImage);
            } else {
                Glide.with(binding.getRoot().getContext())
                        .load(Uri.parse(imageUrl))
                        .placeholder(R.drawable.ic_image_placeholder)
                        .into(binding.ivImage);
            }
        }
    }
}
