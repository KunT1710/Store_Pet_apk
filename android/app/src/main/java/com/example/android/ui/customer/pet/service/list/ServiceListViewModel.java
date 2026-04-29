package com.example.android.ui.customer.pet.service.list;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.ui.UiState;
import com.example.android.data.model.service.Service;
import com.example.android.data.model.service.ServiceCategory;
import com.example.android.data.repository.ServiceRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for Service List screen - Customer app
 */
public class ServiceListViewModel extends ViewModel {

    private final ServiceRepository serviceRepository;

    // Services state
    private final MutableLiveData<UiState<List<Service>>> servicesState = new MutableLiveData<>();
    public LiveData<UiState<List<Service>>> getServicesState() {
        return servicesState;
    }

    // Categories state
    private final MutableLiveData<UiState<List<ServiceCategory>>> categoriesState = new MutableLiveData<>();
    public LiveData<UiState<List<ServiceCategory>>> getCategoriesState() {
        return categoriesState;
    }

    // Filter state
    private String currentCategoryId;
    private List<Service> allServices;

    public ServiceListViewModel() {
        this.serviceRepository = ServiceRepository.getInstance();
    }

    public void loadServices() {
        servicesState.setValue(UiState.loading());

        serviceRepository.getServices(new ServiceRepository.ServiceListCallback() {
            @Override
            public void onSuccess(List<Service> services) {
                allServices = services;
                filterServices();
            }

            @Override
            public void onError(String message) {
                servicesState.setValue(UiState.error(message));
            }
        });
    }

    public void loadServicesByCategory(String categoryId) {
        this.currentCategoryId = categoryId;
        servicesState.setValue(UiState.loading());

        serviceRepository.getServicesByCategory(categoryId, new ServiceRepository.ServiceListCallback() {
            @Override
            public void onSuccess(List<Service> services) {
                servicesState.setValue(UiState.success(services));
            }

            @Override
            public void onError(String message) {
                servicesState.setValue(UiState.error(message));
            }
        });
    }

    public void loadCategories() {
        categoriesState.setValue(UiState.loading());

        serviceRepository.getCategories(new ServiceRepository.ServiceCategoryListCallback() {
            @Override
            public void onSuccess(List<ServiceCategory> categories) {
                categoriesState.setValue(UiState.success(categories));
            }

            @Override
            public void onError(String message) {
                categoriesState.setValue(UiState.error(message));
            }
        });
    }

    public void searchServices(String query) {
        if (query == null || query.trim().isEmpty()) {
            filterServices();
            return;
        }

        servicesState.setValue(UiState.loading());

        serviceRepository.searchServices(query, new ServiceRepository.ServiceListCallback() {
            @Override
            public void onSuccess(List<Service> services) {
                servicesState.setValue(UiState.success(services));
            }

            @Override
            public void onError(String message) {
                servicesState.setValue(UiState.error(message));
            }
        });
    }

    public void loadFeaturedServices() {
        servicesState.setValue(UiState.loading());

        serviceRepository.getFeaturedServices(new ServiceRepository.ServiceListCallback() {
            @Override
            public void onSuccess(List<Service> services) {
                servicesState.setValue(UiState.success(services));
            }

            @Override
            public void onError(String message) {
                servicesState.setValue(UiState.error(message));
            }
        });
    }

    public void refresh() {
        if (currentCategoryId != null && !currentCategoryId.isEmpty()) {
            loadServicesByCategory(currentCategoryId);
        } else {
            loadServices();
        }
    }

    public void setCategoryFilter(String categoryId) {
        this.currentCategoryId = categoryId;
        filterServices();
    }

    private void filterServices() {
        if (allServices == null) {
            servicesState.setValue(UiState.empty());
            return;
        }

        if (currentCategoryId == null || currentCategoryId.isEmpty()) {
            servicesState.setValue(UiState.success(allServices));
        } else {
            List<Service> filtered = new ArrayList<>();
            for (Service s : allServices) {
                if (currentCategoryId.equals(s.getCategoryId())) {
                    filtered.add(s);
                }
            }
            servicesState.setValue(filtered.isEmpty() ? UiState.empty() : UiState.success(filtered));
        }
    }

    public void clearCategory() {
        this.currentCategoryId = null;
    }

    public String getCurrentCategoryId() {
        return currentCategoryId;
    }
}
