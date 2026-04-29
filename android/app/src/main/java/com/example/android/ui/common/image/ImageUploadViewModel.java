package com.example.android.ui.common.image;

import android.app.Application;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.android.data.repository.UploadRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for image upload functionality
 * Handles single and multiple image uploads
 */
public class ImageUploadViewModel extends AndroidViewModel {

    private final UploadRepository uploadRepository;

    // Upload state
    private final MutableLiveData<UploadState> uploadState = new MutableLiveData<>(UploadState.idle());
    private final MutableLiveData<List<Uri>> selectedImages = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    // Current upload progress
    private final MutableLiveData<Integer> uploadProgress = new MutableLiveData<>(0);
    private final MutableLiveData<String> currentUploadingImage = new MutableLiveData<>();

    public ImageUploadViewModel(@NonNull Application application) {
        super(application);
        this.uploadRepository = UploadRepository.getInstance();
    }

    // ============ Getters ============

    public LiveData<UploadState> getUploadState() {
        return uploadState;
    }

    public LiveData<List<Uri>> getSelectedImages() {
        return selectedImages;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Integer> getUploadProgress() {
        return uploadProgress;
    }

    public LiveData<String> getCurrentUploadingImage() {
        return currentUploadingImage;
    }

    // ============ Image Selection ============

    public void addImage(Uri uri) {
        List<Uri> current = selectedImages.getValue();
        if (current == null) current = new ArrayList<>();
        current.add(uri);
        selectedImages.setValue(current);
    }

    public void addImages(List<Uri> uris) {
        List<Uri> current = selectedImages.getValue();
        if (current == null) current = new ArrayList<>();
        current.addAll(uris);
        selectedImages.setValue(current);
    }

    public void removeImage(Uri uri) {
        List<Uri> current = selectedImages.getValue();
        if (current != null) {
            current.remove(uri);
            selectedImages.setValue(current);
        }
    }

    public void clearImages() {
        selectedImages.setValue(new ArrayList<>());
    }

    // ============ Upload Operations ============

    public void uploadSingleImage(Uri uri, String folder) {
        if (uri == null) {
            uploadState.setValue(UploadState.error("No image selected"));
            return;
        }

        uploadState.setValue(UploadState.uploading());
        currentUploadingImage.setValue(uri.toString());
        uploadProgress.setValue(0);

        // Sử dụng phương thức uploadImage(Context, Uri, folder, callback) có sẵn trong Repository
        uploadRepository.uploadImage(getApplication(), uri, folder, new UploadRepository.UploadCallback() {
            @Override
            public void onSuccess(com.example.android.data.source.remote.UploadRemoteDataSource.UploadResult result) {
                String imageUrl = result.getSecureUrl();
                uploadProgress.postValue(100);
                uploadState.postValue(UploadState.success(imageUrl));
                currentUploadingImage.postValue(null);
            }

            @Override
            public void onError(String message) {
                uploadState.postValue(UploadState.error(message));
                currentUploadingImage.postValue(null);
            }
        });
    }

    public void uploadMultipleImages(List<Uri> uris, String folder) {
        if (uris == null || uris.isEmpty()) {
            uploadState.setValue(UploadState.error("No images selected"));
            return;
        }

        uploadState.setValue(UploadState.uploadingMultiple(uris.size()));
        
        List<String> uploadedUrls = new ArrayList<>();
        int total = uris.size();
        final int[] completed = {0};

        for (Uri uri : uris) {
            uploadRepository.uploadImage(getApplication(), uri, folder, new UploadRepository.UploadCallback() {
                @Override
                public void onSuccess(com.example.android.data.source.remote.UploadRemoteDataSource.UploadResult result) {
                    synchronized (uploadedUrls) {
                        uploadedUrls.add(result.getSecureUrl());
                        completed[0]++;
                        uploadProgress.postValue((completed[0] * 100) / total);

                        if (completed[0] == total) {
                            uploadState.postValue(UploadState.successMultiple(uploadedUrls));
                        }
                    }
                }

                @Override
                public void onError(String message) {
                    synchronized (uploadedUrls) {
                        completed[0]++;
                        if (completed[0] == total) {
                            if (!uploadedUrls.isEmpty()) {
                                uploadState.postValue(UploadState.successMultiple(uploadedUrls));
                            } else {
                                uploadState.postValue(UploadState.error(message));
                            }
                        }
                    }
                }
            });
        }
    }

    public void reset() {
        uploadState.setValue(UploadState.idle());
        uploadProgress.setValue(0);
        currentUploadingImage.setValue(null);
        errorMessage.setValue(null);
    }

    // ============ State Classes ============

    public static class UploadState {
        public final State state;
        public final String singleUrl;
        public final List<String> multipleUrls;
        public final String error;
        public final int totalCount;

        public enum State { IDLE, UPLOADING, UPLOADING_MULTIPLE, SUCCESS, SUCCESS_MULTIPLE, ERROR }

        private UploadState(State state, String singleUrl, List<String> multipleUrls, String error, int totalCount) {
            this.state = state;
            this.singleUrl = singleUrl;
            this.multipleUrls = multipleUrls;
            this.error = error;
            this.totalCount = totalCount;
        }

        public static UploadState idle() { return new UploadState(State.IDLE, null, null, null, 0); }
        public static UploadState uploading() { return new UploadState(State.UPLOADING, null, null, null, 0); }
        public static UploadState uploadingMultiple(int total) { return new UploadState(State.UPLOADING_MULTIPLE, null, null, null, total); }
        public static UploadState success(String url) { return new UploadState(State.SUCCESS, url, null, null, 0); }
        public static UploadState successMultiple(List<String> urls) { return new UploadState(State.SUCCESS_MULTIPLE, null, urls, null, urls.size()); }
        public static UploadState error(String message) { return new UploadState(State.ERROR, null, null, message, 0); }

        public boolean isSuccess() { return state == State.SUCCESS || state == State.SUCCESS_MULTIPLE; }
        public boolean isError() { return state == State.ERROR; }
        public boolean isUploading() { return state == State.UPLOADING || state == State.UPLOADING_MULTIPLE; }
    }
}
