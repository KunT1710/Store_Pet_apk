package com.example.android.data.remote;

import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.appointment.Appointment;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * Appointment API Service
 */
public interface AppointmentService {

    @GET("appointments")
    Call<ApiResponse<List<Appointment>>> getMyAppointments();

    @GET("appointments/{id}")
    Call<ApiResponse<Appointment>> getAppointmentById(@Path("id") String id);

    @POST("appointments")
    Call<ApiResponse<Appointment>> createAppointment(@Body Appointment appointment);

    @PUT("appointments/{id}")
    Call<ApiResponse<Appointment>> updateAppointment(@Path("id") String id, @Body Appointment appointment);

    @PUT("appointments/{id}/cancel")
    Call<ApiResponse<Appointment>> cancelAppointment(@Path("id") String id);

    @DELETE("appointments/{id}")
    Call<ApiResponse> deleteAppointment(@Path("id") String id);
}
