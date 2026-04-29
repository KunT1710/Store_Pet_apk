package com.example.android.ui.customer.pet.appointment.create;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.session.SessionManager;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.appointment.Appointment;
import com.example.android.data.model.appointment.AppointmentCreateRequest;
import com.example.android.data.model.pet.Pet;
import com.example.android.data.model.service.Service;
import com.example.android.data.repository.AppointmentRepository;
import com.example.android.data.repository.PetRepository;
import com.example.android.data.repository.ServiceRepository;

import java.util.List;

/**
 * ViewModel for Appointment Create screen - Customer app
 */
public class AppointmentCreateViewModel extends ViewModel {

    private final AppointmentRepository appointmentRepository;
    private final PetRepository petRepository;
    private final ServiceRepository serviceRepository;
    private final SessionManager sessionManager;

    private final MutableLiveData<UiState<List<Pet>>> petsState = new MutableLiveData<>();
    public LiveData<UiState<List<Pet>>> getPetsState() {
        return petsState;
    }

    private final MutableLiveData<UiState<List<Service>>> servicesState = new MutableLiveData<>();
    public LiveData<UiState<List<Service>>> getServicesState() {
        return servicesState;
    }

    private final MutableLiveData<UiState<List<String>>> timeSlotsState = new MutableLiveData<>();
    public LiveData<UiState<List<String>>> getTimeSlotsState() {
        return timeSlotsState;
    }

    private final MutableLiveData<UiState<Appointment>> createState = new MutableLiveData<>();
    public LiveData<UiState<Appointment>> getCreateState() {
        return createState;
    }

    private String selectedPetId;
    private String selectedDate;
    private String selectedTime;
    private List<String> selectedServiceIds;

    public AppointmentCreateViewModel() {
        this.appointmentRepository = AppointmentRepository.getInstance();
        this.petRepository = PetRepository.getInstance();
        this.serviceRepository = ServiceRepository.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }

    public void init(String petId) {
        this.selectedPetId = petId;
        loadPets();
        loadServices();
    }

    private void loadPets() {
        petsState.setValue(UiState.loading());
        // Sử dụng getMyPets() thay vì getPetsByCustomer()
        petRepository.getMyPets(new PetRepository.PetListCallback() {
            @Override
            public void onSuccess(List<Pet> items) {
                if (items != null && !items.isEmpty()) {
                    petsState.setValue(UiState.success(items));
                } else {
                    petsState.setValue(UiState.empty());
                }
            }

            @Override
            public void onError(String message) {
                petsState.setValue(UiState.error(message));
            }
        });
    }

    private void loadServices() {
        servicesState.setValue(UiState.loading());
        // Sử dụng getServices() thay vì getActiveServices()
        serviceRepository.getServices(new ServiceRepository.ServiceListCallback() {
            @Override
            public void onSuccess(List<Service> items) {
                if (items != null && !items.isEmpty()) {
                    servicesState.setValue(UiState.success(items));
                } else {
                    servicesState.setValue(UiState.empty());
                }
            }

            @Override
            public void onError(String message) {
                servicesState.setValue(UiState.error(message));
            }
        });
    }

    public void loadTimeSlots(String date) {
        this.selectedDate = date;
        // Nếu chưa chọn dịch vụ thì không lấy được khung giờ (vì khung giờ phụ thuộc vào thời gian thực hiện dịch vụ)
        String firstServiceId = (selectedServiceIds != null && !selectedServiceIds.isEmpty()) ? selectedServiceIds.get(0) : "";
        
        timeSlotsState.setValue(UiState.loading());
        // Sử dụng SlotsCallback thay vì AppointmentListCallback
        appointmentRepository.getAvailableSlots(date, firstServiceId, new AppointmentRepository.SlotsCallback() {
            @Override
            public void onSuccess(List<String> items) {
                if (items != null && !items.isEmpty()) {
                    timeSlotsState.setValue(UiState.success(items));
                } else {
                    timeSlotsState.setValue(UiState.empty());
                }
            }

            @Override
            public void onError(String message) {
                timeSlotsState.setValue(UiState.error(message));
            }
        });
    }

    public void selectPet(String petId) {
        this.selectedPetId = petId;
    }

    public void selectDate(String date) {
        this.selectedDate = date;
        if (date != null && !date.isEmpty()) {
            loadTimeSlots(date);
        }
    }

    public void selectTime(String time) {
        this.selectedTime = time;
    }

    public void selectServices(List<String> serviceIds) {
        this.selectedServiceIds = serviceIds;
        // Reload time slots when service changes as it might affect availability
        if (selectedDate != null && !selectedDate.isEmpty()) {
            loadTimeSlots(selectedDate);
        }
    }

    public void createAppointment(String notes) {
        String validationError = validateForm();
        if (validationError != null) {
            createState.setValue(UiState.error(validationError));
            return;
        }

        createState.setValue(UiState.loading());

        // Chuyển đổi List<String> serviceIds sang List<ServiceItem> theo yêu cầu của model
        java.util.List<AppointmentCreateRequest.ServiceItem> serviceItems = new java.util.ArrayList<>();
        if (selectedServiceIds != null) {
            for (String id : selectedServiceIds) {
                serviceItems.add(new AppointmentCreateRequest.ServiceItem(id));
            }
        }
        
        AppointmentCreateRequest request = new AppointmentCreateRequest();
        // Bỏ setCustomerId vì model không có và server lấy từ Token
        request.setPetId(selectedPetId);
        request.setAppointmentDate(selectedDate);
        request.setAppointmentTime(selectedTime);
        request.setServices(serviceItems);
        request.setNotes(notes);

        appointmentRepository.createAppointment(request, 
            new AppointmentRepository.AppointmentCallback() {
                @Override
                public void onSuccess(Appointment item) {
                    createState.setValue(UiState.success(item));
                }

                @Override
                public void onError(String message) {
                    createState.setValue(UiState.error(message));
                }
            });
    }

    private String validateForm() {
        if (selectedPetId == null || selectedPetId.isEmpty()) {
            return "Vui lòng chọn thú cưng";
        }
        if (selectedDate == null || selectedDate.isEmpty()) {
            return "Vui lòng chọn ngày";
        }
        if (selectedTime == null || selectedTime.isEmpty()) {
            return "Vui lòng chọn giờ";
        }
        if (selectedServiceIds == null || selectedServiceIds.isEmpty()) {
            return "Vui lòng chọn dịch vụ";
        }
        return null;
    }

    public String getSelectedPetId() { return selectedPetId; }
    public String getSelectedDate() { return selectedDate; }
    public String getSelectedTime() { return selectedTime; }
}
