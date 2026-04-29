package com.example.android.ui.customer.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.session.SessionManager;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.product.Product;
import com.example.android.data.model.service.Service;
import com.example.android.data.repository.ProductRepository;
import com.example.android.data.repository.ServiceRepository;

import java.util.List;

/**
 * ViewModel for Home screen - Customer app
 */
public class HomeViewModel extends ViewModel {

    private final ProductRepository productRepository;
    private final ServiceRepository serviceRepository;
    private final SessionManager sessionManager;

    private final MutableLiveData<UiState<List<Product>>> featuredProductsState = new MutableLiveData<>();
    public LiveData<UiState<List<Product>>> getFeaturedProductsState() {
        return featuredProductsState;
    }

    private final MutableLiveData<UiState<List<Service>>> popularServicesState = new MutableLiveData<>();
    public LiveData<UiState<List<Service>>> getPopularServicesState() {
        return popularServicesState;
    }

    private final MutableLiveData<String> welcomeMessage = new MutableLiveData<>();
    public LiveData<String> getWelcomeMessage() {
        return welcomeMessage;
    }

    public HomeViewModel() {
        this.productRepository = ProductRepository.getInstance();
        this.serviceRepository = ServiceRepository.getInstance();
        this.sessionManager = SessionManager.getInstance();
        
        updateWelcomeMessage();
    }

    private void updateWelcomeMessage() {
        String name = sessionManager.getUserDisplayName();
        if (name == null || name.isEmpty()) {
            welcomeMessage.setValue("Xin chào! 👋");
        } else {
            welcomeMessage.setValue("Xin chào, " + name + "! 👋");
        }
    }

    public void loadHomeData() {
        loadFeaturedProducts();
        loadPopularServices();
        updateWelcomeMessage();
    }

    public void loadFeaturedProducts() {
        featuredProductsState.setValue(UiState.loading());
        // Phải sử dụng đúng ProductListCallback như yêu cầu của repository
        productRepository.getFeaturedProducts(new ProductRepository.ProductListCallback() {
            @Override
            public void onSuccess(List<Product> items) {
                featuredProductsState.setValue(UiState.success(items));
            }

            @Override
            public void onError(String message) {
                featuredProductsState.setValue(UiState.error(message));
            }
        });
    }

    public void loadPopularServices() {
        popularServicesState.setValue(UiState.loading());
        // Phải sử dụng đúng ServiceListCallback như yêu cầu của repository
        serviceRepository.getFeaturedServices(new ServiceRepository.ServiceListCallback() {
            @Override
            public void onSuccess(List<Service> items) {
                popularServicesState.setValue(UiState.success(items));
            }

            @Override
            public void onError(String message) {
                popularServicesState.setValue(UiState.error(message));
            }
        });
    }

    public void refresh() {
        loadHomeData();
    }
}
