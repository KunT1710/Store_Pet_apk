package com.example.android.data.source.remote;

import com.example.android.core.network.RetrofitClient;
import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.order.Order;
import com.example.android.data.model.order.OrderItem;
import com.example.android.data.model.order.Payment;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;

/**
 * Remote data source for order operations
 */
public class OrderRemoteDataSource {

    private final Retrofit retrofit;

    public OrderRemoteDataSource() {
        this.retrofit = RetrofitClient.getInstance().getRetrofit();
    }

    private OrderService createService() {
        return retrofit.create(OrderService.class);
    }

    // ============ Orders ============

    // Get all orders (Admin/Staff)
    public Call<ApiResponse<List<Order>>> getOrders() {
        return createService().getOrders(null);
    }

    // Get orders with filters
    public Call<ApiResponse<List<Order>>> getOrders(Map<String, Object> params) {
        return createService().getOrdersWithParams(params);
    }

    // Get my orders (Customer)
    public Call<ApiResponse<List<Order>>> getMyOrders() {
        return createService().getMyOrders();
    }

    // Get order by ID
    public Call<ApiResponse<Order>> getOrderById(String id) {
        return createService().getOrderById(id);
    }

    // Create order
    public Call<ApiResponse<Order>> createOrder(OrderRequest request) {
        return createService().createOrder(request);
    }

    // Update order status (Admin/Staff)
    public Call<ApiResponse<Order>> updateOrderStatus(String id, String status) {
        return createService().updateOrderStatus(id, new StatusUpdate(status));
    }

    // Cancel order
    public Call<ApiResponse<Order>> cancelOrder(String id, String reason) {
        return createService().cancelOrder(id, new CancelRequest(reason));
    }

    // ============ Order Items ============

    // Get order items
    public Call<ApiResponse<List<OrderItem>>> getOrderItems(String orderId) {
        return createService().getOrderItems(orderId);
    }

    // ============ Payments ============

    // Create payment
    public Call<ApiResponse<Payment>> createPayment(PaymentRequest request) {
        return createService().createPayment(request);
    }

    // Get payment by order
    public Call<ApiResponse<Payment>> getPaymentByOrder(String orderId) {
        return createService().getPaymentByOrder(orderId);
    }

    /**
     * Order API Service interface
     */
    public interface OrderService {

        // Order endpoints
        @GET("orders")
        Call<ApiResponse<List<Order>>> getOrders(@Query("page") Integer page);

        @GET("orders")
        Call<ApiResponse<List<Order>>> getOrdersWithParams(@QueryMap Map<String, Object> params);

        @GET("orders/my")
        Call<ApiResponse<List<Order>>> getMyOrders();

        @GET("orders/{id}")
        Call<ApiResponse<Order>> getOrderById(@Path("id") String id);

        @POST("orders")
        Call<ApiResponse<Order>> createOrder(@Body OrderRequest request);

        @PUT("orders/{id}/status")
        Call<ApiResponse<Order>> updateOrderStatus(@Path("id") String id, @Body StatusUpdate status);

        @PUT("orders/{id}/cancel")
        Call<ApiResponse<Order>> cancelOrder(@Path("id") String id, @Body CancelRequest reason);

        // Order items
        @GET("orders/{id}/items")
        Call<ApiResponse<List<OrderItem>>> getOrderItems(@Path("id") String orderId);

        // Payments
        @POST("payments")
        Call<ApiResponse<Payment>> createPayment(@Body PaymentRequest request);

        @GET("payments/order/{orderId}")
        Call<ApiResponse<Payment>> getPaymentByOrder(@Path("orderId") String orderId);
    }

    /**
     * Order creation request
     */
    public static class OrderRequest {
        public String petId;
        public String appointmentId;
        public String promotionId;
        public String orderType;
        public String notes;
        public List<OrderItemRequest> items;

        public OrderRequest() {}
    }

    /**
     * Order item request
     */
    public static class OrderItemRequest {
        public String itemType;
        public String itemId;
        public String itemName;
        public int quantity;
        public double unitPrice;
        public String notes;
    }

    /**
     * Status update request
     */
    public static class StatusUpdate {
        public String status;

        public StatusUpdate(String status) {
            this.status = status;
        }
    }

    /**
     * Cancel order request
     */
    public static class CancelRequest {
        public String reason;

        public CancelRequest(String reason) {
            this.reason = reason;
        }
    }

    /**
     * Payment request
     */
    public static class PaymentRequest {
        public String orderId;
        public String paymentMethod;
        public double amount;
        public String transactionCode;
    }
}
