package com.example.android.data.source.remote;

import com.example.android.core.network.RetrofitClient;
import com.example.android.data.model.ApiResponse;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.http.DELETE;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.PartMap;
import retrofit2.http.Path;

/**
 * Remote data source for upload operations - Upload qua Backend API
 * Backend sẽ upload lên Cloudinary và trả về URL
 */
public class UploadRemoteDataSource {

    private final Retrofit retrofit;

    public UploadRemoteDataSource() {
        this.retrofit = RetrofitClient.getInstance().getRetrofit();
    }

    private UploadService createService() {
        return retrofit.create(UploadService.class);
    }

    // ============ Upload Operations ============

    /**
     * Upload image lên Cloudinary qua Backend
     */
    public Call<ApiResponse<UploadResult>> uploadImage(MultipartBody.Part image) {
        return createService().uploadImage(image);
    }

    /**
     * Upload image với folder
     */
    public Call<ApiResponse<UploadResult>> uploadImage(MultipartBody.Part image, String folder) {
        return createService().uploadImageWithFolder(image, folder);
    }

    /**
     * Upload image với options
     */
    public Call<ApiResponse<UploadResult>> uploadImage(MultipartBody.Part image, Map<String, String> options) {
        return createService().uploadImageWithOptions(image, options);
    }

    /**
     * Upload avatar (auto crop square)
     */
    public Call<ApiResponse<UploadResult>> uploadAvatar(MultipartBody.Part image) {
        return createService().uploadAvatar(image);
    }

    /**
     * Upload pet image
     */
    public Call<ApiResponse<UploadResult>> uploadPetImage(MultipartBody.Part image, String petId) {
        return createService().uploadPetImage(image, petId);
    }

    /**
     * Upload product image
     */
    public Call<ApiResponse<UploadResult>> uploadProductImage(MultipartBody.Part image, String productId) {
        return createService().uploadProductImage(image, productId);
    }

    /**
     * Upload multiple images
     */
    public Call<ApiResponse<List<UploadResult>>> uploadMultipleImages(List<MultipartBody.Part> images) {
        return createService().uploadMultipleImages(images);
    }

    // ============ Delete Operations ============

    /**
     * Delete image
     */
    public Call<ApiResponse> deleteImage(String publicId) {
        return createService().deleteImage(publicId);
    }

    // ============ API Service Interface ============

    public interface UploadService {

        @Multipart
        @POST("upload/image")
        Call<ApiResponse<UploadResult>> uploadImage(@Part MultipartBody.Part image);

        @Multipart
        @POST("upload/image")
        Call<ApiResponse<UploadResult>> uploadImageWithFolder(
                @Part MultipartBody.Part image,
                @Part("folder") String folder
        );

        @Multipart
        @POST("upload/image")
        Call<ApiResponse<UploadResult>> uploadImageWithOptions(
                @Part MultipartBody.Part image,
                @PartMap Map<String, String> options
        );

        @Multipart
        @POST("upload/avatar")
        Call<ApiResponse<UploadResult>> uploadAvatar(@Part MultipartBody.Part image);

        @Multipart
        @POST("upload/pet")
        Call<ApiResponse<UploadResult>> uploadPetImage(
                @Part MultipartBody.Part image,
                @Part("petId") String petId
        );

        @Multipart
        @POST("upload/product")
        Call<ApiResponse<UploadResult>> uploadProductImage(
                @Part MultipartBody.Part image,
                @Part("productId") String productId
        );

        @Multipart
        @POST("upload/multiple")
        Call<ApiResponse<List<UploadResult>>> uploadMultipleImages(
                @Part List<MultipartBody.Part> images
        );

        @DELETE("upload/{publicId}")
        Call<ApiResponse> deleteImage(@Path("publicId") String publicId);
    }

    // ============ Response Model ============

    public static class UploadResult {
        public String publicId;
        public String url;
        public String secureUrl;
        public String format;
        public int width;
        public int height;
        public long bytes;
        public String folder;

        public String getSecureUrl() {
            return secureUrl != null ? secureUrl : url;
        }
    }
}
