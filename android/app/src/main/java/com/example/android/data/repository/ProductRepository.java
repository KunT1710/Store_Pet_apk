package com.example.android.data.repository;

import android.content.Context;

import com.example.android.data.model.common.Resource;
import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.common.Pagination;
import com.example.android.data.model.product.Product;
import com.example.android.data.model.product.ProductCategory;
import com.example.android.data.source.local.UserLocalDataSource;
import com.example.android.data.source.remote.ProductRemoteDataSource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository for product operations
 */
public class ProductRepository {

    private static ProductRepository instance;
    private final ProductRemoteDataSource remoteDataSource;
    private final UserLocalDataSource localDataSource;

    private ProductRepository(Context context) {
        this.remoteDataSource = new ProductRemoteDataSource();
        UserLocalDataSource.init(context);
        this.localDataSource = UserLocalDataSource.getInstance();
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new ProductRepository(context);
        }
    }

    public static ProductRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("ProductRepository not initialized");
        }
        return instance;
    }

    // ============ Get Products ============

    public void getProducts(ProductListCallback callback) {
        remoteDataSource.getProducts().enqueue(new Callback<ApiResponse<List<Product>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Product>>> call, 
                                   Response<ApiResponse<List<Product>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Product>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void getProducts(String categoryId, ProductListCallback callback) {
        remoteDataSource.getProductsByCategory(categoryId).enqueue(new Callback<ApiResponse<List<Product>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Product>>> call, 
                                   Response<ApiResponse<List<Product>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Product>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void searchProducts(String query, ProductListCallback callback) {
        remoteDataSource.searchProducts(query).enqueue(new Callback<ApiResponse<List<Product>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Product>>> call, 
                                   Response<ApiResponse<List<Product>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Product>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void getFeaturedProducts(ProductListCallback callback) {
        remoteDataSource.getFeaturedProducts().enqueue(new Callback<ApiResponse<List<Product>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Product>>> call, 
                                   Response<ApiResponse<List<Product>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Product>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void getBestSellingProducts(int limit, ProductListCallback callback) {
        remoteDataSource.getBestSellingProducts(limit).enqueue(new Callback<ApiResponse<List<Product>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Product>>> call, 
                                   Response<ApiResponse<List<Product>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Product>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Get Product By ID ============

    public void getProductById(String id, ProductCallback callback) {
        remoteDataSource.getProductById(id).enqueue(new Callback<ApiResponse<Product>>() {
            @Override
            public void onResponse(Call<ApiResponse<Product>> call, Response<ApiResponse<Product>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Product>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });

        // Add to recently viewed
        localDataSource.addRecentlyViewedProduct(id);
    }

    // ============ Categories ============

    public void getCategories(ProductCategoryListCallback callback) {
        remoteDataSource.getCategories().enqueue(new Callback<ApiResponse<List<ProductCategory>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<ProductCategory>>> call, 
                                   Response<ApiResponse<List<ProductCategory>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<ProductCategory>> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        // Cache categories
                        localDataSource.cacheProductCategories(apiResponse.getData());
                        callback.onSuccess(apiResponse.getData());
                    } else {
                        callback.onError(apiResponse.getMessage() != null ? 
                                apiResponse.getMessage() : "Không thể lấy danh mục");
                    }
                } else {
                    callback.onError("Lỗi: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<ProductCategory>>> call, Throwable t) {
                // Return cached data
                List<ProductCategory> cached = localDataSource.getCachedProductCategories();
                if (!cached.isEmpty()) {
                    callback.onSuccess(cached);
                } else {
                    callback.onError("Lỗi kết nối: " + t.getMessage());
                }
            }
        });
    }

    // ============ Favorites ============

    public void getFavoriteProducts(FavoriteProductsCallback callback) {
        List<String> favoriteIds = localDataSource.getFavoriteProductIds();
        if (favoriteIds.isEmpty()) {
            callback.onSuccess(java.util.Collections.emptyList());
            return;
        }

        // Fetch each product
        java.util.List<Product> favorites = new java.util.ArrayList<>();
        final int[] pending = {favoriteIds.size()};

        for (String id : favoriteIds) {
            remoteDataSource.getProductById(id).enqueue(new Callback<ApiResponse<Product>>() {
                @Override
                public void onResponse(Call<ApiResponse<Product>> call, Response<ApiResponse<Product>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                        favorites.add(response.body().getData());
                    }
                    if (--pending[0] == 0) {
                        callback.onSuccess(favorites);
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse<Product>> call, Throwable t) {
                    if (--pending[0] == 0) {
                        callback.onSuccess(favorites);
                    }
                }
            });
        }
    }

    public void addToFavorites(String productId) {
        localDataSource.addFavoriteProduct(productId);
    }

    public void removeFromFavorites(String productId) {
        localDataSource.removeFavoriteProduct(productId);
    }

    public boolean isFavorite(String productId) {
        return localDataSource.isFavoriteProduct(productId);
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

    public interface ProductCallback extends SingleCallback<Product> {
    }

    public interface ProductListCallback extends ListCallback<Product> {
    }

    public interface ProductCategoryListCallback extends ListCallback<ProductCategory> {
    }

    public interface FavoriteProductsCallback {
        void onSuccess(List<Product> products);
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


