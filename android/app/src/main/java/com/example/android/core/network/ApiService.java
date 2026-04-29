package com.example.android.core.network;

import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.appointment.AppointmentCreateRequest;
import com.example.android.data.model.auth.LoginRequest;
import com.example.android.data.model.order.Order;
import com.example.android.data.model.pet.Pet;
import com.example.android.data.model.product.Product;
import com.example.android.data.model.promotion.Promotion;
import com.example.android.data.model.review.Review;
import com.example.android.data.model.service.Service;
import com.example.android.data.model.user.Customer;
import com.example.android.data.model.user.User;
import com.example.android.data.model.appointment.Appointment;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;

/**
 * Central API Service interface defining all API endpoints.
 * All endpoints match backend routes defined in backend/src/routes/.
 */
public interface ApiService {

    // ============ AUTH ============
    @POST("auth/login")
    Call<ApiResponse<LoginResponse>> login(@Body LoginRequest request);

    @POST("auth/register")
    Call<ApiResponse<RegisterResponse>> register(@Body RegisterRequest request);

    @POST("auth/logout")
    Call<ApiResponse<Void>> logout();

    @GET("auth/me")
    Call<ApiResponse<User>> getCurrentUser();

    @PUT("auth/profile")
    Call<ApiResponse<User>> updateProfile(@Body User user);

    @PUT("auth/change-password")
    Call<ApiResponse<Void>> changePassword(@Body Map<String, String> body);

    @POST("auth/forgot-password")
    Call<ApiResponse<Void>> forgotPassword(@Body Map<String, String> body);

    @POST("auth/reset-password")
    Call<ApiResponse<Void>> resetPassword(@Body Map<String, String> body);

    // ============ CUSTOMERS ============
    @GET("customers")
    Call<ApiResponse<List<Customer>>> getCustomers(@QueryMap Map<String, Object> params);

    @GET("customers/{id}")
    Call<ApiResponse<Customer>> getCustomerById(@Path("id") String id);

    @PUT("customers/{id}")
    Call<ApiResponse<Customer>> updateCustomer(@Path("id") String id, @Body Customer customer);

    // ============ STAFF ============
    @GET("staff")
    Call<ApiResponse<List<User>>> getStaff(@QueryMap Map<String, Object> params);

    @GET("staff/{id}")
    Call<ApiResponse<User>> getStaffById(@Path("id") String id);

    @PUT("staff/{id}")
    Call<ApiResponse<User>> updateStaff(@Path("id") String id, @Body Map<String, Object> body);

    @PUT("staff/{id}/toggle-active")
    Call<ApiResponse<User>> toggleStaffActive(@Path("id") String id);

    // ============ PETS ============
    @GET("pets")
    Call<ApiResponse<List<Pet>>> getPets(@QueryMap Map<String, Object> params);

    @GET("pets/my")
    Call<ApiResponse<List<Pet>>> getMyPets();

    @GET("pets/{id}")
    Call<ApiResponse<Pet>> getPetById(@Path("id") String id);

    @POST("pets")
    Call<ApiResponse<Pet>> createPet(@Body Pet pet);

    @PUT("pets/{id}")
    Call<ApiResponse<Pet>> updatePet(@Path("id") String id, @Body Pet pet);

    @DELETE("pets/{id}")
    Call<ApiResponse<Void>> deletePet(@Path("id") String id);

    @GET("pet-types")
    Call<ApiResponse<List<PetType>>> getPetTypes();

    @GET("pet-breeds")
    Call<ApiResponse<List<PetBreed>>> getPetBreeds(@Query("typeId") String typeId);

    // ============ PET MEDICAL RECORDS ============
    @GET("pet-medical-records")
    Call<ApiResponse<List<Object>>> getMedicalRecords(@Query("petId") String petId);

    @POST("pet-medical-records")
    Call<ApiResponse<Object>> createMedicalRecord(@Body Map<String, Object> body);

    // ============ VACCINATIONS ============
    @GET("vaccinations")
    Call<ApiResponse<List<Object>>> getVaccinations(@Query("petId") String petId);

    @POST("vaccinations")
    Call<ApiResponse<Object>> createVaccination(@Body Map<String, Object> body);

    @PUT("vaccinations/{id}")
    Call<ApiResponse<Object>> updateVaccination(@Path("id") String id, @Body Map<String, Object> body);

    @DELETE("vaccinations/{id}")
    Call<ApiResponse<Void>> deleteVaccination(@Path("id") String id);

