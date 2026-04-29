package com.example.android.ui.admin.staff;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.data.model.user.Staff;
import com.example.android.data.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for Staff Management
 */
public class StaffManageViewModel extends ViewModel {

    private final MutableLiveData<UiState<List<Staff>>> staffListState = new MutableLiveData<>(UiState.idle());
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private List<Staff> allStaff = new ArrayList<>();
    private String currentSearch = "";
    private String currentPositionFilter = null;

    public LiveData<UiState<List<Staff>>> getStaffListState() {
        return staffListState;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public void loadStaff() {
        staffListState.setValue(UiState.loading());

        try {
            UserRepository repo = UserRepository.getInstance();
            repo.getStaff(new UserRepository.StaffListCallback() {
                @Override
                public void onSuccess(List<Staff> staffList) {
                    allStaff = staffList;
                    staffListState.postValue(UiState.success(applyFilters()));
                }

                @Override
                public void onError(String message) {
                    staffListState.postValue(UiState.error(message));
                    errorMessage.postValue(message);
                }
            });
        } catch (Exception e) {
            // Use mock data for demo
            allStaff = generateMockStaff();
            staffListState.postValue(UiState.success(allStaff));
        }
    }

    public void search(String query) {
        currentSearch = query != null ? query.toLowerCase() : "";
        staffListState.setValue(UiState.success(applyFilters()));
    }

    public void filterByPosition(String position) {
        currentPositionFilter = position;
        staffListState.setValue(UiState.success(applyFilters()));
    }

    private List<Staff> applyFilters() {
        List<Staff> filtered = new ArrayList<>();

        for (Staff staff : allStaff) {
            // Apply search filter
            boolean matchesSearch = currentSearch.isEmpty() ||
                    staff.getDisplayName().toLowerCase().contains(currentSearch) ||
                    staff.getEmail().toLowerCase().contains(currentSearch) ||
                    staff.getPositionDisplayName().toLowerCase().contains(currentSearch);

            // Apply position filter
            boolean matchesPosition = currentPositionFilter == null ||
                    (staff.getPosition() != null && staff.getPosition().equals(currentPositionFilter));

            if (matchesSearch && matchesPosition) {
                filtered.add(staff);
            }
        }

        return filtered;
    }

    public void toggleStaffActive(String staffId) {
        for (int i = 0; i < allStaff.size(); i++) {
            if (allStaff.get(i).getId().equals(staffId)) {
                Staff staff = allStaff.get(i);
                staff.setWorking(!staff.isWorking());
                allStaff.set(i, staff);
                break;
            }
        }
        staffListState.setValue(UiState.success(applyFilters()));
    }

    public void refresh() {
        loadStaff();
    }

    private List<Staff> generateMockStaff() {
        List<Staff> list = new ArrayList<>();

        String[] names = {"Nguyễn Văn A", "Trần Thị B", "Lê Văn C", "Phạm Thị D"};
        String[] positions = {"veterinarian", "receptionist", "groomer", "manager"};
        String[] emails = {"dr.nguyenvana@storepet.com", "tran.reception@storepet.com",
                          "le.groomer@storepet.com", "pham.manager@storepet.com"};

        for (int i = 0; i < names.length; i++) {
            Staff s = new Staff();
            s.setId("STAFF" + (i + 1));
            s.setPosition(positions[i]);
            s.setWorking(true);
            list.add(s);
        }
        return list;
    }

    // ============ UiState ============

    public static class UiState<T> {
        public final State state;
        public final T data;
        public final String message;

        public enum State {
            IDLE, LOADING, SUCCESS, ERROR, EMPTY
        }

        private UiState(State state, T data, String message) {
            this.state = state;
            this.data = data;
            this.message = message;
        }

        public boolean isLoading() { return state == State.LOADING; }
        public boolean isSuccess() { return state == State.SUCCESS; }
        public boolean isError() { return state == State.ERROR; }
        public T getDataOrNull() { return data; }
        public String getMessage() { return message; }

        public static <T> UiState<T> idle() { return new UiState<>(State.IDLE, null, null); }
        public static <T> UiState<T> loading() { return new UiState<>(State.LOADING, null, null); }
        public static <T> UiState<T> success(T data) { return new UiState<>(State.SUCCESS, data, null); }
        public static <T> UiState<T> error(String message) { return new UiState<>(State.ERROR, null, message); }
        public static <T> UiState<T> empty() { return new UiState<>(State.EMPTY, null, null); }
    }
}
