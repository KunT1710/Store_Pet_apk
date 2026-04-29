package com.example.android.ui.customer.pet.review;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.session.SessionManager;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.review.Review;
import com.example.android.data.repository.ReviewRepository;

/**
 * ViewModel for Review Create screen - Customer app
 */
public class ReviewCreateViewModel extends ViewModel {

    private final ReviewRepository reviewRepository;
    private final SessionManager sessionManager;

    // Create result
    private final MutableLiveData<UiState<Review>> createState = new MutableLiveData<>();
    public LiveData<UiState<Review>> getCreateState() {
        return createState;
    }

    // Form data
    private String appointmentId;
    private String serviceId;
    private int rating = 5;

    public ReviewCreateViewModel() {
        this.reviewRepository = ReviewRepository.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }

    public void init(String appointmentId, String serviceId) {
        this.appointmentId = appointmentId;
        this.serviceId = serviceId;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public void createReview(String comment) {
        // Validation
        if (comment == null || comment.trim().isEmpty()) {
            createState.setValue(UiState.error("Vui lòng nhập nội dung đánh giá"));
            return;
        }

        if (rating < 1 || rating > 5) {
            createState.setValue(UiState.error("Vui lòng chọn số sao đánh giá"));
            return;
        }

        createState.setValue(UiState.loading());

        String customerId = sessionManager.getUserId();

        reviewRepository.createReview(
            customerId,
            appointmentId,
            serviceId,
            rating,
            comment,
            new ReviewRepository.ReviewCallback<Review>() {
                @Override
                public void onSuccess(Review review) {
                    createState.setValue(UiState.success(review));
                }

                @Override
                public void onError(String message) {
                    createState.setValue(UiState.error(message));
                }
            });
    }

    public int getRating() {
        return rating;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getServiceId() {
        return serviceId;
    }
}
