package com.example.android.ui.admin.service;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.data.model.service.Service;

import java.util.ArrayList;
import java.util.List;

public class ServiceManageViewModel extends ViewModel {

    private final MutableLiveData<List<Service>> services = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<ServiceStats> stats = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();

    private String searchQuery = "";

    public LiveData<List<Service>> getServices() {
        return services;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<ServiceStats> getStats() {
        return stats;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void loadServices() {
        isLoading.setValue(true);

        new android.os.Handler().postDelayed(() -> {
            List<Service> mockServices = generateMockServices();
            services.setValue(mockServices);
            stats.setValue(new ServiceStats(mockServices.size()));
            isLoading.setValue(false);
        }, 500);
    }

    public void setSearchQuery(String query) {
        this.searchQuery = query;
        filterServices();
    }

    private void filterServices() {
        List<Service> currentServices = services.getValue();
        if (currentServices == null) return;

        List<Service> filtered = new ArrayList<>();
        for (Service service : currentServices) {
            if (searchQuery.isEmpty() ||
                    service.getName().toLowerCase().contains(searchQuery.toLowerCase())) {
                filtered.add(service);
            }
        }
        services.setValue(filtered);
    }

    private List<Service> generateMockServices() {
        List<Service> servicesList = new ArrayList<>();
        String[] names = {"Grooming cơ bản", "Grooming Premium", "Spa", "Tắm rửa", "Cắt tóc", "Vệ sinh tai"};
        double[] prices = {150000, 350000, 450000, 100000, 200000, 80000};

        for (int i = 0; i < names.length; i++) {
            Service service = new Service();
            service.setId("SRV" + (i + 1));
            service.setName(names[i]);
            service.setBasePrice(prices[i]);
            service.setDurationMinutes(60 + (i * 30));
            service.setActive(true);
            servicesList.add(service);
        }

        return servicesList;
    }

    public static class ServiceStats {
        public final int total;

        public ServiceStats(int total) {
            this.total = total;
        }
    }
}