    // ============ PRODUCTS ============
    @GET("products")
    Call<ApiResponse<List<Product>>> getProducts(@QueryMap Map<String, Object> params);

    @GET("products/{id}")
    Call<ApiResponse<Product>> getProductById(@Path("id") String id);

    @POST("products")
    Call<ApiResponse<Product>> createProduct(@Body Product product);

    @PUT("products/{id}")
    Call<ApiResponse<Product>> updateProduct(@Path("id") String id, @Body Product product);

    @DELETE("products/{id}")
    Call<ApiResponse<Void>> deleteProduct(@Path("id") String id);

    @GET("product-categories")
    Call<ApiResponse<List<ProductCategory>>> getProductCategories();

    // ============ SERVICES ============
    @GET("services")
    Call<ApiResponse<List<Service>>> getServices(@QueryMap Map<String, Object> params);

    @GET("services/{id}")
    Call<ApiResponse<Service>> getServiceById(@Path("id") String id);

    @POST("services")
    Call<ApiResponse<Service>> createService(@Body Service service);

    @PUT("services/{id}")
    Call<ApiResponse<Service>> updateService(@Path("id") String id, @Body Service service);

    @DELETE("services/{id}")
    Call<ApiResponse<Void>> deleteService(@Path("id") String id);

    @GET("service-categories")
    Call<ApiResponse<List<ServiceCategory>>> getServiceCategories();

    @GET("service-prices")
    Call<ApiResponse<List<Object>>> getServicePrices(
            @Query("serviceId") String serviceId,
            @Query("petTypeId") String petTypeId);

    @GET("service-pet-types/{serviceId}")
    Call<ApiResponse<List<Object>>> getServicePetTypes(@Path("serviceId") String serviceId);

    // ============ ORDERS ============
    @GET("orders")
    Call<ApiResponse<List<Order>>> getOrders(@QueryMap Map<String, Object> params);

    @GET("orders/my")
    Call<ApiResponse<List<Order>>> getMyOrders();

    @GET("orders/recent")
    Call<ApiResponse<List<Order>>> getRecentOrders(@Query("limit") int limit);

    @GET("orders/{id}")
    Call<ApiResponse<Order>> getOrderById(@Path("id") String id);

    @POST("orders")
    Call<ApiResponse<Order>> createOrder(@Body Order order);

    @PUT("orders/{id}/status")
    Call<ApiResponse<Order>> updateOrderStatus(@Path("id") String id, @Body Map<String, String> status);

    @PUT("orders/{id}/cancel")
    Call<ApiResponse<Order>> cancelOrder(@Path("id") String id, @Body Map<String, String> reason);

    @GET("orders/{id}/items")
    Call<ApiResponse<List<Object>>> getOrderItems(@Path("id") String id);

    // ============ PAYMENTS ============
    @POST("payments")
    Call<ApiResponse<Object>> createPayment(@Body Map<String, Object> body);

    @GET("payments/order/{orderId}")
    Call<ApiResponse<Object>> getPaymentByOrder(@Path("orderId") String orderId);

    // ============ APPOINTMENTS ============
    @GET("appointments")
    Call<ApiResponse<List<Appointment>>> getAppointments(@QueryMap Map<String, Object> params);

    @GET("appointments/my")
    Call<ApiResponse<List<Appointment>>> getMyAppointments();

    @GET("appointments/today/count")
    Call<ApiResponse<Integer>> getTodayAppointmentsCount();

    @GET("appointments/{id}")
    Call<ApiResponse<Appointment>> getAppointmentById(@Path("id") String id);

    @POST("appointments")
    Call<ApiResponse<Appointment>> createAppointment(@Body AppointmentCreateRequest request);

    @PUT("appointments/{id}")
    Call<ApiResponse<Appointment>> updateAppointment(@Path("id") String id, @Body Appointment appointment);

    @PUT("appointments/{id}/status")
    Call<ApiResponse<Appointment>> updateAppointmentStatus(@Path("id") String id, @Body Map<String, String> status);

    @PUT("appointments/{id}/cancel")
    Call<ApiResponse<Appointment>> cancelAppointment(@Path("id") String id, @Body Map<String, String> reason);

    @GET("appointments/available-slots")
    Call<ApiResponse<List<String>>> getAvailableSlots(@Query("date") String date, @Query("serviceId") String serviceId);

    @GET("appointments/staff/{staffId}")
    Call<ApiResponse<List<Appointment>>> getStaffAppointments(@Path("staffId") String staffId, @Query("date") String date);

