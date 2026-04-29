package com.example.android.data.repository;

import android.content.Context;

import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.service.Service;
import com.example.android.data.model.service.ServiceCategory;
import com.example.android.data.model.service.ServicePetType;
import com.example.android.data.model.service.ServicePrice;
import com.example.android.data.source.local.UserLocalDataSource;
import com.example.android.data.source.remote.ServiceRemoteDataSource;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository for service operations
 */
public class ServiceRepository {

    private static ServiceRepository instance;
    private final ServiceRemoteDataSource remoteDataSource;
    private final UserLocalDataSource localDataSource;

    private ServiceRepository(Context context) {
        this.remoteDataSource = new ServiceRemoteDataSource();
        UserLocalDataSource.init(context);
        this.localDataSource = UserLocalDataSource.getInstance();
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new ServiceRepository(context);
        }
    }

    public static ServiceRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("ServiceRepository not initialized");
        }
        return instance;
    }

    // ============ Get Services ============

    public void getServices(ServiceListCallback callback) {
        remoteDataSource.getServices().enqueue(new Callback<ApiResponse<List<Service>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Service>>> call, 
                                 Response<ApiResponse<List<Service>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Service>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void getServicesByCategory(String categoryId, ServiceListCallback callback) {
        remoteDataSource.getServicesByCategory(categoryId).enqueue(new Callback<ApiResponse<List<Service>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Service>>> call, 
                                 Response<ApiResponse<List<Service>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Service>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void getServicesByPetType(String petTypeId, ServiceListCallback callback) {
        remoteDataSource.getServicesByPetType(petTypeId).enqueue(new Callback<ApiResponse<List<Service>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Service>>> call, 
                                 Response<ApiResponse<List<Service>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Service>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void searchServices(String query, ServiceListCallback callback) {
        remoteDataSource.searchServices(query).enqueue(new Callback<ApiResponse<List<Service>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Service>>> call, 
                                 Response<ApiResponse<List<Service>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Service>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void getFeaturedServices(ServiceListCallback callback) {
        remoteDataSource.getFeaturedServices().enqueue(new Callback<ApiResponse<List<Service>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Service>>> call, 
                                 Response<ApiResponse<List<Service>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Service>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Get Service By ID ============

    public void getServiceById(String id, ServiceCallback callback) {
        remoteDataSource.getServiceById(id).enqueue(new Callback<ApiResponse<Service>>() {
            @Override
            public void onResponse(Call<ApiResponse<Service>> call, Response<ApiResponse<Service>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Service>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Categories ============

    public void getCategories(ServiceCategoryListCallback callback) {
        remoteDataSource.getCategories().enqueue(new Callback<ApiResponse<List<ServiceCategory>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<ServiceCategory>>> call, 
                                 Response<ApiResponse<List<ServiceCategory>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<ServiceCategory>> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        localDataSource.cacheServiceCategories(apiResponse.getData());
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
            public void onFailure(Call<ApiResponse<List<ServiceCategory>>> call, Throwable t) {
                List<ServiceCategory> cached = localDataSource.getCachedServiceCategories();
                if (!cached.isEmpty()) {
                    callback.onSuccess(cached);
                } else {
                    callback.onError("Lỗi kết nối: " + t.getMessage());
                }
            }
        });
    }

    // ============ Service Prices ============

    public void getServicePrices(String serviceId, ServicePriceListCallback callback) {
        remoteDataSource.getServicePrices(serviceId).enqueue(new Callback<ApiResponse<List<ServicePrice>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<ServicePrice>>> call,
                                 Response<ApiResponse<List<ServicePrice>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<ServicePrice>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void getServicePriceForPetType(String serviceId, String petTypeId, ServicePriceCallback callback) {
        remoteDataSource.getServicePriceForPetType(serviceId, petTypeId).enqueue(new Callback<ApiResponse<ServicePrice>>() {
            @Override
            public void onResponse(Call<ApiResponse<ServicePrice>> call, Response<ApiResponse<ServicePrice>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<ServicePrice>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Pet Types for Service ============

    public void getServicePetTypes(String serviceId, ServicePetTypeListCallback callback) {
        remoteDataSource.getServicePetTypes(serviceId).enqueue(new Callback<ApiResponse<List<ServicePetType>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<ServicePetType>>> call, 
                                 Response<ApiResponse<List<ServicePetType>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<ServicePetType>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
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

    public interface ServiceCallback extends SingleCallback<Service> {
    }

    public interface ServiceListCallback extends ListCallback<Service> {
    }

    public interface ServiceCategoryListCallback extends ListCallback<ServiceCategory> {
    }

    public interface ServicePriceCallback extends SingleCallback<ServicePrice> {
    }

    public interface ServicePriceListCallback extends ListCallback<ServicePrice> {
    }

    public interface ServicePetTypeListCallback extends ListCallback<ServicePetType> {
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


