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
import com.example.android.core.utils.CurrencyFormatter;
import com.example.android.data.model.dashboard.LowStockProduct;
import com.example.android.data.model.product.Product;

/**
 * Adapter for Low Stock Products list in Dashboard
 */
public class LowStockAdapter extends ListAdapter<LowStockProduct, LowStockAdapter.ViewHolder> {

    private OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public void setOnProductClickListener(OnProductClickListener listener) {
        this.listener = listener;
    }

    public LowStockAdapter() {
        super(new DiffCallback());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_low_stock_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivProduct;
        private final TextView tvProductName;
        private final TextView tvStockQuantity;
        private final TextView tvPrice;
        private final View stockWarning;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.ivProduct);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvStockQuantity = itemView.findViewById(R.id.tvStockQuantity);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            stockWarning = itemView.findViewById(R.id.stockWarning);

            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    LowStockProduct item = getItem(pos);
                    if (item != null && item.getProduct() != null) {
                        listener.onProductClick(item.getProduct());
                    }
                }
            });
        }

        void bind(LowStockProduct item) {
            Product product = item.getProduct();
            if (product == null) return;

            tvProductName.setText(product.getName());
            tvStockQuantity.setText(itemView.getContext().getString(
                R.string.stock_quantity_format, item.getStockQuantity(), item.getThreshold()));
            tvPrice.setText(CurrencyFormatter.format(product.getPrice()));

            // Load product image
            if (product.getImage() != null && !product.getImage().isEmpty()) {
                Glide.with(itemView.getContext())
                    .load(product.getImage())
                    .placeholder(R.drawable.ic_image_placeholder)
                    .centerCrop()
                    .into(ivProduct);
            } else {
                ivProduct.setImageResource(R.drawable.ic_image_placeholder);
            }

            // Stock warning level
            if (item.getStockQuantity() == 0) {
                stockWarning.setBackgroundTintList(
                    itemView.getContext().getColorStateList(R.color.stock_out));
            } else if (item.getStockQuantity() <= item.getThreshold() / 2) {
                stockWarning.setBackgroundTintList(
                    itemView.getContext().getColorStateList(R.color.stock_critical));
            } else {
                stockWarning.setBackgroundTintList(
                    itemView.getContext().getColorStateList(R.color.stock_low));
            }
        }
    }

    static class DiffCallback extends DiffUtil.ItemCallback<LowStockProduct> {
        @Override
        public boolean areItemsTheSame(@NonNull LowStockProduct oldItem, @NonNull LowStockProduct newItem) {
            return oldItem.getProduct() != null && newItem.getProduct() != null &&
                   oldItem.getProduct().getId() != null &&
                   oldItem.getProduct().getId().equals(newItem.getProduct().getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull LowStockProduct oldItem, @NonNull LowStockProduct newItem) {
            return oldItem.getStockQuantity() == newItem.getStockQuantity();
        }
    }
}
