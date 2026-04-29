package com.example.android.data.source.remote;

import com.example.android.core.network.RetrofitClient;
import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.pet.Pet;
import com.example.android.data.model.pet.PetBreed;
import com.example.android.data.model.pet.PetMedicalRecord;
import com.example.android.data.model.pet.PetType;
import com.example.android.data.model.pet.Vaccination;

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
 * Remote data source for pet operations
 */
public class PetRemoteDataSource {

    private final Retrofit retrofit;

    public PetRemoteDataSource() {
        this.retrofit = RetrofitClient.getInstance().getRetrofit();
    }

    private PetService createService() {
        return retrofit.create(PetService.class);
    }

    // ============ Pet CRUD ============

    // Get all pets (Admin)
    public Call<ApiResponse<List<Pet>>> getPets() {
        return createService().getPets(null);
    }

    // Get pets with filters
    public Call<ApiResponse<List<Pet>>> getPets(Map<String, Object> params) {
        return createService().getPetsWithParams(params);
    }

    // Get my pets (Customer)
    public Call<ApiResponse<List<Pet>>> getMyPets() {
        return createService().getMyPets();
    }

    // Get pet by ID
    public Call<ApiResponse<Pet>> getPetById(String id) {
        return createService().getPetById(id);
    }

    // Create pet
    public Call<ApiResponse<Pet>> createPet(Pet pet) {
        return createService().createPet(pet);
    }

    // Update pet
    public Call<ApiResponse<Pet>> updatePet(String id, Pet pet) {
        return createService().updatePet(id, pet);
    }

    // Delete pet
    public Call<ApiResponse> deletePet(String id) {
        return createService().deletePet(id);
    }

    // ============ Pet Types & Breeds ============

    // Get all pet types
    public Call<ApiResponse<List<PetType>>> getPetTypes() {
        return createService().getPetTypes();
    }

    // Get pet breeds
    public Call<ApiResponse<List<PetBreed>>> getPetBreeds(String typeId) {
        return createService().getPetBreeds(typeId);
    }

    // ============ Medical Records ============

    // Get medical records for pet
    public Call<ApiResponse<List<PetMedicalRecord>>> getMedicalRecords(String petId) {
        return createService().getMedicalRecords(petId);
    }

    // Create medical record
    public Call<ApiResponse<PetMedicalRecord>> createMedicalRecord(PetMedicalRecord record) {
        return createService().createMedicalRecord(record);
    }

    // ============ Vaccinations ============

    // Get vaccinations for pet
    public Call<ApiResponse<List<Vaccination>>> getVaccinations(String petId) {
        return createService().getVaccinations(petId);
    }

    // Create vaccination
    public Call<ApiResponse<Vaccination>> createVaccination(Vaccination vaccination) {
        return createService().createVaccination(vaccination);
    }

    // Update vaccination
    public Call<ApiResponse<Vaccination>> updateVaccination(String id, Vaccination vaccination) {
        return createService().updateVaccination(id, vaccination);
    }

    // Delete vaccination
    public Call<ApiResponse> deleteVaccination(String id) {
        return createService().deleteVaccination(id);
    }

    /**
     * Pet API Service interface
     */
    public interface PetService {

        // Pet endpoints
        @GET("pets")
        Call<ApiResponse<List<Pet>>> getPets(@Query("page") Integer page);

        @GET("pets")
        Call<ApiResponse<List<Pet>>> getPetsWithParams(@QueryMap Map<String, Object> params);

        @GET("pets/my")
        Call<ApiResponse<List<Pet>>> getMyPets();

        @GET("pets/{id}")
        Call<ApiResponse<Pet>> getPetById(@Path("id") String id);

        @POST("pets")
        Call<ApiResponse<Pet>> createPet(@Body Pet pet);

        @PUT("pets/{id}")
        Call<ApiResponse<Pet>> updatePet(@Path("id") String id, @Body Pet pet);

        @DELETE("pets/{id}")
        Call<ApiResponse> deletePet(@Path("id") String id);

        // Pet types & breeds
        @GET("pet-types")
        Call<ApiResponse<List<PetType>>> getPetTypes();

        @GET("pet-breeds")
        Call<ApiResponse<List<PetBreed>>> getPetBreeds(@Query("typeId") String typeId);

        // Medical records
        @GET("pet-medical-records")
        Call<ApiResponse<List<PetMedicalRecord>>> getMedicalRecords(@Query("petId") String petId);

        @POST("pet-medical-records")
        Call<ApiResponse<PetMedicalRecord>> createMedicalRecord(@Body PetMedicalRecord record);

        // Vaccinations
        @GET("vaccinations")
        Call<ApiResponse<List<Vaccination>>> getVaccinations(@Query("petId") String petId);

        @POST("vaccinations")
        Call<ApiResponse<Vaccination>> createVaccination(@Body Vaccination vaccination);

        @PUT("vaccinations/{id}")
        Call<ApiResponse<Vaccination>> updateVaccination(@Path("id") String id, @Body Vaccination vaccination);

        @DELETE("vaccinations/{id}")
        Call<ApiResponse> deleteVaccination(@Path("id") String id);
    }
}
