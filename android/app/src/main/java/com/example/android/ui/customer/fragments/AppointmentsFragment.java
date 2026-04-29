package com.example.android.ui.customer.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.data.model.appointment.Appointment;
import com.example.android.core.network.RetrofitClient;
import com.example.android.data.remote.AppointmentService;
import com.example.android.data.model.ApiResponse;
import com.example.android.databinding.FragmentAppointmentsBinding;
import com.example.android.ui.customer.adapters.AppointmentAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Appointments Fragment - Lịch hẹn của khách hàng
 */
public class AppointmentsFragment extends Fragment {

    private FragmentAppointmentsBinding binding;
    private AppointmentService appointmentService;
    private AppointmentAdapter appointmentAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAppointmentsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        appointmentService = RetrofitClient.getInstance().createService(AppointmentService.class);

        setupUI();
        loadAppointments("upcoming");
    }

    private void setupUI() {
        // Setup RecyclerView with adapter
        appointmentAdapter = new AppointmentAdapter();
        binding.rvAppointments.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvAppointments.setAdapter(appointmentAdapter);

        // Handle appointment click
        appointmentAdapter.setOnAppointmentClickListener(appointment -> {
            showToast("Xem lịch hẹn: " + appointment.getPetName());
        });

        // Tab selection
        binding.tabLayout.addOnTabSelectedListener(new com.google.android.material.tabs.TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(com.google.android.material.tabs.TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0:
                        loadAppointments("upcoming");
                        break;
                    case 1:
                        loadAppointments("completed");
                        break;
                    case 2:
                        loadAppointments("cancelled");
                        break;
                }
            }

            @Override
            public void onTabUnselected(com.google.android.material.tabs.TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(com.google.android.material.tabs.TabLayout.Tab tab) {}
        });

        binding.fabAdd.setOnClickListener(v -> {
            showToast("Tạo lịch hẹn mới");
        });

        binding.btnBookNow.setOnClickListener(v -> {
            showToast("Tạo lịch hẹn mới");
        });
    }

    private void loadAppointments(String status) {
        showLoading(true);

        appointmentService.getMyAppointments().enqueue(new Callback<ApiResponse<List<Appointment>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Appointment>>> call,
                                   @NonNull Response<ApiResponse<List<Appointment>>> response) {
                showLoading(false);

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<Appointment> appointments = response.body().getData();
                    updateUI(appointments);
                } else {
                    updateUI(new ArrayList<>());
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<Appointment>>> call, @NonNull Throwable t) {
                showLoading(false);
                showToast("Lỗi: " + t.getMessage());
                updateUI(new ArrayList<>());
            }
        });
    }

    private void updateUI(List<Appointment> appointments) {
        if (appointments == null || appointments.isEmpty()) {
            showEmptyState(true);
        } else {
            showEmptyState(false);
            appointmentAdapter.submitList(appointments);
        }
    }

    private void showEmptyState(boolean show) {
        binding.emptyState.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.rvAppointments.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void showToast(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
