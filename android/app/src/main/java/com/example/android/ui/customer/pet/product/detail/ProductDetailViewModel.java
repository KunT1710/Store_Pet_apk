package com.example.android.ui.customer.pet.product.detail;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.session.SessionManager;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.product.Product;
import com.example.android.data.model.review.Review;
import com.example.android.data.repository.CartRepository;
import com.example.android.data.repository.ProductRepository;
import com.example.android.data.repository.ReviewRepository;

import java.util.List;

/**
 * ViewModel for Product Detail screen - Customer app
 */
public class ProductDetailViewModel extends ViewModel {

    private final ProductRepository productRepository;
    private final ReviewRepository reviewRepository;
    private final SessionManager sessionManager;
    private final CartRepository cartRepository;

    // Product state
    private final MutableLiveData<UiState<Product>> productState = new MutableLiveData<>();
    public LiveData<UiState<Product>> getProductState() {
        return productState;
    }

    // Reviews state
    private final MutableLiveData<UiState<List<Review>>> reviewsState = new MutableLiveData<>();
    public LiveData<UiState<List<Review>>> getReviewsState() {
        return reviewsState;
    }

    // Rating stats
    private final MutableLiveData<RatingStats> ratingStats = new MutableLiveData<>();
    public LiveData<RatingStats> getRatingStats() {
        return ratingStats;
    }

    // Add to cart result
    private final MutableLiveData<UiState<Boolean>> addToCartState = new MutableLiveData<>(UiState.idle());
    public LiveData<UiState<Boolean>> getAddToCartState() {
        return addToCartState;
    }

    private String currentProductId;

    public ProductDetailViewModel() {
        this.productRepository = ProductRepository.getInstance();
        this.reviewRepository = ReviewRepository.getInstance();
        this.sessionManager = SessionManager.getInstance();
        this.cartRepository = CartRepository.getInstance();
    }

    public void loadProduct(String productId) {
        this.currentProductId = productId;

        productState.setValue(UiState.loading());

        productRepository.getProductById(productId, new ProductRepository.ProductCallback() {
            @Override
            public void onSuccess(Product product) {
                productState.setValue(UiState.success(product));
                loadReviews(productId);
            }

            @Override
            public void onError(String message) {
                productState.setValue(UiState.error(message));
            }
        });
    }

    public void loadReviews(String productId) {
        reviewsState.setValue(UiState.loading());

        reviewRepository.getServiceReviews(productId, new ReviewRepository.ReviewCallback<List<Review>>() {
            @Override
            public void onSuccess(List<Review> reviews) {
                if (reviews != null && !reviews.isEmpty()) {
                    reviewsState.setValue(UiState.success(reviews));
                    calculateRatingStats(reviews);
                } else {
                    reviewsState.setValue(UiState.empty());
                }
            }

            @Override
            public void onError(String message) {
                reviewsState.setValue(UiState.error(message));
            }
        });
    }

    private void calculateRatingStats(List<Review> reviews) {
        int total = reviews.size();
        int sum = 0;
        int[] countByStar = {0, 0, 0, 0, 0};

        for (Review review : reviews) {
            sum += review.getRating();
            if (review.getRating() >= 1 && review.getRating() <= 5) {
                countByStar[review.getRating() - 1]++;
            }
        }

        float average = total > 0 ? (float) sum / total : 0;

        RatingStats stats = new RatingStats(average, total, countByStar);
        ratingStats.setValue(stats);
    }

    public void addToCart(int quantity) {
        if (!sessionManager.isLoggedIn()) {
            addToCartState.setValue(UiState.error("Vui lòng đăng nhập để mua hàng"));
            return;
        }

        Product product = productState.getValue() != null ? 
            productState.getValue().getDataOrNull() : null;

        if (product == null) {
            addToCartState.setValue(UiState.error("Không tìm thấy thông tin sản phẩm"));
            return;
        }

        if (product.isOutOfStock()) {
            addToCartState.setValue(UiState.error("Sản phẩm đã hết hàng"));
            return;
        }

        addToCartState.setValue(UiState.loading());
        cartRepository.addToCart(product, quantity);
        addToCartState.setValue(UiState.success(true));
    }

    public void toggleFavorite() {
        if (currentProductId == null) return;

        if (productRepository.isFavorite(currentProductId)) {
            productRepository.removeFromFavorites(currentProductId);
        } else {
            productRepository.addToFavorites(currentProductId);
        }
    }

    public boolean isFavorite() {
        return currentProductId != null && productRepository.isFavorite(currentProductId);
    }

    public void refresh() {
        if (currentProductId != null) {
            loadProduct(currentProductId);
        }
    }

    public boolean canAddToCart() {
        Product product = productState.getValue() != null ? 
            productState.getValue().getDataOrNull() : null;
        return product != null && !product.isOutOfStock() && sessionManager.isLoggedIn();
    }

    // Rating stats class
    public static class RatingStats {
        public final float averageRating;
        public final int totalReviews;
        public final int[] countByStar;

        public RatingStats(float averageRating, int totalReviews, int[] countByStar) {
            this.averageRating = averageRating;
            this.totalReviews = totalReviews;
            this.countByStar = countByStar;
        }

        public float getPercentage(int star) {
            if (totalReviews == 0) return 0;
            return (float) countByStar[star - 1] / totalReviews * 100;
        }
    }
}
