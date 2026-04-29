package com.example.android.ui.customer.pet.order.list;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.R;
import com.example.android.core.utils.CurrencyFormatter;
import com.example.android.core.utils.DateTimeUtils;
import com.example.android.data.model.order.Order;
import com.example.android.databinding.ItemOrderListBinding;

/**
 * Order List Adapter - Customer app
 * Optimized version with null safety and formatted data
 */
public class OrderListAdapter extends ListAdapter<Order, OrderListAdapter.OrderViewHolder> {

    private final OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    public OrderListAdapter(OnOrderClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Order> DIFF_CALLBACK = new DiffUtil.ItemCallback<Order>() {
        @Override
        public boolean areItemsTheSame(@NonNull Order oldItem, @NonNull Order newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Order oldItem, @NonNull Order newItem) {
            return (oldItem.getStatus() != null && oldItem.getStatus().equals(newItem.getStatus())) && 
                   oldItem.getTotalAmount() == newItem.getTotalAmount();
        }
    };

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemOrderListBinding binding = ItemOrderListBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new OrderViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        private final ItemOrderListBinding binding;

        OrderViewHolder(ItemOrderListBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Order order) {
            // Safe ID display
            String displayId = order.getId() != null ? 
                order.getId().substring(Math.max(0, order.getId().length() - 8)).toUpperCase() : "---";
            binding.tvOrderId.setText(itemView.getContext().getString(R.string.order_number, displayId));
            
            // Formatted Date
            binding.tvDate.setText(DateTimeUtils.formatDateTime(DateTimeUtils.parse(order.getCreatedAt())));
            
            // Formatted Total
            binding.tvTotal.setText(CurrencyFormatter.format(order.getTotalAmount()));
            
            // Status with Badge
            binding.tvStatus.setText(order.getStatusDisplayName());
            binding.tvStatus.setBackgroundResource(getStatusBg(order.getStatus()));

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onOrderClick(order);
                }
            });
        }

        private int getStatusBg(String status) {
            if (status == null) return R.drawable.bg_badge_warning;
            switch (status) {
                case Order.STATUS_PENDING:
                    return R.drawable.bg_badge_pending;
                case Order.STATUS_CONFIRMED:
                    return R.drawable.bg_status_confirmed;
                case Order.STATUS_PROCESSING:
                    return R.drawable.bg_status_inprogress;
                case Order.STATUS_COMPLETED:
                    return R.drawable.bg_badge_success;
                case Order.STATUS_CANCELLED:
                    return R.drawable.bg_status_cancelled;
                default:
                    return R.drawable.bg_badge_warning;
            }
        }
    }
}
