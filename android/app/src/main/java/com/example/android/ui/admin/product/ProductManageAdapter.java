package com.example.android.ui.admin.product;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.data.model.product.Product;
import com.example.android.databinding.ItemInventoryBinding;

import java.text.NumberFormat;
import java.util.Locale;

public class ProductManageAdapter extends ListAdapter<Product, ProductManageAdapter.ProductViewHolder> {

    private final OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
        void onProductEdit(Product product);
        void onProductDelete(Product product);
    }

    public ProductManageAdapter(OnProductClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Product> DIFF_CALLBACK = new DiffUtil.ItemCallback<Product>() {
        @Override
        public boolean areItemsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            return oldItem.getName().equals(newItem.getName()) &&
                   oldItem.getPrice() == newItem.getPrice() &&
                   oldItem.getStockQuantity() == newItem.getStockQuantity() &&
                   oldItem.getUpdatedAt().equals(newItem.getUpdatedAt());
        }
    };

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemInventoryBinding binding = ItemInventoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ProductViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        private final ItemInventoryBinding binding;

        ProductViewHolder(ItemInventoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Product product) {
            NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

            binding.tvName.setText(product.getName());
            binding.tvDescription.setText(product.getDescription());
            binding.tvPrice.setText(formatter.format(product.getPrice()));

            int stock = product.getStockQuantity();
            binding.tvStock.setText("Còn " + stock);

            if (stock <= 0) {
                binding.tvStock.setText("Hết hàng");
                binding.tvStock.setBackgroundResource(com.example.android.R.drawable.bg_status_cancelled);
            } else if (stock <= 10) {
                binding.tvStock.setText("Sắp hết");
                binding.tvStock.setBackgroundResource(com.example.android.R.drawable.bg_badge_warning);
            } else {
                binding.tvStock.setBackgroundResource(com.example.android.R.drawable.bg_badge_success);
            }

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onProductClick(product);
                }
            });

            binding.ivMenu.setOnClickListener(v -> {
                // Show popup menu
            });
        }
    }
}