    // ============ PROMOTIONS ============
    @GET("promotions")
    Call<ApiResponse<List<Promotion>>> getPromotions(@QueryMap Map<String, Object> params);

    @GET("promotions/active")
    Call<ApiResponse<List<Promotion>>> getActivePromotions();

    @GET("promotions/{id}")
    Call<ApiResponse<Promotion>> getPromotionById(@Path("id") String id);

    @POST("promotions")
    Call<ApiResponse<Promotion>> createPromotion(@Body Promotion promotion);

    @PUT("promotions/{id}")
    Call<ApiResponse<Promotion>> updatePromotion(@Path("id") String id, @Body Promotion promotion);

    @DELETE("promotions/{id}")
    Call<ApiResponse<Void>> deletePromotion(@Path("id") String id);

    // ============ REVIEWS ============
    @GET("reviews")
    Call<ApiResponse<List<Review>>> getReviews(@QueryMap Map<String, Object> params);

    @GET("reviews/my")
    Call<ApiResponse<List<Review>>> getMyReviews();

    @GET("reviews/service/{serviceId}")
    Call<ApiResponse<List<Review>>> getServiceReviews(@Path("serviceId") String serviceId);

    @GET("reviews/service/{serviceId}/stats")
    Call<ApiResponse<RatingStats>> getServiceRatingStats(@Path("serviceId") String serviceId);

    @POST("reviews")
    Call<ApiResponse<Review>> createReview(@Body Review review);

    @DELETE("reviews/{id}")
    Call<ApiResponse<Void>> deleteReview(@Path("id") String id);

    // ============ DASHBOARD ============
    @GET("dashboard")
    Call<ApiResponse<DashboardSummary>> getDashboard();

    @GET("dashboard/revenue")
    Call<ApiResponse<List<RevenueStat>>> getRevenueStats(@Query("period") String period);

    @GET("dashboard/top-products")
    Call<ApiResponse<List<Object>>> getTopProducts(@Query("limit") int limit);

    @GET("dashboard/top-services")
    Call<ApiResponse<List<Object>>> getTopServices(@Query("limit") int limit);

    @GET("dashboard/low-stock")
    Call<ApiResponse<List<Product>>> getLowStockProducts(@Query("limit") int limit);

    // ============ UPLOAD ============
    @Multipart
    @POST("upload/image")
    Call<ApiResponse<UploadResponse>> uploadImage(@Part MultipartBody.Part image);

    @Multipart
    @POST("upload/avatar")
    Call<ApiResponse<UploadResponse>> uploadAvatar(@Part MultipartBody.Part image);

    @Multipart
    @POST("upload/pet")
    Call<ApiResponse<UploadResponse>> uploadPetImage(@Part MultipartBody.Part image);

    @Multipart
    @POST("upload/product")
    Call<ApiResponse<UploadResponse>> uploadProductImage(@Part MultipartBody.Part image);

    @DELETE("upload/{publicId}")
    Call<ApiResponse<Void>> deleteImage(@Path("publicId") String publicId);

    // ============ Inner Response Classes ============
    // These are simple DTOs for responses that don't have dedicated model classes

    class LoginResponse {
        public String token;
        public User user;
    }

    class RegisterResponse {
        public String token;
        public User user;
    }

    class RegisterRequest {
        public String full_name;
        public String email;
        public String password;
        public String phone;
    }

    class DashboardSummary {
        public int totalOrders;
        public int todayOrders;
        public int totalCustomers;
        public int todayAppointments;
        public int lowStockProducts;
        public int pendingOrders;
        public double totalRevenue;
    }

    class RevenueStat {
        public String _id; // date string
        public double revenue;
        public int orders;
    }

    class RatingStats {
        public double averageRating;
        public int totalReviews;
        public int fiveStars;
        public int fourStars;
        public int threeStars;
        public int twoStars;
        public int oneStar;
    }

    class PetType {
        public String _id;
        public String name;
        public String description;
        public boolean is_active;
    }

    class PetBreed {
        public String _id;
        public String name;
        public String pet_type_id;
        public String description;
        public boolean is_active;
    }

    class ProductCategory {
        public String _id;
        public String name;
        public String description;
        public boolean is_active;
    }

    class ServiceCategory {
        public String _id;
        public String name;
        public String description;
        public boolean is_active;
    }

    class UploadResponse {
        public String url;
        public String secureUrl;
        public String publicId;
        public String format;
        public String folder;
    }
}
