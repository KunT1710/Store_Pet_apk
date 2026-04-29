package com.example.android.data.repository;

import android.content.Context;

import com.example.android.core.session.SessionManager;
import com.example.android.data.model.common.Resource;
import com.example.android.data.model.auth.LoginRequest;
import com.example.android.data.model.auth.RegisterRequest;
import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.user.User;
import com.example.android.data.source.local.AuthLocalDataSource;
import com.example.android.data.source.remote.AuthRemoteDataSource;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository for authentication operations
 */
public class AuthRepository {

    private static AuthRepository instance;
    private final AuthRemoteDataSource remoteDataSource;
    private final AuthLocalDataSource localDataSource;

    private AuthRepository(Context context) {
        this.remoteDataSource = new AuthRemoteDataSource();
        AuthLocalDataSource.init(context);
        this.localDataSource = AuthLocalDataSource.getInstance();
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new AuthRepository(context);
        }
    }

    public static AuthRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("AuthRepository not initialized. Call init(Context) first.");
        }
        return instance;
    }

    // ============ Login ============

    public void login(String email, String password, AuthCallback callback) {
        LoginRequest request = new LoginRequest(email, password);
        
        remoteDataSource.login(request).enqueue(new Callback<ApiResponse<AuthRemoteDataSource.LoginResult>>() {
            @Override
            public void onResponse(Call<ApiResponse<AuthRemoteDataSource.LoginResult>> call, 
                                 Response<ApiResponse<AuthRemoteDataSource.LoginResult>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<AuthRemoteDataSource.LoginResult> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        AuthRemoteDataSource.LoginResult result = apiResponse.getData();
                        
                        // Save tokens
                        localDataSource.saveTokens(result.token, result.refreshToken);
                        
                        // Save user
                        if (result.user != null) {
                            localDataSource.saveUser(result.user);
                        }
                        
                        callback.onSuccess(result.user, result.token);
                    } else {
                        callback.onError(apiResponse.getMessage() != null ? 
                                apiResponse.getMessage() : "Đăng nhập thất bại");
                    }
                } else {
                    callback.onError("Lỗi: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<AuthRemoteDataSource.LoginResult>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Register ============

    public void register(String email, String password, String fullName, String phone, 
                        AuthCallbackWithMessage callback) {
        RegisterRequest request = new RegisterRequest(email, password, fullName, phone);
        
        remoteDataSource.register(request).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<User> apiResponse = response.body();
                    if (apiResponse.isSuccess()) {
                        callback.onSuccess(apiResponse.getMessage() != null ? 
                                apiResponse.getMessage() : "Đăng ký thành công");
                    } else {
                        callback.onError(apiResponse.getMessage() != null ? 
                                apiResponse.getMessage() : "Đăng ký thất bại");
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

    // ============ Get Current User ============

    public void getCurrentUser(AuthCallback callback) {
        if (!localDataSource.hasToken()) {
            callback.onError("Chưa đăng nhập");
            return;
        }

        remoteDataSource.getCurrentUser().enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<User> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        User user = apiResponse.getData();
                        localDataSource.saveUser(user);
                        callback.onSuccess(user, null);
                    } else {
                        callback.onError(apiResponse.getMessage() != null ? 
                                apiResponse.getMessage() : "Không thể lấy thông tin người dùng");
                    }
                } else {
                    callback.onError("Lỗi: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                // Return cached user if available
                User cachedUser = localDataSource.getUser();
                if (cachedUser != null) {
                    callback.onSuccess(cachedUser, null);
                } else {
                    callback.onError("Lỗi kết nối: " + t.getMessage());
                }
            }
        });
    }

    // ============ Update Profile ============

    public void updateProfile(User user, AuthCallback callback) {
        remoteDataSource.updateProfile(user).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<User> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        User updatedUser = apiResponse.getData();
                        localDataSource.saveUser(updatedUser);
                        callback.onSuccess(updatedUser, null);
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

    // ============ Change Password ============

    public void changePassword(String oldPassword, String newPassword, SimpleCallback callback) {
        remoteDataSource.changePassword(oldPassword, newPassword).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse apiResponse = response.body();
                    if (apiResponse.isSuccess()) {
                        callback.onSuccess();
                    } else {
                        callback.onError(apiResponse.getMessage() != null ? 
                                apiResponse.getMessage() : "Đổi mật khẩu thất bại");
                    }
                } else {
                    callback.onError("Lỗi: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Forgot Password ============

    public void forgotPassword(String email, SimpleCallback callback) {
        remoteDataSource.forgotPassword(email).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse apiResponse = response.body();
                    if (apiResponse.isSuccess()) {
                        callback.onSuccess();
                    } else {
                        callback.onError(apiResponse.getMessage() != null ? 
                                apiResponse.getMessage() : "Gửi yêu cầu thất bại");
                    }
                } else {
                    callback.onError("Lỗi: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Logout ============

    public void logout(SimpleCallback callback) {
        remoteDataSource.logout().enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                // Clear local data regardless of server response
                localDataSource.logout();
                callback.onSuccess();
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                // Clear local data regardless of network error
                localDataSource.logout();
                callback.onSuccess();
            }
        });
    }

    // ============ Check Login State ============

    public boolean isLoggedIn() {
        return localDataSource.hasToken();
    }

    public User getCachedUser() {
        return localDataSource.getUser();
    }

    // ============ Callbacks ============

    public interface AuthCallback {
        void onSuccess(User user, String token);
        void onError(String message);
    }

    public interface AuthCallbackWithMessage {
        void onSuccess(String message);
        void onError(String message);
    }

    public interface SimpleCallback {
        void onSuccess();
        void onError(String message);
    }
}




