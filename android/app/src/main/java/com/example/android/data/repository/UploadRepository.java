package com.example.android.data.repository;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import com.example.android.data.model.ApiResponse;
import com.example.android.data.source.remote.UploadRemoteDataSource;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository for upload operations - Upload qua Backend API
 */
public class UploadRepository {

    private static UploadRepository instance;
    private final UploadRemoteDataSource remoteDataSource;

    private UploadRepository() {
        this.remoteDataSource = new UploadRemoteDataSource();
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new UploadRepository();
        }
    }

    public static UploadRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("UploadRepository not initialized. Call init(Context) first.");
        }
        return instance;
    }

    // ============ Upload Image ============

    public void uploadImage(File file, UploadCallback callback) {
        uploadImage(file, null, callback);
    }

    public void uploadImage(File file, String folder, UploadCallback callback) {
        MultipartBody.Part body = createImagePart(file);
        Call<ApiResponse<UploadRemoteDataSource.UploadResult>> call = 
            folder != null ? 
                remoteDataSource.uploadImage(body, folder) : 
                remoteDataSource.uploadImage(body);
        executeUpload(call, callback);
    }

    public void uploadImage(Context context, Uri uri, UploadCallback callback) {
        uploadImage(context, uri, null, callback);
    }

    public void uploadImage(Context context, Uri uri, String folder, UploadCallback callback) {
        File file = uriToFile(context, uri);
        if (file == null) {
            callback.onError("Không thể đọc file");
            return;
        }
        uploadImage(file, folder, new UploadCallback() {
            @Override
            public void onSuccess(UploadRemoteDataSource.UploadResult result) {
                file.delete();
                callback.onSuccess(result);
            }

            @Override
            public void onError(String message) {
                file.delete();
                callback.onError(message);
            }
        });
    }

    // ============ Upload Avatar ============

    public void uploadAvatar(File file, UploadCallback callback) {
        MultipartBody.Part body = createImagePart(file);
        executeUpload(remoteDataSource.uploadAvatar(body), callback);
    }

    public void uploadAvatar(Context context, Uri uri, UploadCallback callback) {
        File file = uriToFile(context, uri);
        if (file == null) {
            callback.onError("Không thể đọc file");
            return;
        }
        uploadAvatar(file, new UploadCallback() {
            @Override
            public void onSuccess(UploadRemoteDataSource.UploadResult result) {
                file.delete();
                callback.onSuccess(result);
            }

            @Override
            public void onError(String message) {
                file.delete();
                callback.onError(message);
            }
        });
    }

    // ============ Upload Pet Image ============

    public void uploadPetImage(File file, String petId, UploadCallback callback) {
        MultipartBody.Part body = createImagePart(file);
        executeUpload(remoteDataSource.uploadPetImage(body, petId), callback);
    }

    public void uploadPetImage(Context context, Uri uri, String petId, UploadCallback callback) {
        File file = uriToFile(context, uri);
        if (file == null) {
            callback.onError("Không thể đọc file");
            return;
        }
        uploadPetImage(file, petId, new UploadCallback() {
            @Override
            public void onSuccess(UploadRemoteDataSource.UploadResult result) {
                file.delete();
                callback.onSuccess(result);
            }

            @Override
            public void onError(String message) {
                file.delete();
                callback.onError(message);
            }
        });
    }

    // ============ Upload Product Image ============

    public void uploadProductImage(File file, String productId, UploadCallback callback) {
        MultipartBody.Part body = createImagePart(file);
        executeUpload(remoteDataSource.uploadProductImage(body, productId), callback);
    }

    public void uploadProductImage(Context context, Uri uri, String productId, UploadCallback callback) {
        File file = uriToFile(context, uri);
        if (file == null) {
            callback.onError("Không thể đọc file");
            return;
        }
        uploadProductImage(file, productId, new UploadCallback() {
            @Override
            public void onSuccess(UploadRemoteDataSource.UploadResult result) {
                file.delete();
                callback.onSuccess(result);
            }

            @Override
            public void onError(String message) {
                file.delete();
                callback.onError(message);
            }
        });
    }

    // ============ Upload Multiple Images ============

    public void uploadMultipleImages(List<File> files, MultipleUploadCallback callback) {
        if (files == null || files.isEmpty()) {
            callback.onError("Danh sách file trống");
            return;
        }

        List<MultipartBody.Part> parts = new ArrayList<>();
        for (File file : files) {
            parts.add(createImagePart(file));
        }

        remoteDataSource.uploadMultipleImages(parts).enqueue(new Callback<ApiResponse<List<UploadRemoteDataSource.UploadResult>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<UploadRemoteDataSource.UploadResult>>> call,
                                 Response<ApiResponse<List<UploadRemoteDataSource.UploadResult>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<UploadRemoteDataSource.UploadResult>> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        callback.onSuccess(apiResponse.getData());
                    } else {
                        String msg = apiResponse.getMessage();
                        callback.onError(msg != null ? msg : "Upload thất bại");
                    }
                } else {
                    callback.onError("Upload thất bại");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<UploadRemoteDataSource.UploadResult>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Delete Image ============

    public void deleteImage(String publicId, DeleteCallback callback) {
        remoteDataSource.deleteImage(publicId).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    callback.onSuccess();
                } else {
                    callback.onError("Xóa thất bại");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Helper Methods ============

    private MultipartBody.Part createImagePart(File file) {
        RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
        return MultipartBody.Part.createFormData("image", file.getName(), requestFile);
    }

    private void executeUpload(Call<ApiResponse<UploadRemoteDataSource.UploadResult>> call, 
                             UploadCallback callback) {
        call.enqueue(new Callback<ApiResponse<UploadRemoteDataSource.UploadResult>>() {
            @Override
            public void onResponse(Call<ApiResponse<UploadRemoteDataSource.UploadResult>> call,
                                 Response<ApiResponse<UploadRemoteDataSource.UploadResult>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<UploadRemoteDataSource.UploadResult> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        callback.onSuccess(apiResponse.getData());
                    } else {
                        String msg = apiResponse.getMessage();
                        callback.onError(msg != null ? msg : "Upload thất bại");
                    }
                } else {
                    callback.onError("Upload thất bại");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<UploadRemoteDataSource.UploadResult>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    private File uriToFile(Context context, Uri uri) {
        InputStream inputStream = null;
        FileOutputStream fos = null;
        File tempFile = null;

        try {
            inputStream = context.getContentResolver().openInputStream(uri);
            if (inputStream == null) return null;

            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            inputStream.close();

            if (bitmap == null) return null;

            tempFile = File.createTempFile("upload_", ".jpg", context.getCacheDir());
            fos = new FileOutputStream(tempFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, fos);
            bitmap.recycle();

            return tempFile;
        } catch (IOException e) {
            if (tempFile != null) tempFile.delete();
            return null;
        } finally {
            try {
                if (inputStream != null) inputStream.close();
                if (fos != null) fos.close();
            } catch (IOException ignored) {}
        }
    }

    // ============ Callbacks ============

    public interface UploadCallback extends SingleCallback<UploadRemoteDataSource.UploadResult> {
    }

    public interface MultipleUploadCallback extends ListCallback<UploadRemoteDataSource.UploadResult> {
    }

    public interface DeleteCallback {
        void onSuccess();
        void onError(String message);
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



