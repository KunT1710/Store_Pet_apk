package com.example.android.data.repository;

import android.content.Context;

import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.user.Customer;
import com.example.android.data.model.user.Staff;
import com.example.android.data.model.user.User;
import com.example.android.data.source.local.AuthLocalDataSource;
import com.example.android.data.source.remote.AuthRemoteDataSource;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository for user/customer/staff operations
 */
public class UserRepository {

    private static UserRepository instance;
    private final AuthRemoteDataSource remoteDataSource;
    private final AuthLocalDataSource localDataSource;

    private UserRepository(Context context) {
        this.remoteDataSource = new AuthRemoteDataSource();
        AuthLocalDataSource.init(context);
        this.localDataSource = AuthLocalDataSource.getInstance();
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new UserRepository(context);
        }
    }

    public static UserRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("UserRepository not initialized");
        }
        return instance;
    }

    // ============ Get Current User ============

    public User getCurrentUser() {
        return localDataSource.getUser();
    }

    public String getCurrentUserId() {
        return localDataSource.getUserId();
    }

    public String getCurrentUserRole() {
        return localDataSource.getUserRole();
    }

    public boolean isAdmin() {
        return localDataSource.isAdmin();
    }

    public boolean isStaff() {
        return localDataSource.isStaff();
    }

    public boolean isCustomer() {
        return localDataSource.isCustomer();
    }

    // ============ Get Users (Admin) ============

    public void getUsers(UserListCallback callback) {
        // This would be implemented with a user API endpoint
        callback.onError("API not implemented");
    }

    public void getUserById(String id, UserCallback callback) {
        // This would be implemented with a user API endpoint
        callback.onError("API not implemented");
    }

    // ============ Update User ============

    public void updateUser(User user, UserCallback callback) {
        remoteDataSource.updateProfile(user).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<User> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        localDataSource.saveUser(apiResponse.getData());
                        callback.onSuccess(apiResponse.getData());
                    } else {
                        callback.onError(apiResponse.getMessage() != null ? 
                                apiResponse.getMessage() : "Cập nhật thất bại");
                    }
                } else {
                    callback.onError("Lỗi: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Customers (Admin) ============

    public void getCustomers(CustomerListCallback callback) {
        // This would be implemented with a customer API endpoint
        callback.onError("API not implemented");
    }

    public void getCustomerById(String id, CustomerCallback callback) {
        // This would be implemented with a customer API endpoint
        callback.onError("API not implemented");
    }

    public void updateCustomer(String id, Customer customer, CustomerCallback callback) {
        // This would be implemented with a customer API endpoint
        callback.onError("API not implemented");
    }

    // ============ Staff (Admin) ============

    public void getStaff(StaffListCallback callback) {
        // This would be implemented with a staff API endpoint
        callback.onError("API not implemented");
    }

    public void getStaffById(String id, StaffCallback callback) {
        // This would be implemented with a staff API endpoint
        callback.onError("API not implemented");
    }

    // ============ Callbacks ============

    public interface UserCallback extends SingleCallback<User> {
    }

    public interface UserListCallback extends ListCallback<User> {
    }

    public interface CustomerCallback extends SingleCallback<Customer> {
    }

    public interface CustomerListCallback extends ListCallback<Customer> {
    }

    public interface StaffCallback extends SingleCallback<Staff> {
    }

    public interface StaffListCallback extends ListCallback<Staff> {
    }

    public interface SingleCallback<T> {
        void onSuccess(T item);
        void onError(String message);
    }

    public interface ListCallback<T> {
        void onSuccess(List<T> items);
        void onError(String message);
    }
}



