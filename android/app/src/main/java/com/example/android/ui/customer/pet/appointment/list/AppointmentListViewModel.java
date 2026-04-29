package com.example.android.ui.customer.pet.appointment.list;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.session.SessionManager;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.appointment.Appointment;
import com.example.android.data.repository.AppointmentRepository;

import java.util.List;

/**
 * ViewModel for Appointment List screen - Customer app
 */
public class AppointmentListViewModel extends ViewModel {

    private final AppointmentRepository appointmentRepository;
    private final SessionManager sessionManager;

    // Appointments state
    private final MutableLiveData<UiState<List<Appointment>>> appointmentsState = new MutableLiveData<>();
    public LiveData<UiState<List<Appointment>>> getAppointmentsState() {
        return appointmentsState;
    }

    // Filter state
    private String currentFilter = "all"; // all, upcoming, completed, cancelled

    private List<Appointment> allAppointments;

    public AppointmentListViewModel() {
        this.appointmentRepository = AppointmentRepository.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }

    public void loadAppointments() {
        if (!sessionManager.isLoggedIn()) {
            appointmentsState.setValue(UiState.error("Vui lòng đăng nhập"));
            return;
        }

        appointmentsState.setValue(UiState.loading());

        appointmentRepository.getMyAppointments(new AppointmentRepository.AppointmentListCallback() {
            @Override
            public void onSuccess(List<Appointment> appointments) {
                allAppointments = appointments;
                filterAppointments();
            }

            @Override
            public void onError(String message) {
                appointmentsState.setValue(UiState.error(message));
            }
        });
    }

    public void refresh() {
        loadAppointments();
    }

    public void setFilter(String filter) {
        this.currentFilter = filter;
        filterAppointments();
    }

    private void filterAppointments() {
        if (allAppointments == null) return;

        List<Appointment> filtered;
        switch (currentFilter) {
            case "upcoming":
                filtered = filterUpcoming(allAppointments);
                break;
            case "completed":
                filtered = filterCompleted(allAppointments);
                break;
            case "cancelled":
                filtered = filterCancelled(allAppointments);
                break;
            default:
                filtered = allAppointments;
        }

        if (filtered.isEmpty()) {
            appointmentsState.setValue(UiState.empty());
        } else {
            appointmentsState.setValue(UiState.success(filtered));
        }
    }

    private List<Appointment> filterUpcoming(List<Appointment> appointments) {
        java.util.ArrayList<Appointment> result = new java.util.ArrayList<>();
        if (appointments == null) return result;
        for (Appointment apt : appointments) {
            if (apt.isPending() || apt.isConfirmed()) {
                result.add(apt);
            }
        }
        return result;
    }

    private List<Appointment> filterCompleted(List<Appointment> appointments) {
        java.util.ArrayList<Appointment> result = new java.util.ArrayList<>();
        if (appointments == null) return result;
        for (Appointment apt : appointments) {
            if (apt.isCompleted()) {
                result.add(apt);
            }
        }
        return result;
    }

    private List<Appointment> filterCancelled(List<Appointment> appointments) {
        java.util.ArrayList<Appointment> result = new java.util.ArrayList<>();
        if (appointments == null) return result;
        for (Appointment apt : appointments) {
            if (apt.isCancelled()) {
                result.add(apt);
            }
        }
        return result;
    }

    public void cancelAppointment(String appointmentId, String reason, final StatusCallback callback) {
        appointmentRepository.cancelAppointment(appointmentId, reason, new AppointmentRepository.AppointmentCallback() {
            @Override
            public void onSuccess(Appointment appointment) {
                loadAppointments();
                if (callback != null) callback.onSuccess();
            }

            @Override
            public void onError(String message) {
                if (callback != null) callback.onError(message);
            }
        });
    }

    public int getTotalCount() {
        return allAppointments != null ? allAppointments.size() : 0;
    }

    public int getUpcomingCount() {
        return filterUpcoming(allAppointments).size();
    }

    public int getCompletedCount() {
        return filterCompleted(allAppointments).size();
    }

    public interface StatusCallback {
        void onSuccess();
        void onError(String message);
    }
}
