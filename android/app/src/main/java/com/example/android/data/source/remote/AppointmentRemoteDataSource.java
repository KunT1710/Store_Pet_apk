package com.example.android.data.source.remote;

import com.example.android.core.network.RetrofitClient;
import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.appointment.Appointment;
import com.example.android.data.model.appointment.AppointmentCreateRequest;
import com.example.android.data.model.appointment.AppointmentServiceItem;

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
 * Remote data source for appointment operations
 */
public class AppointmentRemoteDataSource {

    private final Retrofit retrofit;

    public AppointmentRemoteDataSource() {
        this.retrofit = RetrofitClient.getInstance().getRetrofit();
    }

    private AppointmentService createService() {
        return retrofit.create(AppointmentService.class);
    }

    // ============ Appointments ============

    // Get all appointments (Admin/Staff)
    public Call<ApiResponse<List<Appointment>>> getAppointments() {
        return createService().getAppointments(null);
    }

    // Get appointments with filters
    public Call<ApiResponse<List<Appointment>>> getAppointments(Map<String, Object> params) {
        return createService().getAppointmentsWithParams(params);
    }

    // Get my appointments (Customer)
    public Call<ApiResponse<List<Appointment>>> getMyAppointments() {
        return createService().getMyAppointments();
    }

    // Get appointment by ID
    public Call<ApiResponse<Appointment>> getAppointmentById(String id) {
        return createService().getAppointmentById(id);
    }

    // Create appointment
    public Call<ApiResponse<Appointment>> createAppointment(AppointmentCreateRequest request) {
        return createService().createAppointment(request);
    }

    // Update appointment
    public Call<ApiResponse<Appointment>> updateAppointment(String id, Appointment appointment) {
        return createService().updateAppointment(id, appointment);
    }

    // Update appointment status
    public Call<ApiResponse<Appointment>> updateAppointmentStatus(String id, String status) {
        return createService().updateAppointmentStatus(id, new StatusUpdate(status));
    }

    // Cancel appointment
    public Call<ApiResponse<Appointment>> cancelAppointment(String id, String reason) {
        return createService().cancelAppointment(id, new CancelRequest(reason));
    }

    // ============ Appointment Services ============

    // Get services for appointment
    public Call<ApiResponse<List<AppointmentServiceItem>>> getAppointmentServices(String appointmentId) {
        return createService().getAppointmentServices(appointmentId);
    }

    // Add service to appointment
    public Call<ApiResponse<AppointmentServiceItem>> addServiceToAppointment(String appointmentId, AppointmentServiceItem service) {
        return createService().addServiceToAppointment(appointmentId, service);
    }

    // ============ Availability ============

    // Get available slots
    public Call<ApiResponse<List<String>>> getAvailableSlots(String date, String serviceId) {
        return createService().getAvailableSlots(date, serviceId);
    }

    // Get staff appointments
    public Call<ApiResponse<List<Appointment>>> getStaffAppointments(String staffId, String date) {
        return createService().getStaffAppointments(staffId, date);
    }

    /**
     * Appointment API Service interface
     */
    public interface AppointmentService {

        // Appointment endpoints
        @GET("appointments")
        Call<ApiResponse<List<Appointment>>> getAppointments(@Query("page") Integer page);

        @GET("appointments")
        Call<ApiResponse<List<Appointment>>> getAppointmentsWithParams(@QueryMap Map<String, Object> params);

        @GET("appointments/my")
        Call<ApiResponse<List<Appointment>>> getMyAppointments();

        @GET("appointments/{id}")
        Call<ApiResponse<Appointment>> getAppointmentById(@Path("id") String id);

        @POST("appointments")
        Call<ApiResponse<Appointment>> createAppointment(@Body AppointmentCreateRequest request);

        @PUT("appointments/{id}")
        Call<ApiResponse<Appointment>> updateAppointment(@Path("id") String id, @Body Appointment appointment);

        @PUT("appointments/{id}/status")
        Call<ApiResponse<Appointment>> updateAppointmentStatus(@Path("id") String id, @Body StatusUpdate status);

        @PUT("appointments/{id}/cancel")
        Call<ApiResponse<Appointment>> cancelAppointment(@Path("id") String id, @Body CancelRequest reason);

        // Appointment services
        @GET("appointments/{id}/services")
        Call<ApiResponse<List<AppointmentServiceItem>>> getAppointmentServices(@Path("id") String appointmentId);

        @POST("appointments/{id}/services")
        Call<ApiResponse<AppointmentServiceItem>> addServiceToAppointment(
                @Path("id") String appointmentId,
                @Body AppointmentServiceItem service
        );

        // Availability
        @GET("appointments/available-slots")
        Call<ApiResponse<List<String>>> getAvailableSlots(
                @Query("date") String date,
                @Query("serviceId") String serviceId
        );

        @GET("appointments/staff/{staffId}")
        Call<ApiResponse<List<Appointment>>> getStaffAppointments(
                @Path("staffId") String staffId,
                @Query("date") String date
        );
    }

    /**
     * Status update request
     */
    public static class StatusUpdate {
        public String status;

        public StatusUpdate(String status) {
            this.status = status;
        }
    }

    /**
     * Cancel request
     */
    public static class CancelRequest {
        public String reason;

        public CancelRequest(String reason) {
            this.reason = reason;
        }
    }
}
