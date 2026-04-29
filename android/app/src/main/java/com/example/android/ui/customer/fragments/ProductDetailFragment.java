package com.example.android.ui.customer.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.android.R;
import com.example.android.data.model.product.Product;
import com.example.android.data.repository.ProductRepository;
import com.example.android.databinding.FragmentProductDetailBinding;
import com.example.android.ui.customer.MainActivity;

import java.util.List;

public class ProductDetailFragment extends Fragment {

    private FragmentProductDetailBinding binding;
    private ProductRepository repository;
    private Product product;
    private int quantity = 1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProductDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = ProductRepository.getInstance();

        setupListeners();
        loadProduct();
    }

    private void setupListeners() {
        binding.toolbar.setNavigationOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });

        // Quantity controls
        binding.btnDecrease.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                binding.tvQuantity.setText(String.valueOf(quantity));
            }
        });

        binding.btnIncrease.setOnClickListener(v -> {
            quantity++;
            binding.tvQuantity.setText(String.valueOf(quantity));
        });

        // Add to cart
        binding.btnAddToCart.setOnClickListener(v -> {
            addToCart();
        });

        // Favorite
        binding.fabFavorite.setOnClickListener(v -> {
            toggleFavorite();
        });
    }

    private void loadProduct() {
        if (getArguments() != null) {
            String productId = getArguments().getString("productId");
            if (productId != null) {
                repository.getProductById(productId, new ProductRepository.ProductCallback() {
                    @Override
                    public void onSuccess(Product data) {
                        product = data;
                        displayProduct(data);
                    }

                    @Override
                    public void onError(String message) {
                        if (isAdded()) {
                            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        }
    }

    private void displayProduct(Product product) {
        binding.tvProductName.setText(product.getName());
        binding.tvCategory.setText(product.getCategoryName());
        binding.tvDescription.setText(product.getDescription());
        binding.tvPrice.setText(product.getFormattedPrice());
        
        // Rating and reviews (Default or from model if available)
        binding.tvRating.setText("5.0"); // Tạm thời để mặc định nếu model chưa có
        binding.tvReviewCount.setText("(0 đánh giá)");
        binding.tvSoldCount.setText("Đã bán 0");

        // Load image
        Glide.with(this)
                .load(product.getImage())
                .placeholder(R.drawable.ic_image_placeholder)
                .error(R.drawable.ic_image_placeholder)
                .into(binding.ivProductImage);

        // Stock status
        if (product.getStockQuantity() > 0) {
            binding.tvStockStatus.setText("Còn hàng");
            binding.tvStockStatus.setBackgroundResource(R.drawable.bg_badge_success);
            binding.btnAddToCart.setEnabled(true);
        } else {
            binding.tvStockStatus.setText("Hết hàng");
            binding.tvStockStatus.setBackgroundResource(R.drawable.bg_badge_error);
            binding.btnAddToCart.setEnabled(false);
        }

        // Setup detail rows (Brand, Weight, Origin)
        binding.detailBrand.tvLabel.setText("Thương hiệu");
        binding.detailBrand.tvValue.setText("Royal Canin"); // Giả định hoặc từ model

        binding.detailWeight.tvLabel.setText("Trọng lượng");
        binding.detailWeight.tvValue.setText("2kg");

        binding.detailOrigin.tvLabel.setText("Xuất xứ");
        binding.detailOrigin.tvValue.setText("Pháp");
    }

    private void addToCart() {
        if (getActivity() instanceof MainActivity) {
            MainActivity mainActivity = (MainActivity) getActivity();
            if (!mainActivity.isLoggedIn()) {
                mainActivity.showLoginScreen();
                return;
            }
            
            // Logic thêm vào giỏ hàng ở đây
            Toast.makeText(requireContext(), "Đã thêm " + quantity + " sản phẩm vào giỏ hàng", Toast.LENGTH_SHORT).show();
        }
    }

    private void toggleFavorite() {
        if (product != null) {
            Toast.makeText(requireContext(), "Đã cập nhật trạng thái yêu thích", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
