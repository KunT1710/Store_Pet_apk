package com.example.android.data.source.remote;

import com.example.android.core.network.RetrofitClient;
import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.product.Product;
import com.example.android.data.model.product.ProductCategory;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;

/**
 * Remote data source for product operations
 */
public class ProductRemoteDataSource {

    private final Retrofit retrofit;

    public ProductRemoteDataSource() {
        this.retrofit = RetrofitClient.getInstance().getRetrofit();
    }

    private ProductService createService() {
        return retrofit.create(ProductService.class);
    }

    // Get all products
    public Call<ApiResponse<List<Product>>> getProducts() {
        return createService().getProducts(null);
    }

    // Get products with filters
    public Call<ApiResponse<List<Product>>> getProducts(Map<String, Object> params) {
        return createService().getProductsWithParams(params);
    }

    // Get products by category
    public Call<ApiResponse<List<Product>>> getProductsByCategory(String categoryId) {
        return createService().getProductsByCategory(categoryId);
    }

    // Search products
    public Call<ApiResponse<List<Product>>> searchProducts(String query) {
        return createService().searchProducts(query);
    }

    // Get featured products
    public Call<ApiResponse<List<Product>>> getFeaturedProducts() {
        return createService().getFeaturedProducts();
    }

    // Get best selling products
    public Call<ApiResponse<List<Product>>> getBestSellingProducts(int limit) {
        return createService().getBestSellingProducts(limit);
    }

    // Get product by ID
    public Call<ApiResponse<Product>> getProductById(String id) {
        return createService().getProductById(id);
    }

    // Create product (Admin)
    public Call<ApiResponse<Product>> createProduct(Product product) {
        return createService().createProduct(product);
    }

    // Update product (Admin)
    public Call<ApiResponse<Product>> updateProduct(String id, Product product) {
        return createService().updateProduct(id, product);
    }

    // Delete product (Admin)
    public Call<ApiResponse> deleteProduct(String id) {
        return createService().deleteProduct(id);
    }

    // Get product categories
    public Call<ApiResponse<List<ProductCategory>>> getCategories() {
        return createService().getCategories();
    }

    /**
     * Product API Service interface
     */
    public interface ProductService {

        @GET("products")
        Call<ApiResponse<List<Product>>> getProducts(@Query("page") Integer page);

        @GET("products")
        Call<ApiResponse<List<Product>>> getProductsWithParams(@QueryMap Map<String, Object> params);

        @GET("products/category/{categoryId}")
        Call<ApiResponse<List<Product>>> getProductsByCategory(@Path("categoryId") String categoryId);

        @GET("products/search")
        Call<ApiResponse<List<Product>>> searchProducts(@Query("q") String query);

        @GET("products/featured")
        Call<ApiResponse<List<Product>>> getFeaturedProducts();

        @GET("products/best-selling")
        Call<ApiResponse<List<Product>>> getBestSellingProducts(@Query("limit") int limit);

        @GET("products/{id}")
        Call<ApiResponse<Product>> getProductById(@Path("id") String id);

        @POST("products")
        Call<ApiResponse<Product>> createProduct(@Body Product product);

        @PUT("products/{id}")
        Call<ApiResponse<Product>> updateProduct(@Path("id") String id, @Body Product product);

        @DELETE("products/{id}")
        Call<ApiResponse> deleteProduct(@Path("id") String id);

        @GET("product-categories")
        Call<ApiResponse<List<ProductCategory>>> getCategories();
    }
}
