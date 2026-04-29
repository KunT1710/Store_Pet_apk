package com.example.android.ui.admin.product;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.constants.RoleConstants;
import com.example.android.core.session.SessionManager;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.product.Product;
import com.example.android.data.repository.ProductRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for Product Management - Admin app
 */
public class ProductManageViewModel extends ViewModel {

    private final ProductRepository productRepository;
    private final SessionManager sessionManager;

    private final MutableLiveData<UiState<List<Product>>> productsState = new MutableLiveData<>();
    public LiveData<UiState<List<Product>>> getProductsState() {
        return productsState;
    }

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    private final MutableLiveData<ProductStats> stats = new MutableLiveData<>();
    public LiveData<ProductStats> getStats() {
        return stats;
    }

    private final MutableLiveData<String> error = new MutableLiveData<>();
    public LiveData<String> getError() {
        return error;
    }

    private String searchQuery = "";
    private String filter = null;
    private List<Product> allProducts = new ArrayList<>();

    public ProductManageViewModel() {
        this.productRepository = ProductRepository.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }

    public void loadProducts() {
        if (!hasViewPermission()) {
            productsState.setValue(UiState.error("Bạn không có quyền xem"));
            return;
        }

        productsState.setValue(UiState.loading());
        isLoading.setValue(true);

        productRepository.getProducts(new ProductRepository.ProductListCallback() {
            @Override
            public void onSuccess(List<Product> products) {
                allProducts = products;
                filterProducts();
                updateStats(products);
                isLoading.setValue(false);
            }

            @Override
            public void onError(String message) {
                productsState.setValue(UiState.error(message));
                isLoading.setValue(false);
            }
        });
    }

    public void refresh() {
        loadProducts();
    }

    public void setSearchQuery(String query) {
        this.searchQuery = query;
        filterProducts();
    }

    public void setFilter(String filter) {
        this.filter = filter;
        filterProducts();
    }

    private void filterProducts() {
        if (allProducts == null) return;

        List<Product> filtered = new ArrayList<>();
        for (Product product : allProducts) {
            boolean matchesSearch = searchQuery.isEmpty() ||
                    (product.getName() != null && product.getName().toLowerCase().contains(searchQuery.toLowerCase()));

            boolean matchesFilter = filter == null || filter.isEmpty() ||
                    filter.equals(getStockStatus(product.getStockQuantity()));

            if (matchesSearch && matchesFilter) {
                filtered.add(product);
            }
        }

        if (filtered.isEmpty()) {
            productsState.setValue(UiState.empty());
        } else {
            productsState.setValue(UiState.success(filtered));
        }
    }

    private String getStockStatus(int stock) {
        if (stock <= 0) return "out_of_stock";
        if (stock <= 5) return "low_stock";
        return "in_stock";
    }

    private void updateStats(List<Product> products) {
        if (products == null) return;

        int inStock = 0, lowStock = 0, outOfStock = 0;

        for (Product product : products) {
            int stock = product.getStockQuantity();
            if (stock <= 0) outOfStock++;
            else if (stock <= 5) lowStock++;
            else inStock++;
        }

        stats.setValue(new ProductStats(products.size(), inStock, lowStock, outOfStock));
    }

    // Permission checks
    public boolean hasViewPermission() {
        String role = sessionManager.getCurrentRole();
        return RoleConstants.hasPermission(role, RoleConstants.PERM_VIEW_PRODUCTS);
    }

    public boolean hasCreatePermission() {
        String role = sessionManager.getCurrentRole();
        return RoleConstants.hasPermission(role, RoleConstants.PERM_CREATE_PRODUCT);
    }

    public boolean hasEditPermission() {
        String role = sessionManager.getCurrentRole();
        return RoleConstants.hasPermission(role, RoleConstants.PERM_EDIT_PRODUCT);
    }

    public boolean hasDeletePermission() {
        String role = sessionManager.getCurrentRole();
        return RoleConstants.hasPermission(role, RoleConstants.PERM_DELETE_PRODUCT);
    }

    public boolean hasInventoryPermission() {
        String role = sessionManager.getCurrentRole();
        return RoleConstants.hasPermission(role, RoleConstants.PERM_MANAGE_INVENTORY);
    }

    public static class ProductStats {
        public final int total;
        public final int inStock;
        public final int lowStock;
        public final int outOfStock;

        public ProductStats(int total, int inStock, int lowStock, int outOfStock) {
            this.total = total;
            this.inStock = inStock;
            this.lowStock = outOfStock;
            this.outOfStock = outOfStock;
        }
    }
}
