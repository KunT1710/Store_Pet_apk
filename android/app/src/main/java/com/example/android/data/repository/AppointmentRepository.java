package com.example.android.data.repository;

import android.content.Context;

import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.appointment.Appointment;
import com.example.android.data.model.appointment.AppointmentCreateRequest;
import com.example.android.data.model.appointment.AppointmentServiceItem;
import com.example.android.data.source.remote.AppointmentRemoteDataSource;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository for appointment operations
 */
public class AppointmentRepository {

    private static AppointmentRepository instance;
    private final AppointmentRemoteDataSource remoteDataSource;

    private AppointmentRepository(Context context) {
        this.remoteDataSource = new AppointmentRemoteDataSource();
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new AppointmentRepository(context);
        }
    }

    public static AppointmentRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("AppointmentRepository not initialized");
        }
        return instance;
    }

    // ============ Get Appointments ============

    public void getMyAppointments(AppointmentListCallback callback) {
        remoteDataSource.getMyAppointments().enqueue(new Callback<ApiResponse<List<Appointment>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Appointment>>> call, 
                                 Response<ApiResponse<List<Appointment>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Appointment>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void getUpcomingAppointments(AppointmentListCallback callback) {
        remoteDataSource.getAppointments(null).enqueue(new Callback<ApiResponse<List<Appointment>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Appointment>>> call, 
                                 Response<ApiResponse<List<Appointment>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<Appointment>> apiResponse = response.body();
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

            @Override
            public void onFailure(Call<ApiResponse<List<Appointment>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Get Appointment By ID ============

    public void getAppointmentById(String id, AppointmentCallback callback) {
        remoteDataSource.getAppointmentById(id).enqueue(new Callback<ApiResponse<Appointment>>() {
            @Override
            public void onResponse(Call<ApiResponse<Appointment>> call, 
                                 Response<ApiResponse<Appointment>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Appointment>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Create Appointment ============

    public void createAppointment(AppointmentCreateRequest request, AppointmentCallback callback) {
        remoteDataSource.createAppointment(request).enqueue(new Callback<ApiResponse<Appointment>>() {
            @Override
            public void onResponse(Call<ApiResponse<Appointment>> call, 
                                 Response<ApiResponse<Appointment>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Appointment>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Update Appointment ============

    public void updateAppointment(String id, Appointment appointment, AppointmentCallback callback) {
        remoteDataSource.updateAppointment(id, appointment).enqueue(new Callback<ApiResponse<Appointment>>() {
            @Override
            public void onResponse(Call<ApiResponse<Appointment>> call, 
                                 Response<ApiResponse<Appointment>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Appointment>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Cancel Appointment ============

    public void cancelAppointment(String id, String reason, AppointmentCallback callback) {
        remoteDataSource.cancelAppointment(id, reason).enqueue(new Callback<ApiResponse<Appointment>>() {
            @Override
            public void onResponse(Call<ApiResponse<Appointment>> call, 
                                 Response<ApiResponse<Appointment>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Appointment>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Get Available Slots ============

    public void getAvailableSlots(String date, String serviceId, SlotsCallback callback) {
        remoteDataSource.getAvailableSlots(date, serviceId).enqueue(new Callback<ApiResponse<List<String>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<String>>> call, 
                                 Response<ApiResponse<List<String>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<String>> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        callback.onSuccess(apiResponse.getData());
                    } else {
                        callback.onError(apiResponse.getMessage() != null ? 
                                apiResponse.getMessage() : "Không có slot trống");
                    }
                } else {
                    callback.onError("Lỗi: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<String>>> call, Throwable t) {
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

    public interface AppointmentCallback extends SingleCallback<Appointment> {
    }

    public interface AppointmentListCallback extends ListCallback<Appointment> {
    }

    public interface SlotsCallback extends ListCallback<String> {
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


