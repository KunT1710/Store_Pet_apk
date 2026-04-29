package com.example.android.data.source.remote;

import com.example.android.core.network.RetrofitClient;
import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.service.Service;
import com.example.android.data.model.service.ServiceCategory;
import com.example.android.data.model.service.ServicePetType;
import com.example.android.data.model.service.ServicePrice;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;

/**
 * Remote data source for service operations
 */
public class ServiceRemoteDataSource {

    private final Retrofit retrofit;

    public ServiceRemoteDataSource() {
        this.retrofit = RetrofitClient.getInstance().getRetrofit();
    }

    private ServiceApiService createService() {
        return retrofit.create(ServiceApiService.class);
    }

    // Get all services
    public Call<ApiResponse<List<Service>>> getServices() {
        return createService().getServices(null);
    }

    // Get services with filters
    public Call<ApiResponse<List<Service>>> getServices(Map<String, Object> params) {
        return createService().getServicesWithParams(params);
    }

    // Get services by category
    public Call<ApiResponse<List<Service>>> getServicesByCategory(String categoryId) {
        return createService().getServicesByCategory(categoryId);
    }

    // Get services by pet type
    public Call<ApiResponse<List<Service>>> getServicesByPetType(String petTypeId) {
        return createService().getServicesByPetType(petTypeId);
    }

    // Search services
    public Call<ApiResponse<List<Service>>> searchServices(String query) {
        return createService().searchServices(query);
    }

    // Get featured services
    public Call<ApiResponse<List<Service>>> getFeaturedServices() {
        return createService().getFeaturedServices();
    }

    // Get service by ID
    public Call<ApiResponse<Service>> getServiceById(String id) {
        return createService().getServiceById(id);
    }

    // Create service (Admin)
    public Call<ApiResponse<Service>> createService(Service service) {
        return createService().createService(service);
    }

    // Update service (Admin)
    public Call<ApiResponse<Service>> updateService(String id, Service service) {
        return createService().updateService(id, service);
    }

    // Delete service (Admin)
    public Call<ApiResponse> deleteService(String id) {
        return createService().deleteService(id);
    }

    // Get service categories
    public Call<ApiResponse<List<ServiceCategory>>> getCategories() {
        return createService().getCategories();
    }

    // Get service prices
    public Call<ApiResponse<List<ServicePrice>>> getServicePrices(String serviceId) {
        return createService().getServicePrices(serviceId);
    }

    public Call<ApiResponse<ServicePrice>> getServicePriceForPetType(String serviceId, String petTypeId) {
        return createService().getServicePriceForPetType(serviceId, petTypeId);
    }

    // Get supported pet types for service
    public Call<ApiResponse<List<ServicePetType>>> getServicePetTypes(String serviceId) {
        return createService().getServicePetTypes(serviceId);
    }

    /**
     * Service API Service interface
     */
    public interface ServiceApiService {

        @GET("services")
        Call<ApiResponse<List<Service>>> getServices(@Query("page") Integer page);

        @GET("services")
        Call<ApiResponse<List<Service>>> getServicesWithParams(@QueryMap Map<String, Object> params);

        @GET("services/category/{categoryId}")
        Call<ApiResponse<List<Service>>> getServicesByCategory(@Path("categoryId") String categoryId);

        @GET("services/pet-type/{petTypeId}")
        Call<ApiResponse<List<Service>>> getServicesByPetType(@Path("petTypeId") String petTypeId);

        @GET("services/search")
        Call<ApiResponse<List<Service>>> searchServices(@Query("q") String query);

        @GET("services/featured")
        Call<ApiResponse<List<Service>>> getFeaturedServices();

        @GET("services/{id}")
        Call<ApiResponse<Service>> getServiceById(@Path("id") String id);

        @POST("services")
        Call<ApiResponse<Service>> createService(@Body Service service);

        @PUT("services/{id}")
        Call<ApiResponse<Service>> updateService(@Path("id") String id, @Body Service service);

        @DELETE("services/{id}")
        Call<ApiResponse> deleteService(@Path("id") String id);

        @GET("service-categories")
        Call<ApiResponse<List<ServiceCategory>>> getCategories();

        @GET("service-prices")
        Call<ApiResponse<List<ServicePrice>>> getServicePrices(
                @Query("service_id") String serviceId
        );

        @GET("service-prices/detail")
        Call<ApiResponse<ServicePrice>> getServicePriceForPetType(
                @Query("service_id") String serviceId,
                @Query("pet_type_id") String petTypeId
        );

        @GET("service-pet-types/{serviceId}")
        Call<ApiResponse<List<ServicePetType>>> getServicePetTypes(@Path("serviceId") String serviceId);
    }
}
