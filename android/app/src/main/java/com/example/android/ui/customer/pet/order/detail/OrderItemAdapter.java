package com.example.android.ui.customer.pet.order.detail;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.example.android.base.BaseAdapter;
import com.example.android.base.BaseViewHolder;
import com.example.android.core.utils.CurrencyFormatter;
import com.example.android.data.model.order.OrderItem;
import com.example.android.databinding.ItemOrderItemBinding;

/**
 * Adapter for order items in detail screen
 */
public class OrderItemAdapter extends BaseAdapter<OrderItem, ItemOrderItemBinding, OrderItemAdapter.ItemViewHolder> {

    @NonNull 
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ItemViewHolder(ItemOrderItemBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    static class ItemViewHolder extends BaseViewHolder<OrderItem, ItemOrderItemBinding> {
        
        ItemViewHolder(@NonNull ItemOrderItemBinding binding) { 
            super(binding); 
        }

        @Override
        public void bind(OrderItem item, int position) {
            // Sử dụng getItemName() thay vì getName()
            binding.tvName.setText(item.getItemName());
            binding.tvQuantity.setText("x" + item.getQuantity());
            // Sử dụng getUnitPrice() thay vì getPrice()
            binding.tvPrice.setText(CurrencyFormatter.format(item.getUnitPrice()));
        }
    }
}
