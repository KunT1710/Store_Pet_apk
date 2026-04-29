package com.example.android.ui.customer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.android.R;
import com.example.android.data.model.product.Product;
import com.example.android.databinding.ItemProductGridBinding;

/**
 * Product Adapter - Hiển thị danh sách sản phẩm dạng lưới
 */
public class ProductAdapter extends ListAdapter<Product, ProductAdapter.ProductViewHolder> {

    private OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public ProductAdapter() {
        super(DIFF_CALLBACK);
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

    public void setOnProductClickListener(OnProductClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductGridBinding binding = ItemProductGridBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ProductViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        private final ItemProductGridBinding binding;

        ProductViewHolder(ItemProductGridBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Product product) {
            // Name & Category
            binding.tvProductName.setText(product.getName());
            binding.tvCategory.setText(product.getCategoryName());
            
            // Price
            binding.tvPrice.setText(product.getFormattedPrice());

            // Image - Fixed ID to ivProductImage
            Glide.with(binding.ivProductImage.getContext())
                    .load(product.getImage())
                    .placeholder(R.drawable.ic_product)
                    .error(R.drawable.ic_product)
                    .into(binding.ivProductImage);

            // Original price & Discount (Giả định không có khuyến mãi nếu model chưa hỗ trợ)
            binding.tvOriginalPrice.setVisibility(View.GONE);
            binding.tvDiscount.setVisibility(View.GONE);

            // Rating & Sold count (Giả định mặc định nếu model chưa hỗ trợ)
            binding.tvRating.setText("5.0");
            binding.tvSoldCount.setText("| Đã bán 0");

            // Stock status
            if (!product.isInStock()) {
                binding.tvStockStatus.setVisibility(View.VISIBLE);
                binding.tvStockStatus.setText("Hết hàng");
                binding.tvStockStatus.setBackgroundResource(R.drawable.bg_badge_warning);
            } else if (product.isLowStock()) {
                binding.tvStockStatus.setVisibility(View.VISIBLE);
                binding.tvStockStatus.setText("Sắp hết");
                binding.tvStockStatus.setBackgroundResource(R.drawable.bg_badge_warning);
            } else {
                binding.tvStockStatus.setVisibility(View.GONE);
            }

            // Click listener
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onProductClick(product);
                }
            });
        }
    }
}
