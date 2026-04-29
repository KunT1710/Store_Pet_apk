package com.example.android.data.repository;

import android.content.Context;

import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.review.Review;
import com.example.android.data.source.remote.ReviewRemoteDataSource;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository for review operations
 */
public class ReviewRepository {

    private static ReviewRepository instance;
    private final ReviewRemoteDataSource remoteDataSource;

    private ReviewRepository(Context context) {
        this.remoteDataSource = new ReviewRemoteDataSource();
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new ReviewRepository(context);
        }
    }

    public static ReviewRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("ReviewRepository not initialized");
        }
        return instance;
    }

    // ============ Get Reviews ============

    public void getServiceReviews(String serviceId, ReviewCallback<List<Review>> callback) {
        remoteDataSource.getServiceReviews(serviceId).enqueue(new Callback<ApiResponse<List<Review>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Review>>> call, 
                                 Response<ApiResponse<List<Review>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Review>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void getReviewsByAppointment(String appointmentId, ReviewCallback<List<Review>> callback) {
        remoteDataSource.getReviewsByAppointment(appointmentId).enqueue(new Callback<ApiResponse<List<Review>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Review>>> call, 
                                 Response<ApiResponse<List<Review>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Review>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void getReviewsByPet(String petId, ReviewCallback<List<Review>> callback) {
        remoteDataSource.getReviewsByPet(petId).enqueue(new Callback<ApiResponse<List<Review>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Review>>> call, 
                                 Response<ApiResponse<List<Review>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Review>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void getMyReviews(ReviewCallback<List<Review>> callback) {
        remoteDataSource.getMyReviews().enqueue(new Callback<ApiResponse<List<Review>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Review>>> call, 
                                 Response<ApiResponse<List<Review>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Review>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Create Review ============

    public void createReview(String customerId, String appointmentId, String serviceId, 
                           int rating, String comment, ReviewCallback<Review> callback) {
        ReviewRemoteDataSource.ReviewRequest request = new ReviewRemoteDataSource.ReviewRequest();
        request.customerId = customerId;
        request.appointmentId = appointmentId;
        request.serviceId = serviceId;
        request.rating = rating;
        request.comment = comment;

        remoteDataSource.createReview(request).enqueue(new Callback<ApiResponse<Review>>() {
            @Override
            public void onResponse(Call<ApiResponse<Review>> call, Response<ApiResponse<Review>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Review>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // Overload for simple case
    public void createReview(String serviceId, String petId, int rating, String comment, 
                           ReviewCallback<Review> callback) {
        createReview(null, null, serviceId, rating, comment, callback);
    }

    // ============ Get Rating Stats ============

    public void getServiceRatingStats(String serviceId, ReviewCallback<ReviewRemoteDataSource.RatingStats> callback) {
        remoteDataSource.getServiceRatingStats(serviceId).enqueue(new Callback<ApiResponse<ReviewRemoteDataSource.RatingStats>>() {
            @Override
            public void onResponse(Call<ApiResponse<ReviewRemoteDataSource.RatingStats>> call, 
                                 Response<ApiResponse<ReviewRemoteDataSource.RatingStats>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<ReviewRemoteDataSource.RatingStats> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        callback.onSuccess(apiResponse.getData());
                    } else {
                        callback.onError(apiResponse.getMessage() != null ? 
                                apiResponse.getMessage() : "Không thể lấy đánh giá");
                    }
                } else {
                    callback.onError("Lỗi: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<ReviewRemoteDataSource.RatingStats>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Response Handlers ============

    private <T> void handleListResponse(Response<ApiResponse<List<T>>> response, 
                                        ReviewCallback<List<T>> callback) {
        if (response.isSuccessful() && response.body() != null) {
            ApiResponse<List<T>> apiResponse = response.body();
            if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                callback.onSuccess(apiResponse.getData());
            } else {
                callback.onError(apiResponse.getMessage() != null ? 
                        apiResponse.getMessage() : "Không có dữ liệu");
            }
        } else {
            callback.onError("Lỗi: " + response.message());
        }
    }

    private <T> void handleSingleResponse(Response<ApiResponse<T>> response, 
                                          ReviewCallback<T> callback) {
        if (response.isSuccessful() && response.body() != null) {
            ApiResponse<T> apiResponse = response.body();
            if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                callback.onSuccess(apiResponse.getData());
            } else {
                callback.onError(apiResponse.getMessage() != null ? 
                        apiResponse.getMessage() : "Không tìm thấy");
            }
        } else {
            callback.onError("Lỗi: " + response.message());
        }
    }

    // ============ Callbacks ============

    public interface ReviewCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }

    public interface SimpleCallback {
        void onSuccess();
        void onError(String message);
    }

    public interface SingleCallback<T> {
        void onSuccess(T item);
        void onError(String message);
    }

    public interface ListCallback<T> {
        void onSuccess(List<T> items);
        void onError(String message);
    }
}



