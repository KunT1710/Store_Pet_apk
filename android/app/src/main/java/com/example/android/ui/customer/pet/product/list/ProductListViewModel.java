package com.example.android.ui.customer.pet.product.list;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.ui.UiState;
import com.example.android.data.model.product.Product;
import com.example.android.data.model.product.ProductCategory;
import com.example.android.data.repository.ProductRepository;

import java.util.List;

/**
 * ViewModel for Product List screen - Customer app
 */
public class ProductListViewModel extends ViewModel {

    private final ProductRepository productRepository;

    // Products state
    private final MutableLiveData<UiState<List<Product>>> productsState = new MutableLiveData<>();
    public LiveData<UiState<List<Product>>> getProductsState() {
        return productsState;
    }

    // Categories state
    private final MutableLiveData<UiState<List<ProductCategory>>> categoriesState = new MutableLiveData<>();
    public LiveData<UiState<List<ProductCategory>>> getCategoriesState() {
        return categoriesState;
    }

    // Loading state
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    // Filter state
    private String currentCategoryId;
    private String searchQuery = "";
    private List<Product> allProducts;

    public ProductListViewModel() {
        this.productRepository = ProductRepository.getInstance();
    }

    public void loadProducts() {
        productsState.setValue(UiState.loading());
        isLoading.setValue(true);

        productRepository.getProducts(new ProductRepository.ProductListCallback() {
            @Override
            public void onSuccess(List<Product> products) {
                allProducts = products;
                filterProducts();
                isLoading.setValue(false);
            }

            @Override
            public void onError(String message) {
                productsState.setValue(UiState.error(message));
                isLoading.setValue(false);
            }
        });
    }

    public void loadProductsByCategory(String categoryId) {
        this.currentCategoryId = categoryId;
        productsState.setValue(UiState.loading());
        isLoading.setValue(true);

        productRepository.getProducts(categoryId, new ProductRepository.ProductListCallback() {
            @Override
            public void onSuccess(List<Product> products) {
                allProducts = products;
                productsState.setValue(UiState.success(products));
                isLoading.setValue(false);
            }

            @Override
            public void onError(String message) {
                productsState.setValue(UiState.error(message));
                isLoading.setValue(false);
            }
        });
    }

    public void loadCategories() {
        categoriesState.setValue(UiState.loading());

        productRepository.getCategories(new ProductRepository.ProductCategoryListCallback() {
            @Override
            public void onSuccess(List<ProductCategory> categories) {
                categoriesState.setValue(UiState.success(categories));
            }

            @Override
            public void onError(String message) {
                categoriesState.setValue(UiState.error(message));
            }
        });
    }

    public void searchProducts(String query) {
        this.searchQuery = query;

        if (query == null || query.trim().isEmpty()) {
            filterProducts();
            return;
        }

        productsState.setValue(UiState.loading());

        productRepository.searchProducts(query, new ProductRepository.ProductListCallback() {
            @Override
            public void onSuccess(List<Product> products) {
                productsState.setValue(UiState.success(products));
            }

            @Override
            public void onError(String message) {
                productsState.setValue(UiState.error(message));
            }
        });
    }

    public void loadFeaturedProducts() {
        productsState.setValue(UiState.loading());

        productRepository.getFeaturedProducts(new ProductRepository.ProductListCallback() {
            @Override
            public void onSuccess(List<Product> products) {
                productsState.setValue(UiState.success(products));
            }

            @Override
            public void onError(String message) {
                productsState.setValue(UiState.error(message));
            }
        });
    }

    public void refresh() {
        if (currentCategoryId != null && !currentCategoryId.isEmpty()) {
            loadProductsByCategory(currentCategoryId);
        } else if (searchQuery != null && !searchQuery.isEmpty()) {
            searchProducts(searchQuery);
        } else {
            loadProducts();
        }
    }

    private void filterProducts() {
        if (allProducts == null) {
            productsState.setValue(UiState.empty());
            return;
        }

        if (currentCategoryId == null || currentCategoryId.isEmpty()) {
            productsState.setValue(UiState.success(allProducts));
        } else {
            java.util.List<Product> filtered = new java.util.ArrayList<>();
            for (Product p : allProducts) {
                if (currentCategoryId.equals(p.getCategoryId())) {
                    filtered.add(p);
                }
            }
            productsState.setValue(filtered.isEmpty() ? UiState.empty() : UiState.success(filtered));
        }
    }

    public void toggleFavorite(String productId) {
        if (productRepository.isFavorite(productId)) {
            productRepository.removeFromFavorites(productId);
        } else {
            productRepository.addToFavorites(productId);
        }
    }

    public boolean isFavorite(String productId) {
        return productRepository.isFavorite(productId);
    }

    public String getCurrentCategoryId() {
        return currentCategoryId;
    }

    public void clearCategory() {
        this.currentCategoryId = null;
    }
}
