package com.example.android.ui.customer.pet.order.detail;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.session.SessionManager;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.order.Order;
import com.example.android.data.model.order.Payment;
import com.example.android.data.repository.OrderRepository;

import java.util.Collections;
import java.util.List;

/**
 * ViewModel for Order Detail screen - Customer app
 */
public class OrderDetailViewModel extends ViewModel {

    private final OrderRepository orderRepository;
    private final SessionManager sessionManager;

    // Order state
    private final MutableLiveData<UiState<Order>> orderState = new MutableLiveData<>();
    public LiveData<UiState<Order>> getOrderState() {
        return orderState;
    }

    // Payments
    private final MutableLiveData<UiState<List<Payment>>> paymentsState = new MutableLiveData<>();
    public LiveData<UiState<List<Payment>>> getPaymentsState() {
        return paymentsState;
    }

    // Loading state
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    // Cancel result
    private final MutableLiveData<Boolean> cancelResult = new MutableLiveData<>();
    public LiveData<Boolean> getCancelResult() {
        return cancelResult;
    }

    private String currentOrderId;

    public OrderDetailViewModel() {
        this.orderRepository = OrderRepository.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }

    public void loadOrder(String orderId) {
        if (orderId == null) return;
        this.currentOrderId = orderId;

        orderState.setValue(UiState.loading());
        isLoading.setValue(true);

        orderRepository.getOrderById(orderId, new OrderRepository.OrderCallback() {
            @Override
            public void onSuccess(Order order) {
                orderState.setValue(UiState.success(order));
                isLoading.setValue(false);
                loadPayments(orderId);
            }

            @Override
            public void onError(String message) {
                orderState.setValue(UiState.error(message));
                isLoading.setValue(false);
            }
        });
    }

    public void loadPayments(String orderId) {
        paymentsState.setValue(UiState.loading());

        // Sử dụng getPaymentByOrder thay vì getPayments
        orderRepository.getPaymentByOrder(orderId, new OrderRepository.PaymentCallback() {
            @Override
            public void onSuccess(Payment payment) {
                if (payment != null) {
                    paymentsState.setValue(UiState.success(Collections.singletonList(payment)));
                } else {
                    paymentsState.setValue(UiState.empty());
                }
            }

            @Override
            public void onError(String message) {
                paymentsState.setValue(UiState.error(message));
            }
        });
    }

    public void cancelOrder(String orderId) {
        orderState.setValue(UiState.loading());

        // OrderRepository.cancelOrder yêu cầu thêm lý do hủy (reason)
        orderRepository.cancelOrder(orderId, "Khách hàng yêu cầu hủy", new OrderRepository.OrderCallback() {
            @Override
            public void onSuccess(Order order) {
                cancelResult.setValue(true);
                orderState.setValue(UiState.success(order));
            }

            @Override
            public void onError(String message) {
                cancelResult.setValue(false);
                orderState.setValue(UiState.error(message));
            }
        });
    }

    public void refresh() {
        if (currentOrderId != null) {
            loadOrder(currentOrderId);
        }
    }

    public boolean canCancel() {
        UiState<Order> state = orderState.getValue();
        if (state == null || !state.isSuccess()) return false;
        
        Order order = state.getDataOrNull();
        if (order == null) return false;
        
        // Trạng thái đơn hàng từ model Order
        return Order.STATUS_PENDING.equals(order.getStatus());
    }

    public String getCurrentOrderId() {
        return currentOrderId;
    }

    public String getUserId() {
        return sessionManager.getUserId();
    }
}
