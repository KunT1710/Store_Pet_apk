package com.example.android.data.source.remote;

import com.example.android.core.network.RetrofitClient;
import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.promotion.Promotion;

import java.util.List;

import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Remote data source for promotion operations
 */
public class PromotionRemoteDataSource {

    private final Retrofit retrofit;

    public PromotionRemoteDataSource() {
        this.retrofit = RetrofitClient.getInstance().getRetrofit();
    }

    private PromotionService createService() {
        return retrofit.create(PromotionService.class);
    }

    public Call<ApiResponse<List<Promotion>>> getActivePromotions() {
        return createService().getActivePromotions();
    }

    public Call<ApiResponse<List<Promotion>>> getMyPromotions() {
        return createService().getMyPromotions();
    }

    public Call<ApiResponse<List<Promotion>>> getAllPromotions() {
        return createService().getAllPromotions();
    }

    public Call<ApiResponse<Promotion>> getPromotionById(String id) {
        return createService().getPromotionById(id);
    }

    public Call<ApiResponse<Promotion>> validatePromotion(String code) {
        return createService().validatePromotion(code);
    }

    public Call<ApiResponse> applyPromotion(String code) {
        return createService().applyPromotion(code);
    }

    public Call<ApiResponse<Promotion>> createPromotion(Promotion promotion) {
        return createService().createPromotion(promotion);
    }

    public Call<ApiResponse<Promotion>> updatePromotion(String id, Promotion promotion) {
        return createService().updatePromotion(id, promotion);
    }

    public Call<ApiResponse> deletePromotion(String id) {
        return createService().deletePromotion(id);
    }

    public Call<ApiResponse<Promotion>> togglePromotionStatus(String id, boolean isActive) {
        return createService().togglePromotionStatus(id, new ToggleStatusRequest(isActive));
    }

    /**
     * Promotion API Service interface
     */
    public interface PromotionService {

        @GET("promotions/active")
        Call<ApiResponse<List<Promotion>>> getActivePromotions();

        @GET("promotions/my-promotions")
        Call<ApiResponse<List<Promotion>>> getMyPromotions();

        @GET("promotions")
        Call<ApiResponse<List<Promotion>>> getAllPromotions();

        @GET("promotions/{id}")
        Call<ApiResponse<Promotion>> getPromotionById(@Path("id") String id);

        @POST("promotions/validate")
        Call<ApiResponse<Promotion>> validatePromotion(@Query("code") String code);

        @POST("promotions/apply")
        Call<ApiResponse> applyPromotion(@Query("code") String code);

        @POST("promotions")
        Call<ApiResponse<Promotion>> createPromotion(@Body Promotion promotion);

        @PUT("promotions/{id}")
        Call<ApiResponse<Promotion>> updatePromotion(@Path("id") String id, @Body Promotion promotion);

        @DELETE("promotions/{id}")
        Call<ApiResponse> deletePromotion(@Path("id") String id);

        @PUT("promotions/{id}/status")
        Call<ApiResponse<Promotion>> togglePromotionStatus(@Path("id") String id, @Body ToggleStatusRequest request);
    }

    /**
     * Request body for toggling status
     */
    public static class ToggleStatusRequest {
        public boolean isActive;
        
        public ToggleStatusRequest(boolean isActive) {
            this.isActive = isActive;
        }
    }
}
