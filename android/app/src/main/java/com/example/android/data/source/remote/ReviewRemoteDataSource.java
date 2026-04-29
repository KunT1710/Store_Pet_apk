package com.example.android.data.source.remote;

import com.example.android.core.network.RetrofitClient;
import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.review.Review;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;

/**
 * Remote data source for review operations
 */
public class ReviewRemoteDataSource {

    private final Retrofit retrofit;

    public ReviewRemoteDataSource() {
        this.retrofit = RetrofitClient.getInstance().getRetrofit();
    }

    private ReviewService createService() {
        return retrofit.create(ReviewService.class);
    }

    // Get all reviews (Admin)
    public Call<ApiResponse<List<Review>>> getReviews() {
        return createService().getReviews(null);
    }

    // Get reviews with filters
    public Call<ApiResponse<List<Review>>> getReviews(Map<String, Object> params) {
        return createService().getReviewsWithParams(params);
    }

    // Get reviews for service
    public Call<ApiResponse<List<Review>>> getServiceReviews(String serviceId) {
        return createService().getServiceReviews(serviceId);
    }

    // Get reviews by appointment
    public Call<ApiResponse<List<Review>>> getReviewsByAppointment(String appointmentId) {
        return createService().getReviewsByAppointment(appointmentId);
    }

    // Get reviews by pet
    public Call<ApiResponse<List<Review>>> getReviewsByPet(String petId) {
        return createService().getReviewsByPet(petId);
    }

    // Get reviews by customer
    public Call<ApiResponse<List<Review>>> getMyReviews() {
        return createService().getMyReviews();
    }

    // Get review by ID
    public Call<ApiResponse<Review>> getReviewById(String id) {
        return createService().getReviewById(id);
    }

    // Create review
    public Call<ApiResponse<Review>> createReview(ReviewRequest request) {
        return createService().createReview(request);
    }

    // Delete review (Admin)
    public Call<ApiResponse> deleteReview(String id) {
        return createService().deleteReview(id);
    }

    // Get service rating stats
    public Call<ApiResponse<RatingStats>> getServiceRatingStats(String serviceId) {
        return createService().getServiceRatingStats(serviceId);
    }

    /**
     * Review API Service interface
     */
    public interface ReviewService {

        @GET("reviews")
        Call<ApiResponse<List<Review>>> getReviews(@Query("page") Integer page);

        @GET("reviews")
        Call<ApiResponse<List<Review>>> getReviewsWithParams(@QueryMap Map<String, Object> params);

        @GET("reviews/service/{serviceId}")
        Call<ApiResponse<List<Review>>> getServiceReviews(@Path("serviceId") String serviceId);

        @GET("reviews/appointment/{appointmentId}")
        Call<ApiResponse<List<Review>>> getReviewsByAppointment(@Path("appointmentId") String appointmentId);

        @GET("reviews/pet/{petId}")
        Call<ApiResponse<List<Review>>> getReviewsByPet(@Path("petId") String petId);

        @GET("reviews/my")
        Call<ApiResponse<List<Review>>> getMyReviews();

        @GET("reviews/{id}")
        Call<ApiResponse<Review>> getReviewById(@Path("id") String id);

        @POST("reviews")
        Call<ApiResponse<Review>> createReview(@Body ReviewRequest request);

        @DELETE("reviews/{id}")
        Call<ApiResponse> deleteReview(@Path("id") String id);

        @GET("reviews/service/{serviceId}/stats")
        Call<ApiResponse<RatingStats>> getServiceRatingStats(@Path("serviceId") String serviceId);
    }

    /**
     * Review creation request
     */
    public static class ReviewRequest {
        public String customerId;
        public String appointmentId;
        public String serviceId;
        public String petId;
        public int rating;
        public String comment;
    }

    /**
     * Rating statistics
     */
    public static class RatingStats {
        public float averageRating;
        public int totalReviews;
        public int fiveStars;
        public int fourStars;
        public int threeStars;
        public int twoStars;
        public int oneStar;
    }
}
