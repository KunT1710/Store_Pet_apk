package com.example.android.ui.customer.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.DiffUtil;

import com.bumptech.glide.Glide;
import com.example.android.R;
import com.example.android.core.utils.CurrencyFormatter;
import com.example.android.data.model.order.CartItem;
import com.example.android.databinding.FragmentCartBinding;
import com.example.android.databinding.ItemCartBinding;
import com.example.android.ui.customer.MainActivity;

import java.util.List;

public class CartFragment extends Fragment {

    private FragmentCartBinding binding;
    private CartViewModel viewModel;
    private CartAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCartBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(CartViewModel.class);

        setupRecyclerView();
        setupListeners();
        observeData();
    }

    private void setupRecyclerView() {
        adapter = new CartAdapter(new CartAdapter.CartItemListener() {
            @Override
            public void onQuantityChanged(CartItem item, int newQuantity) {
                viewModel.updateQuantity(item.getProduct().getId(), newQuantity);
            }

            @Override
            public void onDeleteItem(CartItem item) {
                viewModel.removeFromCart(item.getProduct().getId());
            }
        });
        binding.rvCartItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCartItems.setAdapter(adapter);
    }

    private void setupListeners() {
        binding.btnCheckout.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                MainActivity activity = (MainActivity) getActivity();
                if (!activity.isLoggedIn()) {
                    activity.showLoginScreen();
                    return;
                }
                
                List<CartItem> items = viewModel.getCartItems().getValue();
                if (items == null || items.isEmpty()) {
                    Toast.makeText(requireContext(), R.string.cart_empty, Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // TODO: Navigate to checkout screen
                Toast.makeText(requireContext(), "Tiến hành thanh toán", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void observeData() {
        viewModel.getCartItems().observe(getViewLifecycleOwner(), items -> {
            if (items == null || items.isEmpty()) {
                binding.emptyState.setVisibility(View.VISIBLE);
                binding.rvCartItems.setVisibility(View.GONE);
                binding.checkoutContainer.setVisibility(View.GONE);
            } else {
                binding.emptyState.setVisibility(View.GONE);
                binding.rvCartItems.setVisibility(View.VISIBLE);
                binding.checkoutContainer.setVisibility(View.VISIBLE);
                adapter.submitList(items);
                binding.tvTotal.setText(CurrencyFormatter.format(viewModel.getTotalAmount()));
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // Adapter class
    private static class CartAdapter extends ListAdapter<CartItem, CartAdapter.ViewHolder> {
        
        interface CartItemListener {
            void onQuantityChanged(CartItem item, int newQuantity);
            void onDeleteItem(CartItem item);
        }

        private final CartItemListener listener;

        CartAdapter(CartItemListener listener) {
            super(new DiffUtil.ItemCallback<CartItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull CartItem oldItem, @NonNull CartItem newItem) {
                    return oldItem.getProduct().getId().equals(newItem.getProduct().getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull CartItem oldItem, @NonNull CartItem newItem) {
                    return oldItem.getQuantity() == newItem.getQuantity() &&
                           oldItem.getProduct().getPrice() == newItem.getProduct().getPrice();
                }
            });
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemCartBinding binding = ItemCartBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            holder.bind(getItem(position), listener);
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            private final ItemCartBinding binding;

            ViewHolder(ItemCartBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }

            void bind(CartItem item, CartItemListener listener) {
                binding.tvProductName.setText(item.getProduct().getName());
                binding.tvPrice.setText(item.getProduct().getFormattedPrice());
                binding.tvQuantity.setText(String.valueOf(item.getQuantity()));

                if (item.getProduct().getImage() != null && !item.getProduct().getImage().isEmpty()) {
                    Glide.with(itemView.getContext())
                        .load(item.getProduct().getImage())
                        .placeholder(R.drawable.ic_image_placeholder)
                        .into(binding.ivProductImage);
                }

                binding.btnDecrease.setOnClickListener(v -> listener.onQuantityChanged(item, item.getQuantity() - 1));
                binding.btnIncrease.setOnClickListener(v -> listener.onQuantityChanged(item, item.getQuantity() + 1));
                binding.btnDelete.setOnClickListener(v -> listener.onDeleteItem(item));
            }
        }
    }
}
