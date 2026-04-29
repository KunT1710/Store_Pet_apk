package com.example.android.ui.admin.order;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.data.model.order.Order;

import java.util.ArrayList;
import java.util.List;

public class OrderManageViewModel extends ViewModel {

    private final MutableLiveData<List<Order>> orders = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<OrderStats> stats = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();

    private String currentFilter = null;
    private String searchQuery = "";

    public LiveData<List<Order>> getOrders() {
        return orders;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<OrderStats> getStats() {
        return stats;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void setFilter(String filter) {
        this.currentFilter = filter;
        loadOrders();
    }

    public void setSearchQuery(String query) {
        this.searchQuery = query;
        filterOrders();
    }

    public void loadOrders() {
        isLoading.setValue(true);

        // Simulate API call - Replace with actual API call
        new android.os.Handler().postDelayed(() -> {
            List<Order> mockOrders = generateMockOrders();
            orders.setValue(mockOrders);
            updateStats(mockOrders);
            isLoading.setValue(false);
        }, 500);
    }

    private void filterOrders() {
        List<Order> currentOrders = orders.getValue();
        if (currentOrders == null) return;

        List<Order> filtered = new ArrayList<>();
        for (Order order : currentOrders) {
            boolean matchesSearch = searchQuery.isEmpty() ||
                    order.getId().toLowerCase().contains(searchQuery.toLowerCase());
            boolean matchesFilter = currentFilter == null ||
                    currentFilter.equals(order.getStatus());

            if (matchesSearch && matchesFilter) {
                filtered.add(order);
            }
        }
        orders.setValue(filtered);
    }

    private void updateStats(List<Order> allOrders) {
        int pending = 0;
        int completed = 0;

        for (Order order : allOrders) {
            if ("pending".equals(order.getStatus()) || "confirmed".equals(order.getStatus())) {
                pending++;
            } else if ("completed".equals(order.getStatus())) {
                completed++;
            }
        }

        stats.setValue(new OrderStats(pending, completed, allOrders.size()));
    }

    private List<Order> generateMockOrders() {
        List<Order> ordersList = new ArrayList<>();

        // Mock data - Replace with actual API data
        String[] statuses = {"pending", "confirmed", "completed", "cancelled"};
        for (int i = 1; i <= 10; i++) {
            Order order = new Order();
            order.setId("#ORD" + String.format("%03d", i));
            order.setStatus(statuses[i % 4]);
            order.setTotalAmount((double) (i * 150000));
            order.setCreatedAt("2024-03-" + String.format("%02d", i));
            ordersList.add(order);
        }

        return ordersList;
    }

    public static class OrderStats {
        public final int pending;
        public final int completed;
        public final int total;

        public OrderStats(int pending, int completed, int total) {
            this.pending = pending;
            this.completed = completed;
            this.total = total;
        }
    }
}
