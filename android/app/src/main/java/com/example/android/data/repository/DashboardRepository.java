package com.example.android.data.repository;

import android.content.Context;

import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.dashboard.DashboardSummary;
import com.example.android.data.model.dashboard.LowStockProduct;
import com.example.android.data.model.dashboard.RevenueStat;
import com.example.android.data.model.dashboard.TopService;
import com.example.android.data.model.order.Order;
import com.example.android.data.source.remote.DashboardRemoteDataSource;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository for dashboard/statistics operations
 */
public class DashboardRepository {

    private static DashboardRepository instance;
    private final DashboardRemoteDataSource remoteDataSource;

    private DashboardRepository(Context context) {
        this.remoteDataSource = new DashboardRemoteDataSource();
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new DashboardRepository(context);
        }
    }

    public static DashboardRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("DashboardRepository not initialized");
        }
        return instance;
    }

    // ============ Dashboard Summary ============

    public void getDashboardSummary(DashboardCallback callback) {
        remoteDataSource.getDashboardSummary().enqueue(new Callback<ApiResponse<DashboardSummary>>() {
            @Override
            public void onResponse(Call<ApiResponse<DashboardSummary>> call, 
                                 Response<ApiResponse<DashboardSummary>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<DashboardSummary> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        callback.onSuccess(apiResponse.getData());
                    } else {
                        callback.onError(apiResponse.getMessage() != null ? 
                                apiResponse.getMessage() : "Không thể lấy dữ liệu dashboard");
                    }
                } else {
                    callback.onError("Lỗi: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<DashboardSummary>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Revenue Stats ============

    public void getRevenueStats(String period, RevenueStatsCallback callback) {
        remoteDataSource.getRevenueStats(period).enqueue(new Callback<ApiResponse<List<RevenueStat>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<RevenueStat>>> call, 
                                 Response<ApiResponse<List<RevenueStat>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<RevenueStat>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Top Products ============

    public void getTopProducts(int limit, TopProductsCallback callback) {
        remoteDataSource.getTopProducts(limit).enqueue(new Callback<ApiResponse<List<DashboardRemoteDataSource.TopProduct>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<DashboardRemoteDataSource.TopProduct>>> call, 
                                 Response<ApiResponse<List<DashboardRemoteDataSource.TopProduct>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<DashboardRemoteDataSource.TopProduct>> apiResponse = response.body();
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

            @Override
            public void onFailure(Call<ApiResponse<List<DashboardRemoteDataSource.TopProduct>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Top Services ============

    public void getTopServices(int limit, TopServicesCallback callback) {
        remoteDataSource.getTopServices(limit).enqueue(new Callback<ApiResponse<List<TopService>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<TopService>>> call, 
                                 Response<ApiResponse<List<TopService>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<TopService>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Low Stock Products ============

    public void getLowStockProducts(int limit, LowStockCallback callback) {
        remoteDataSource.getLowStockProducts(limit).enqueue(new Callback<ApiResponse<List<LowStockProduct>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<LowStockProduct>>> call, 
                                 Response<ApiResponse<List<LowStockProduct>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<LowStockProduct>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Recent Orders ============

    public void getRecentOrders(int limit, RecentOrdersCallback callback) {
        remoteDataSource.getRecentOrders(limit).enqueue(new Callback<ApiResponse<List<Order>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Order>>> call, 
                                 Response<ApiResponse<List<Order>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Order>>> call, Throwable t) {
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

    // ============ Callbacks ============

    public interface DashboardCallback extends SingleCallback<DashboardSummary> {}

    public interface RevenueStatsCallback extends ListCallback<RevenueStat> {}

    public interface TopProductsCallback extends ListCallback<DashboardRemoteDataSource.TopProduct> {}

    public interface TopServicesCallback extends ListCallback<TopService> {}

    public interface LowStockCallback extends ListCallback<LowStockProduct> {}

    public interface RecentOrdersCallback extends ListCallback<Order> {}

    public interface ListCallback<T> {
        void onSuccess(List<T> items);
        void onError(String message);
    }

    public interface SingleCallback<T> {
        void onSuccess(T item);
        void onError(String message);
    }
}




