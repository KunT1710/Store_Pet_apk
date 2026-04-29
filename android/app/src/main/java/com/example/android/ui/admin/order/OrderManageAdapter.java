package com.example.android.ui.admin.order;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.data.model.order.Order;
import com.example.android.databinding.ItemOrderManageBinding;

import java.text.NumberFormat;
import java.util.Locale;

public class OrderManageAdapter extends ListAdapter<Order, OrderManageAdapter.OrderViewHolder> {

    private final OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    public OrderManageAdapter(OnOrderClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Order> DIFF_CALLBACK = new DiffUtil.ItemCallback<Order>() {
        @Override
        public boolean areItemsTheSame(@NonNull Order oldItem, @NonNull Order newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Order oldItem, @NonNull Order newItem) {
            return oldItem.getStatus().equals(newItem.getStatus()) && 
                   oldItem.getUpdatedAt().equals(newItem.getUpdatedAt());
        }
    };

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemOrderManageBinding binding = ItemOrderManageBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new OrderViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        private final ItemOrderManageBinding binding;

        OrderViewHolder(ItemOrderManageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Order order) {
            NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

            binding.tvOrderId.setText(order.getId());
            binding.tvDate.setText(order.getCreatedAt());
            binding.tvTotal.setText(formatter.format(order.getTotalAmount()));

            // Status badge
            String status = order.getStatus();
            binding.tvStatus.setText(getStatusText(status));
            binding.tvStatus.setBackgroundResource(getStatusBackground(status));

            // Item count
            int itemCount = order.getItems() != null ? order.getItems().size() : 0;
            binding.tvItemCount.setText(itemCount + " sản phẩm");

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onOrderClick(order);
                }
            });
        }

        private String getStatusText(String status) {
            if (status == null) return "";
            switch (status) {
                case "pending":
                    return "Chờ xác nhận";
                case "confirmed":
                    return "Đã xác nhận";
                case "completed":
                    return "Hoàn thành";
                case "cancelled":
                    return "Đã hủy";
                default:
                    return status;
            }
        }

        private int getStatusBackground(String status) {
            if (status == null) return com.example.android.R.drawable.bg_badge_warning;
            switch (status) {
                case "pending":
                    return com.example.android.R.drawable.bg_badge_warning;
                case "confirmed":
                    return com.example.android.R.drawable.bg_status_confirmed;
                case "completed":
                    return com.example.android.R.drawable.bg_badge_success;
                case "cancelled":
                    return com.example.android.R.drawable.bg_status_cancelled;
                default:
                    return com.example.android.R.drawable.bg_badge_warning;
            }
        }
    }
}
