package com.example.android.ui.customer.pet.product.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.android.R;
import com.example.android.data.model.product.Product;
import com.example.android.data.model.review.Review;
import com.example.android.databinding.FragmentProductDetailBinding;
import com.example.android.databinding.ItemReviewBinding;

import java.util.List;

/**
 * Product Detail Fragment - Customer app
 */
public class ProductDetailFragment extends Fragment {

    private FragmentProductDetailBinding binding;
    private ProductDetailViewModel viewModel;
    private ReviewAdapter reviewAdapter;
    private String productId;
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

        if (getArguments() != null) {
            productId = getArguments().getString("productId");
        }

        if (productId == null) {
            Toast.makeText(requireContext(), R.string.error_product_not_found, Toast.LENGTH_SHORT).show();
            return;
        }

        viewModel = new ViewModelProvider(this).get(ProductDetailViewModel.class);

        setupUI();
        setupRecyclerView();
        setupListeners();
        observeData();

        viewModel.loadProduct(productId);
    }

    private void setupUI() {
        // XML does not have swipeRefresh, but we can call refresh on resume or via other means
    }

    private void setupRecyclerView() {
        reviewAdapter = new ReviewAdapter();
        binding.rvReviews.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvReviews.setAdapter(reviewAdapter);
    }

    private void setupListeners() {
        binding.toolbar.setNavigationOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });

        binding.fabFavorite.setOnClickListener(v -> {
            viewModel.toggleFavorite();
            updateFavoriteButton();
        });

        // Quantity controls
        binding.btnDecrease.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                binding.tvQuantity.setText(String.valueOf(quantity));
            }
        });

        binding.btnIncrease.setOnClickListener(v -> {
            Product product = viewModel.getProductState().getValue() != null ? 
                viewModel.getProductState().getValue().getDataOrNull() : null;
            if (product != null && quantity < product.getStockQuantity()) {
                quantity++;
                binding.tvQuantity.setText(String.valueOf(quantity));
            }
        });

        binding.btnAddToCart.setOnClickListener(v -> {
            viewModel.addToCart(quantity);
        });
    }

    private void observeData() {
        viewModel.getProductState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            if (state.isLoading()) {
                // Handle loading if progress bar is added to XML
            } else if (state.isSuccess()) {
                Product product = state.getDataOrNull();
                if (product != null) {
                    displayProduct(product);
                }
            } else if (state.isError()) {
                Toast.makeText(requireContext(), state.getMessageOrNull(), Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getReviewsState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;
            
            if (state.isSuccess() && state.getDataOrNull() != null) {
                reviewAdapter.submitList(state.getDataOrNull());
            }
        });

        viewModel.getRatingStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats != null) {
                binding.tvRating.setText(String.format("%.1f", stats.averageRating));
                binding.tvReviewCount.setText(String.format("(%d đánh giá)", stats.totalReviews));
            }
        });

        viewModel.getAddToCartState().observe(getViewLifecycleOwner(), state -> {
            if (state == null || state.isIdle()) return;

            if (state.isLoading()) {
                binding.btnAddToCart.setEnabled(false);
                binding.btnAddToCart.setText(R.string.loading);
            } else if (state.isSuccess()) {
                binding.btnAddToCart.setEnabled(true);
                binding.btnAddToCart.setText(R.string.add_to_cart);
                Toast.makeText(requireContext(), 
                    R.string.added_to_cart, Toast.LENGTH_SHORT).show();
            } else if (state.isError()) {
                binding.btnAddToCart.setEnabled(true);
                binding.btnAddToCart.setText(R.string.add_to_cart);
                Toast.makeText(requireContext(), 
                    state.getMessageOrNull(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayProduct(Product product) {
        // Image
        if (product.getImage() != null && !product.getImage().isEmpty()) {
            Glide.with(this)
                .load(product.getImage())
                .placeholder(R.drawable.ic_image)
                .into(binding.ivProductImage);
        }

        // Name
        binding.tvProductName.setText(product.getName());

        // Price
        binding.tvPrice.setText(product.getFormattedPrice());

        // Category
        if (product.getCategory() != null) {
            binding.tvCategory.setText(product.getCategory().getDisplayName());
        }

        // Description
        if (product.getDescription() != null && !product.getDescription().isEmpty()) {
            binding.tvDescription.setText(product.getDescription());
        }

        // Stock
        binding.tvStockStatus.setText(product.getStockStatus());
        binding.tvStockStatus.setBackgroundResource(product.isOutOfStock() ? 
                R.drawable.bg_badge_error : R.drawable.bg_badge_success);

        if (product.isOutOfStock()) {
            binding.btnAddToCart.setEnabled(false);
            binding.btnAddToCart.setText(R.string.out_of_stock);
        } else {
            binding.btnAddToCart.setEnabled(true);
            binding.btnAddToCart.setText(R.string.add_to_cart);
        }

        // Update favorite button
        updateFavoriteButton();
    }

    private void updateFavoriteButton() {
        boolean isFav = viewModel.isFavorite();
        binding.fabFavorite.setImageResource(
            isFav ? R.drawable.ic_favorite : R.drawable.ic_favorite_outline);
    }

    @Override
    public void onResume() {
        super.onResume();
        viewModel.refresh();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // Review Adapter
    private static class ReviewAdapter extends ListAdapter<Review, ReviewAdapter.ViewHolder> {

        ReviewAdapter() {
            super(new DiffUtil.ItemCallback<Review>() {
                @Override
                public boolean areItemsTheSame(@NonNull Review oldItem, @NonNull Review newItem) {
                    return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Review oldItem, @NonNull Review newItem) {
                    return (oldItem.getComment() != null ? oldItem.getComment().equals(newItem.getComment()) : newItem.getComment() == null) &&
                           oldItem.getRating() == newItem.getRating();
                }
            });
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemReviewBinding binding = ItemReviewBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            holder.bind(getItem(position));
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            private final ItemReviewBinding binding;

            ViewHolder(ItemReviewBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }

            void bind(Review review) {
                binding.tvUserName.setText(review.getCustomerName());
                binding.tvDate.setText(review.getCreatedAt());
                binding.tvReviewText.setText(review.getComment());
                
                // Rating stars
                int rating = review.getRating();
                setStarVisibility(rating);
                
                // Avatar
                if (review.getCustomerAvatar() != null && !review.getCustomerAvatar().isEmpty()) {
                    Glide.with(itemView.getContext())
                        .load(review.getCustomerAvatar())
                        .placeholder(R.drawable.ic_profile)
                        .into(binding.ivUserAvatar);
                }
            }

            private void setStarVisibility(int rating) {
                ImageView[] stars = {binding.ivStar1, binding.ivStar2, binding.ivStar3, binding.ivStar4, binding.ivStar5};
                for (int i = 0; i < stars.length; i++) {
                    stars[i].setAlpha(i < rating ? 1.0f : 0.3f);
                }
            }
        }
    }
}
