package com.example.android.ui.customer.pet.service.detail;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.session.SessionManager;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.service.Service;
import com.example.android.data.model.service.ServicePrice;
import com.example.android.data.model.review.Review;
import com.example.android.data.repository.ServiceRepository;
import com.example.android.data.repository.ReviewRepository;

import java.util.List;

/**
 * ViewModel for Service Detail screen - Customer app
 */
public class ServiceDetailViewModel extends ViewModel {

    private final ServiceRepository serviceRepository;
    private final ReviewRepository reviewRepository;
    private final SessionManager sessionManager;

    // Service state
    private final MutableLiveData<UiState<Service>> serviceState = new MutableLiveData<>();
    public LiveData<UiState<Service>> getServiceState() {
        return serviceState;
    }

    // Prices by pet type
    private final MutableLiveData<UiState<List<ServicePrice>>> pricesState = new MutableLiveData<>();
    public LiveData<UiState<List<ServicePrice>>> getPricesState() {
        return pricesState;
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

    private String currentServiceId;

    public ServiceDetailViewModel() {
        this.serviceRepository = ServiceRepository.getInstance();
        this.reviewRepository = ReviewRepository.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }

    public void loadService(String serviceId) {
        this.currentServiceId = serviceId;

        serviceState.setValue(UiState.loading());

        serviceRepository.getServiceById(serviceId, new ServiceRepository.ServiceCallback() {
            @Override
            public void onSuccess(Service service) {
                serviceState.setValue(UiState.success(service));
                loadPrices(serviceId);
                loadReviews(serviceId);
            }

            @Override
            public void onError(String message) {
                serviceState.setValue(UiState.error(message));
            }
        });
    }

    public void loadPrices(String serviceId) {
        pricesState.setValue(UiState.loading());

        serviceRepository.getServicePrices(serviceId, new ServiceRepository.ServicePriceListCallback() {
            @Override
            public void onSuccess(List<ServicePrice> prices) {
                if (prices != null && !prices.isEmpty()) {
                    pricesState.setValue(UiState.success(prices));
                } else {
                    pricesState.setValue(UiState.empty());
                }
            }

            @Override
            public void onError(String message) {
                pricesState.setValue(UiState.error(message));
            }
        });
    }

    public void loadReviews(String serviceId) {
        reviewsState.setValue(UiState.loading());

        reviewRepository.getServiceReviews(serviceId, new ReviewRepository.ReviewCallback<List<Review>>() {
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
        ratingStats.setValue(new RatingStats(average, total, countByStar));
    }

    public void refresh() {
        if (currentServiceId != null) {
            loadService(currentServiceId);
        }
    }

    public String getCurrentServiceId() {
        return currentServiceId;
    }

    public boolean canBookAppointment() {
        return sessionManager.isLoggedIn();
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
