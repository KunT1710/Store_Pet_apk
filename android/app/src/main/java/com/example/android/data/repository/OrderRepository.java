package com.example.android.data.repository;

import android.content.Context;

import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.order.Order;
import com.example.android.data.model.order.Payment;
import com.example.android.data.source.remote.OrderRemoteDataSource;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository for order operations
 */
public class OrderRepository {

    private static OrderRepository instance;
    private final OrderRemoteDataSource remoteDataSource;

    private OrderRepository(Context context) {
        this.remoteDataSource = new OrderRemoteDataSource();
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new OrderRepository(context);
        }
    }

    public static OrderRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("OrderRepository not initialized");
        }
        return instance;
    }

    // ============ Get Orders ============

    public void getMyOrders(OrderListCallback callback) {
        remoteDataSource.getMyOrders().enqueue(new Callback<ApiResponse<List<Order>>>() {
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

    public void getOrderById(String id, OrderCallback callback) {
        remoteDataSource.getOrderById(id).enqueue(new Callback<ApiResponse<Order>>() {
            @Override
            public void onResponse(Call<ApiResponse<Order>> call, Response<ApiResponse<Order>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Order>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Create Order ============

    public void createOrder(OrderRemoteDataSource.OrderRequest request, OrderCallback callback) {
        remoteDataSource.createOrder(request).enqueue(new Callback<ApiResponse<Order>>() {
            @Override
            public void onResponse(Call<ApiResponse<Order>> call, Response<ApiResponse<Order>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Order>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Update Order Status ============

    public void updateOrderStatus(String id, String status, OrderCallback callback) {
        remoteDataSource.updateOrderStatus(id, status).enqueue(new Callback<ApiResponse<Order>>() {
            @Override
            public void onResponse(Call<ApiResponse<Order>> call, Response<ApiResponse<Order>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Order>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Cancel Order ============

    public void cancelOrder(String id, String reason, OrderCallback callback) {
        remoteDataSource.cancelOrder(id, reason).enqueue(new Callback<ApiResponse<Order>>() {
            @Override
            public void onResponse(Call<ApiResponse<Order>> call, Response<ApiResponse<Order>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Order>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Payments ============

    public void createPayment(OrderRemoteDataSource.PaymentRequest request, PaymentCallback callback) {
        remoteDataSource.createPayment(request).enqueue(new Callback<ApiResponse<Payment>>() {
            @Override
            public void onResponse(Call<ApiResponse<Payment>> call, Response<ApiResponse<Payment>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Payment>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void getPaymentByOrder(String orderId, PaymentCallback callback) {
        remoteDataSource.getPaymentByOrder(orderId).enqueue(new Callback<ApiResponse<Payment>>() {
            @Override
            public void onResponse(Call<ApiResponse<Payment>> call, Response<ApiResponse<Payment>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Payment>> call, Throwable t) {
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

    public interface OrderCallback extends SingleCallback<Order> {
    }

    public interface OrderListCallback extends ListCallback<Order> {
    }

    public interface PaymentCallback extends SingleCallback<Payment> {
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

