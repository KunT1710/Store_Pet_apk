package com.example.android.ui.admin.customer;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.R;
import com.example.android.data.model.user.Customer;
import com.example.android.databinding.ItemCustomerBinding;

/**
 * Customer Management Adapter
 */
public class CustomerManageAdapter extends ListAdapter<Customer, CustomerManageAdapter.CustomerViewHolder> {

    private OnCustomerClickListener clickListener;
    private OnCustomerCallListener callListener;

    public interface OnCustomerClickListener {
        void onCustomerClick(Customer customer);
    }

    public interface OnCustomerCallListener {
        void onCustomerCall(Customer customer);
    }

    public CustomerManageAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<Customer> DIFF_CALLBACK = new DiffUtil.ItemCallback<Customer>() {
        @Override
        public boolean areItemsTheSame(@NonNull Customer oldItem, @NonNull Customer newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Customer oldItem, @NonNull Customer newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }
    };

    public void setOnCustomerClickListener(OnCustomerClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnCustomerCallListener(OnCustomerCallListener listener) {
        this.callListener = listener;
    }

    @NonNull
    @Override
    public CustomerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCustomerBinding binding = ItemCustomerBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CustomerViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CustomerViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class CustomerViewHolder extends RecyclerView.ViewHolder {
        private final ItemCustomerBinding binding;

        CustomerViewHolder(ItemCustomerBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Customer customer) {
            binding.tvName.setText(customer.getDisplayName());
            binding.tvEmail.setText(customer.getEmail());
            binding.tvPhone.setText(customer.getPhone());
            binding.tvPhone.setOnClickListener(v -> {
                if (callListener != null) {
                    callListener.onCustomerCall(customer);
                }
            });
            binding.tvMembership.setText(customer.getMembershipDisplayName());
            binding.tvMembership.setBackgroundColor(customer.getMembershipColor());

            // Click listener cho item
            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onCustomerClick(customer);
                }
            });

            // Gán các giá trị thống kê (Mock data hoặc từ object nếu có)
            binding.tvPetCount.setText("0"); 
            binding.tvOrderCount.setText("0");
            binding.tvTotalSpent.setText("0đ");
        }
    }
}
