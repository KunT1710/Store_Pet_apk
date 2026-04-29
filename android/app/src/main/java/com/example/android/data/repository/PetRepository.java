package com.example.android.data.repository;

import android.content.Context;

import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.pet.Pet;
import com.example.android.data.model.pet.PetBreed;
import com.example.android.data.model.pet.PetMedicalRecord;
import com.example.android.data.model.pet.PetType;
import com.example.android.data.model.pet.Vaccination;
import com.example.android.data.source.local.UserLocalDataSource;
import com.example.android.data.source.remote.PetRemoteDataSource;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository for pet operations
 */
public class PetRepository {

    private static PetRepository instance;
    private final PetRemoteDataSource remoteDataSource;
    private final UserLocalDataSource localDataSource;

    private PetRepository(Context context) {
        this.remoteDataSource = new PetRemoteDataSource();
        UserLocalDataSource.init(context);
        this.localDataSource = UserLocalDataSource.getInstance();
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new PetRepository(context);
        }
    }

    public static PetRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("PetRepository not initialized");
        }
        return instance;
    }

    // ============ Get Pets ============

    public void getMyPets(PetListCallback callback) {
        remoteDataSource.getMyPets().enqueue(new Callback<ApiResponse<List<Pet>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Pet>>> call, 
                                 Response<ApiResponse<List<Pet>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Pet>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Get Pet By ID ============

    public void getPetById(String id, PetCallback callback) {
        remoteDataSource.getPetById(id).enqueue(new Callback<ApiResponse<Pet>>() {
            @Override
            public void onResponse(Call<ApiResponse<Pet>> call, Response<ApiResponse<Pet>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Pet>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Create Pet ============

    public void createPet(Pet pet, PetCallback callback) {
        remoteDataSource.createPet(pet).enqueue(new Callback<ApiResponse<Pet>>() {
            @Override
            public void onResponse(Call<ApiResponse<Pet>> call, Response<ApiResponse<Pet>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Pet>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Update Pet ============

    public void updatePet(String id, Pet pet, PetCallback callback) {
        remoteDataSource.updatePet(id, pet).enqueue(new Callback<ApiResponse<Pet>>() {
            @Override
            public void onResponse(Call<ApiResponse<Pet>> call, Response<ApiResponse<Pet>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Pet>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Delete Pet ============

    public void deletePet(String id, SimpleCallback callback) {
        remoteDataSource.deletePet(id).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    callback.onSuccess();
                } else {
                    callback.onError(response.body() != null ? 
                            response.body().getMessage() : "Xóa thất bại");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Pet Types ============

    public void getPetTypes(PetTypeListCallback callback) {
        remoteDataSource.getPetTypes().enqueue(new Callback<ApiResponse<List<PetType>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<PetType>>> call, 
                                 Response<ApiResponse<List<PetType>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<PetType>> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        localDataSource.cachePetTypes(apiResponse.getData());
                        callback.onSuccess(apiResponse.getData());
                    } else {
                        callback.onError(apiResponse.getMessage() != null ? 
                                apiResponse.getMessage() : "Không thể lấy loại thú cưng");
                    }
                } else {
                    callback.onError("Lỗi: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<PetType>>> call, Throwable t) {
                List<PetType> cached = localDataSource.getCachedPetTypes();
                if (cached != null && !cached.isEmpty()) {
                    callback.onSuccess(cached);
                } else {
                    callback.onError("Lỗi kết nối: " + t.getMessage());
                }
            }
        });
    }

    // ============ Pet Breeds ============

    public void getPetBreeds(String typeId, PetBreedListCallback callback) {
        remoteDataSource.getPetBreeds(typeId).enqueue(new Callback<ApiResponse<List<PetBreed>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<PetBreed>>> call, 
                                 Response<ApiResponse<List<PetBreed>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<PetBreed>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Medical Records ============

    public void getMedicalRecords(String petId, MedicalRecordListCallback callback) {
        remoteDataSource.getMedicalRecords(petId).enqueue(new Callback<ApiResponse<List<PetMedicalRecord>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<PetMedicalRecord>>> call, 
                                 Response<ApiResponse<List<PetMedicalRecord>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<PetMedicalRecord>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void createMedicalRecord(PetMedicalRecord record, MedicalRecordCallback callback) {
        remoteDataSource.createMedicalRecord(record).enqueue(new Callback<ApiResponse<PetMedicalRecord>>() {
            @Override
            public void onResponse(Call<ApiResponse<PetMedicalRecord>> call, 
                                 Response<ApiResponse<PetMedicalRecord>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<PetMedicalRecord>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    // ============ Vaccinations ============

    public void getVaccinations(String petId, VaccinationListCallback callback) {
        remoteDataSource.getVaccinations(petId).enqueue(new Callback<ApiResponse<List<Vaccination>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Vaccination>>> call, 
                                 Response<ApiResponse<List<Vaccination>>> response) {
                handleListResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Vaccination>>> call, Throwable t) {
                callback.onError("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public void createVaccination(Vaccination vaccination, VaccinationCallback callback) {
        remoteDataSource.createVaccination(vaccination).enqueue(new Callback<ApiResponse<Vaccination>>() {
            @Override
            public void onResponse(Call<ApiResponse<Vaccination>> call, 
                                 Response<ApiResponse<Vaccination>> response) {
                handleSingleResponse(response, callback);
            }

            @Override
            public void onFailure(Call<ApiResponse<Vaccination>> call, Throwable t) {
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

    public interface PetCallback extends SingleCallback<Pet> {
    }

    public interface PetListCallback extends ListCallback<Pet> {
    }

    public interface PetTypeListCallback extends ListCallback<PetType> {
    }

    public interface PetBreedListCallback extends ListCallback<PetBreed> {
    }

    public interface MedicalRecordCallback extends SingleCallback<PetMedicalRecord> {
    }

    public interface MedicalRecordListCallback extends ListCallback<PetMedicalRecord> {
    }

    public interface VaccinationCallback extends SingleCallback<Vaccination> {
    }

    public interface VaccinationListCallback extends ListCallback<Vaccination> {
    }

    public interface SimpleCallback {
        void onSuccess();
        void onError(String message);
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


