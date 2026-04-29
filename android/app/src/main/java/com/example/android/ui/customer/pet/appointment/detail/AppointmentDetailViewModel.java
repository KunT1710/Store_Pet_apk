package com.example.android.ui.customer.pet.appointment.detail;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.session.SessionManager;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.appointment.Appointment;
import com.example.android.data.model.review.Review;
import com.example.android.data.repository.AppointmentRepository;
import com.example.android.data.repository.ReviewRepository;

import java.util.List;

/**
 * ViewModel for Appointment Detail screen - Customer app
 */
public class AppointmentDetailViewModel extends ViewModel {

    private final AppointmentRepository appointmentRepository;
    private final ReviewRepository reviewRepository;
    private final SessionManager sessionManager;

    private final MutableLiveData<UiState<Appointment>> appointmentState = new MutableLiveData<>();
    public LiveData<UiState<Appointment>> getAppointmentState() {
        return appointmentState;
    }

    private final MutableLiveData<UiState<List<Review>>> reviewsState = new MutableLiveData<>();
    public LiveData<UiState<List<Review>>> getReviewsState() {
        return reviewsState;
    }

    private final MutableLiveData<Boolean> cancelResult = new MutableLiveData<>();
    public LiveData<Boolean> getCancelResult() {
        return cancelResult;
    }

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    private String currentAppointmentId;

    public AppointmentDetailViewModel() {
        this.appointmentRepository = AppointmentRepository.getInstance();
        this.reviewRepository = ReviewRepository.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }

    public void loadAppointment(String appointmentId) {
        this.currentAppointmentId = appointmentId;

        appointmentState.setValue(UiState.loading());
        isLoading.setValue(true);

        appointmentRepository.getAppointmentById(appointmentId, 
            new AppointmentRepository.AppointmentCallback() {
                @Override
                public void onSuccess(Appointment item) {
                    appointmentState.setValue(UiState.success(item));
                    isLoading.setValue(false);
                    loadReviews(appointmentId);
                }

                @Override
                public void onError(String message) {
                    appointmentState.setValue(UiState.error(message));
                    isLoading.setValue(false);
                }
            });
    }

    public void loadReviews(String appointmentId) {
        reviewsState.setValue(UiState.loading());

        reviewRepository.getReviewsByAppointment(appointmentId, 
            new ReviewRepository.ReviewCallback<List<Review>>() {
                @Override
                public void onSuccess(List<Review> items) {
                    if (items != null && !items.isEmpty()) {
                        reviewsState.setValue(UiState.success(items));
                    } else {
                        reviewsState.setValue(UiState.empty());
                    }
                }

                @Override
                public void onError(String message) {
                    reviewsState.setValue(UiState.error(message));
                }
            });
    }

    public void cancelAppointment(String appointmentId, String reason) {
        appointmentState.setValue(UiState.loading());

        // Repository yêu cầu: id, reason, callback
        appointmentRepository.cancelAppointment(appointmentId, reason, 
            new AppointmentRepository.AppointmentCallback() {
                @Override
                public void onSuccess(Appointment item) {
                    cancelResult.setValue(true);
                    appointmentState.setValue(UiState.success(item));
                }

                @Override
                public void onError(String message) {
                    cancelResult.setValue(false);
                    appointmentState.setValue(UiState.error(message));
                }
            });
    }

    public void refresh() {
        if (currentAppointmentId != null) {
            loadAppointment(currentAppointmentId);
        }
    }

    public boolean canCancel() {
        Appointment appointment = appointmentState.getValue() != null ? 
            appointmentState.getValue().getDataOrNull() : null;
        if (appointment == null) return false;
        return appointment.isPending() || appointment.isConfirmed();
    }

    public boolean canReview() {
        Appointment appointment = appointmentState.getValue() != null ? 
            appointmentState.getValue().getDataOrNull() : null;
        if (appointment == null) return false;
        return appointment.isCompleted();
    }

    public boolean canBookAgain() {
        Appointment appointment = appointmentState.getValue() != null ? 
            appointmentState.getValue().getDataOrNull() : null;
        if (appointment == null) return false;
        return appointment.isCompleted() || appointment.isCancelled();
    }

    public String getUserId() {
        return sessionManager.getUserId();
    }
}
