package com.example.android.ui.customer.pet.product.list;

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
import com.example.android.data.model.product.Product;

/**
 * Adapter for Product List - Customer app
 * Using Grid layout item
 */
public class ProductAdapter extends ListAdapter<Product, ProductAdapter.ProductViewHolder> {

    private final OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public ProductAdapter(OnProductClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Product> DIFF_CALLBACK = new DiffUtil.ItemCallback<Product>() {
        @Override
        public boolean areItemsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            return oldItem.getName() != null && oldItem.getName().equals(newItem.getName()) &&
                   oldItem.getPrice() == newItem.getPrice() &&
                   oldItem.getStockQuantity() == newItem.getStockQuantity();
        }
    };

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_product_grid, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivProductImage;
        private final TextView tvProductName;
        private final TextView tvPrice;
        private final TextView tvStockStatus;
        private final TextView tvCategory;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProductImage = itemView.findViewById(R.id.ivProductImage);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvStockStatus = itemView.findViewById(R.id.tvStockStatus);
            tvCategory = itemView.findViewById(R.id.tvCategory);

            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onProductClick(getItem(pos));
                }
            });
        }

        void bind(Product product) {
            tvProductName.setText(product.getName());
            tvPrice.setText(product.getFormattedPrice());
            
            if (product.getCategory() != null) {
                tvCategory.setText(product.getCategory().getDisplayName());
            }

            // Load image
            if (product.getImage() != null && !product.getImage().isEmpty()) {
                Glide.with(itemView.getContext())
                    .load(product.getImage())
                    .placeholder(R.drawable.ic_shop)
                    .centerCrop()
                    .into(ivProductImage);
            } else {
                ivProductImage.setImageResource(R.drawable.ic_shop);
            }

            // Stock status
            if (product.isOutOfStock()) {
                tvStockStatus.setVisibility(View.VISIBLE);
                tvStockStatus.setText(R.string.out_of_stock);
                tvStockStatus.setBackgroundResource(R.drawable.bg_badge_error);
            } else if (product.isLowStock()) {
                tvStockStatus.setVisibility(View.VISIBLE);
                tvStockStatus.setText("Còn " + product.getStockQuantity());
                tvStockStatus.setBackgroundResource(R.drawable.bg_badge_warning);
            } else {
                tvStockStatus.setVisibility(View.GONE);
            }
        }
    }
}
