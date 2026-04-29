package com.example.android.ui.customer.pet.order.list;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.R;
import com.example.android.core.utils.CurrencyFormatter;
import com.example.android.data.model.order.Order;
import com.example.android.data.model.order.OrderItem;
import com.example.android.databinding.ItemOrderBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Order Adapter for customer order list
 * Displays order summary with status, items, and total
 */
public class OrderAdapter extends ListAdapter<Order, OrderAdapter.OrderViewHolder> {

    private OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
        void onViewDetailClick(Order order);
    }

    public OrderAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<Order> DIFF_CALLBACK = new DiffUtil.ItemCallback<Order>() {
        @Override
        public boolean areItemsTheSame(@NonNull Order oldItem, @NonNull Order newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Order oldItem, @NonNull Order newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId()) &&
                   (oldItem.getStatus() != null ? oldItem.getStatus().equals(newItem.getStatus()) : newItem.getStatus() == null) &&
                   (oldItem.getTotalAmount() == newItem.getTotalAmount());
        }
    };

    public void setOnOrderClickListener(OnOrderClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemOrderBinding binding = ItemOrderBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new OrderViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        private final ItemOrderBinding binding;

        OrderViewHolder(ItemOrderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Order order) {
            // Order number
            String shortId = order.getId() != null ? order.getId().substring(0, Math.min(8, order.getId().length())).toUpperCase() : "";
            binding.tvOrderNumber.setText(itemView.getContext().getString(R.string.order_number, shortId));

            // Date
            binding.tvDate.setText(formatDate(order.getCreatedAt()));

            // Status
            binding.tvStatus.setText(order.getStatusDisplayName());
            binding.tvStatus.setBackgroundResource(getStatusBackground(order.getStatus()));

            // Items preview
            binding.tvItems.setText(getItemsPreview(order));

            // Total
            binding.tvTotal.setText(itemView.getContext().getString(R.string.total) + ": " + CurrencyFormatter.format(order.getTotalAmount()));

            // Click listeners
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onOrderClick(order);
                }
            });

            binding.tvViewDetail.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onViewDetailClick(order);
                }
            });
        }

        private String formatDate(String dateString) {
            if (dateString == null || dateString.isEmpty()) {
                return "";
            }
            try {
                // Typical ISO 8601 format from Node.js/MongoDB
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy • HH:mm", new Locale("vi", "VN"));
                Date date = inputFormat.parse(dateString);
                return date != null ? outputFormat.format(date) : dateString;
            } catch (Exception e) {
                return dateString;
            }
        }

        private String getItemsPreview(Order order) {
            if (order.getItems() != null && !order.getItems().isEmpty()) {
                StringBuilder sb = new StringBuilder();
                int count = 0;
                for (OrderItem item : order.getItems()) {
                    if (count > 0) sb.append(", ");
                    sb.append(item.getQuantity())
                      .append("x ")
                      .append(item.getItemName());
                    count++;
                    if (count >= 3) {
                        sb.append("...");
                        break;
                    }
                }
                return sb.toString();
            }
            return order.getOrderTypeDisplayName();
        }

        private int getStatusBackground(String status) {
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
