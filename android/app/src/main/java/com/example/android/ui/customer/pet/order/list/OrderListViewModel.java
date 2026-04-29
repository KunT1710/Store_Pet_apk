package com.example.android.ui.customer.pet.order.list;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.session.SessionManager;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.order.Order;
import com.example.android.data.repository.OrderRepository;

import java.util.List;

/**
 * ViewModel for Order List screen - Customer app
 */
public class OrderListViewModel extends ViewModel {

    private final OrderRepository orderRepository;
    private final SessionManager sessionManager;

    // Orders state
    private final MutableLiveData<UiState<List<Order>>> ordersState = new MutableLiveData<>(UiState.idle());
    public LiveData<UiState<List<Order>>> getOrdersState() {
        return ordersState;
    }

    // Filter state
    private String currentFilter = "all"; // all, pending, completed, cancelled

    private List<Order> allOrders;

    public OrderListViewModel() {
        this.orderRepository = OrderRepository.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }

    public void loadOrders() {
        ordersState.setValue(UiState.loading());

        // Sử dụng getMyOrders thay vì getOrdersByCustomer
        orderRepository.getMyOrders(new OrderRepository.OrderListCallback() {
            @Override
            public void onSuccess(List<Order> orders) {
                allOrders = orders;
                filterOrders();
            }

            @Override
            public void onError(String message) {
                ordersState.setValue(UiState.error(message));
            }
        });
    }

    public void refresh() {
        loadOrders();
    }

    public void setFilter(String filter) {
        this.currentFilter = filter;
        filterOrders();
    }

    private void filterOrders() {
        if (allOrders == null) {
            ordersState.setValue(UiState.empty());
            return;
        }

        List<Order> filtered;
        switch (currentFilter) {
            case "pending":
                filtered = filterByStatus(allOrders, Order.STATUS_PENDING, Order.STATUS_CONFIRMED);
                break;
            case "completed":
                filtered = filterByStatusSingle(allOrders, Order.STATUS_COMPLETED);
                break;
            case "cancelled":
                filtered = filterByStatusSingle(allOrders, Order.STATUS_CANCELLED);
                break;
            default:
                filtered = allOrders;
        }

        if (filtered.isEmpty()) {
            ordersState.setValue(UiState.empty());
        } else {
            ordersState.setValue(UiState.success(filtered));
        }
    }

    private List<Order> filterByStatus(List<Order> orders, String... statuses) {
        java.util.ArrayList<Order> result = new java.util.ArrayList<>();
        for (Order order : orders) {
            for (String status : statuses) {
                if (status.equals(order.getStatus())) {
                    result.add(order);
                    break;
                }
            }
        }
        return result;
    }

    private List<Order> filterByStatusSingle(List<Order> orders, String status) {
        java.util.ArrayList<Order> result = new java.util.ArrayList<>();
        for (Order order : orders) {
            if (status.equals(order.getStatus())) {
                result.add(order);
            }
        }
        return result;
    }

    public int getTotalCount() {
        return allOrders != null ? allOrders.size() : 0;
    }

    public int getPendingCount() {
        if (allOrders == null) return 0;
        return filterByStatus(allOrders, Order.STATUS_PENDING, Order.STATUS_CONFIRMED).size();
    }

    public int getCompletedCount() {
        if (allOrders == null) return 0;
        return filterByStatusSingle(allOrders, Order.STATUS_COMPLETED).size();
    }
}
