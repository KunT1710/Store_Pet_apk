package com.example.android.data.repository;

import android.content.Context;

import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.promotion.Promotion;
import com.example.android.data.source.remote.PromotionRemoteDataSource;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository for promotion operations
 */
public class PromotionRepository {

    private static PromotionRepository instance;
    private final PromotionRemoteDataSource remoteDataSource;

    private PromotionRepository(Context context) {
        this.remoteDataSource = new PromotionRemoteDataSource();
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new PromotionRepository(context);
        }
    }

    public static PromotionRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("PromotionRepository not initialized");
        }
        return instance;
    }

    // ============ Get Promotions ============

    public void getActivePromotions(PromotionListCallback callback) {
        remoteDataSource.getActivePromotions().enqueue(new Callback<ApiResponse<List<Promotion>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Promotion>>> call, 
                                 Response<ApiResponse<List<Promotion>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Promotion>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void getMyPromotions(PromotionListCallback callback) {
        remoteDataSource.getMyPromotions().enqueue(new Callback<ApiResponse<List<Promotion>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Promotion>>> call, 
                                 Response<ApiResponse<List<Promotion>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Promotion>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void getAllPromotions(PromotionListCallback callback) {
        remoteDataSource.getAllPromotions().enqueue(new Callback<ApiResponse<List<Promotion>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Promotion>>> call, 
                                 Response<ApiResponse<List<Promotion>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Promotion>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Get Promotion By ID ============

    public void getPromotionById(String id, PromotionCallback callback) {
        remoteDataSource.getPromotionById(id).enqueue(new Callback<ApiResponse<Promotion>>() {
            @Override
            public void onResponse(Call<ApiResponse<Promotion>> call, Response<ApiResponse<Promotion>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Promotion>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Validate Promotion ============

    public void validatePromotion(String code, ValidateCallback callback) {
        remoteDataSource.validatePromotion(code).enqueue(new Callback<ApiResponse<Promotion>>() {
            @Override
            public void onResponse(Call<ApiResponse<Promotion>> call, Response<ApiResponse<Promotion>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<Promotion> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        callback.onValid(apiResponse.getData());
                    } else {
                        callback.onInvalid(apiResponse.getMessage() != null ? 
                                apiResponse.getMessage() : "Mã không hợp lệ");
                    }
                } else {
                    callback.onInvalid("Mã không hợp lệ");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Promotion>> call, Throwable t) {
                callback.onInvalid("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Apply Promotion ============

    public void applyPromotion(String code, ApplyCallback callback) {
        remoteDataSource.applyPromotion(code).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse apiResponse = response.body();
                    if (apiResponse.isSuccess()) {
                        callback.onSuccess();
                    } else {
                        callback.onError(apiResponse.getMessage() != null ? 
                                apiResponse.getMessage() : "Áp dụng thất bại");
                    }
                } else {
                    callback.onError("Áp dụng thất bại");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Admin Operations ============

    public void createPromotion(Promotion promotion, PromotionCallback callback) {
        remoteDataSource.createPromotion(promotion).enqueue(new Callback<ApiResponse<Promotion>>() {
            @Override
            public void onResponse(Call<ApiResponse<Promotion>> call, Response<ApiResponse<Promotion>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Promotion>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void updatePromotion(String id, Promotion promotion, PromotionCallback callback) {
        remoteDataSource.updatePromotion(id, promotion).enqueue(new Callback<ApiResponse<Promotion>>() {
            @Override
            public void onResponse(Call<ApiResponse<Promotion>> call, Response<ApiResponse<Promotion>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Promotion>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void deletePromotion(String id, SimpleCallback callback) {
        remoteDataSource.deletePromotion(id).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    callback.onSuccess();
                } else {
                    callback.onError(response.body() != null ? 
                            response.body().getMessage() : "Xóa thất bại");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void togglePromotionStatus(String id, boolean isActive, PromotionCallback callback) {
        remoteDataSource.togglePromotionStatus(id, isActive).enqueue(new Callback<ApiResponse<Promotion>>() {
            @Override
            public void onResponse(Call<ApiResponse<Promotion>> call, Response<ApiResponse<Promotion>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Promotion>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Response Handlers ============

    private <T> void handleListResponse(Response<ApiResponse<List<T>>> response, 
                                        ListCallback<T> callback) {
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
                                          SingleCallback<T> callback) {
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

    public interface PromotionCallback extends SingleCallback<Promotion> {
    }

    public interface PromotionListCallback extends ListCallback<Promotion> {
    }

    public interface ValidateCallback {
        void onValid(Promotion promotion);
        void onInvalid(String message);
    }

    public interface ApplyCallback {
        void onSuccess();
        void onError(String message);
    }

    public interface SimpleCallback {
        void onSuccess();
        void onError(String message);
    }

    public interface ListCallback<T> {
        void onSuccess(List<T> items);
        void onError(String message);
    }

    public interface SingleCallback<T> {
        void onSuccess(T item);
        void onError(String message);
    }
}


