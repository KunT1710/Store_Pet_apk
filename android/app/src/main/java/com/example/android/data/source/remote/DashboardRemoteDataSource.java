package com.example.android.data.source.remote;

import com.example.android.core.network.RetrofitClient;
import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.dashboard.DashboardSummary;
import com.example.android.data.model.dashboard.LowStockProduct;
import com.example.android.data.model.dashboard.RevenueStat;
import com.example.android.data.model.dashboard.TopService;
import com.example.android.data.model.order.Order;
import com.example.android.data.model.product.Product;
import com.example.android.data.model.service.Service;

import java.util.List;

import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Remote data source for dashboard/statistics operations
 */
public class DashboardRemoteDataSource {

    private final Retrofit retrofit;

    public DashboardRemoteDataSource() {
        this.retrofit = RetrofitClient.getInstance().getRetrofit();
    }

    private DashboardService createService() {
        return retrofit.create(DashboardService.class);
    }

    // Get dashboard summary
    public Call<ApiResponse<DashboardSummary>> getDashboardSummary() {
        return createService().getDashboardSummary();
    }

    // Get revenue statistics
    public Call<ApiResponse<List<RevenueStat>>> getRevenueStats(String period) {
        return createService().getRevenueStats(period);
    }

    // Get top products
    public Call<ApiResponse<List<TopProduct>>> getTopProducts(int limit) {
        return createService().getTopProducts(limit);
    }

    // Get top services
    public Call<ApiResponse<List<TopService>>> getTopServices(int limit) {
        return createService().getTopServices(limit);
    }

    // Get low stock products
    public Call<ApiResponse<List<LowStockProduct>>> getLowStockProducts(int limit) {
        return createService().getLowStockProducts(limit);
    }

    // Get recent orders
    public Call<ApiResponse<List<Order>>> getRecentOrders(int limit) {
        return createService().getRecentOrders(limit);
    }

    // Get today's appointments count
    public Call<ApiResponse<Integer>> getTodayAppointmentsCount() {
        return createService().getTodayAppointmentsCount();
    }

    /**
     * Dashboard API Service interface
     */
    public interface DashboardService {

        @GET("dashboard")
        Call<ApiResponse<DashboardSummary>> getDashboardSummary();

        @GET("dashboard/revenue")
        Call<ApiResponse<List<RevenueStat>>> getRevenueStats(@Query("period") String period);

        @GET("dashboard/top-products")
        Call<ApiResponse<List<TopProduct>>> getTopProducts(@Query("limit") int limit);

        @GET("dashboard/top-services")
        Call<ApiResponse<List<TopService>>> getTopServices(@Query("limit") int limit);

        @GET("dashboard/low-stock")
        Call<ApiResponse<List<LowStockProduct>>> getLowStockProducts(@Query("limit") int limit);

        @GET("orders/recent")
        Call<ApiResponse<List<Order>>> getRecentOrders(@Query("limit") int limit);

        @GET("appointments/today/count")
        Call<ApiResponse<Integer>> getTodayAppointmentsCount();
    }

    /**
     * Top product response
     */
    public static class TopProduct {
        public Product product;
        public int soldQuantity;
        public double revenue;
    }
}
