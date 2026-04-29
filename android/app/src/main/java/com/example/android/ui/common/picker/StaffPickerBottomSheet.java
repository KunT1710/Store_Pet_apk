package com.example.android.ui.common.picker;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.R;
import com.example.android.base.BaseBottomSheetDialogFragment;
import com.example.android.data.model.user.Staff;
import com.example.android.databinding.BottomSheetStaffPickerBinding;
import com.example.android.ui.common.adapters.StaffCheckboxAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Bottom sheet for selecting staff members
 * Supports single selection mode
 */
public class StaffPickerBottomSheet extends BaseBottomSheetDialogFragment {

    private BottomSheetStaffPickerBinding binding;
    private StaffPickerViewModel viewModel;
    private StaffCheckboxAdapter adapter;

    private final List<Staff> selectedStaff = new ArrayList<>();
    private OnStaffSelectedListener listener;

    public interface OnStaffSelectedListener {
        void onStaffSelected(Staff staff);
        void onDismiss();
    }

    public static StaffPickerBottomSheet newInstance() {
        return new StaffPickerBottomSheet();
    }

    public void setOnStaffSelectedListener(OnStaffSelectedListener listener) {
        this.listener = listener;
    }

    @Override
    protected int getLayoutResourceId() {
        return R.layout.bottom_sheet_staff_picker;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        // Khởi tạo binding và viewModel trước khi gọi super để tránh crash khi setupViews/setupListeners chạy
        binding = BottomSheetStaffPickerBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(StaffPickerViewModel.class);
        
        super.onViewCreated(view, savedInstanceState);
        
        setupRecyclerView();
        observeData();
        viewModel.loadStaff();
    }

    @Override
    protected void setupViews() {
        // Title
        binding.tvTitle.setText(R.string.select_staff);
        
        // Search hint
        binding.etSearch.setHint(R.string.search_staff);
    }

    private void setupRecyclerView() {
        adapter = new StaffCheckboxAdapter(selectedStaff);
        adapter.setOnStaffCheckedChangeListener((staff, isChecked) -> {
            selectedStaff.clear();
            if (isChecked) {
                selectedStaff.add(staff);
            }
            updateConfirmButton();
        });
        adapter.setSingleSelection(true);

        binding.rvStaff.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvStaff.setAdapter(adapter);
    }

    @Override
    protected void setupListeners() {
        // Close button
        binding.btnClose.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDismiss();
            }
            dismiss();
        });

        // Confirm button
        binding.btnConfirm.setOnClickListener(v -> {
            if (listener != null && !selectedStaff.isEmpty()) {
                listener.onStaffSelected(selectedStaff.get(0));
            }
            dismiss();
        });

        // Search filter
        binding.etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.filterStaff(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void observeData() {
        viewModel.getStaffListState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;
            
            switch (state.state) {
                case LOADING:
                    binding.progressBar.setVisibility(View.VISIBLE);
                    binding.rvStaff.setVisibility(View.GONE);
                    binding.layoutEmpty.setVisibility(View.GONE);
                    break;

                case SUCCESS:
                    binding.progressBar.setVisibility(View.GONE);
                    if (state.data != null && !state.data.isEmpty()) {
                        binding.rvStaff.setVisibility(View.VISIBLE);
                        binding.layoutEmpty.setVisibility(View.GONE);
                        adapter.submitList(state.data);
                    } else {
                        binding.rvStaff.setVisibility(View.GONE);
                        binding.layoutEmpty.setVisibility(View.VISIBLE);
                    }
                    break;

                case ERROR:
                    binding.progressBar.setVisibility(View.GONE);
                    binding.rvStaff.setVisibility(View.GONE);
                    binding.layoutEmpty.setVisibility(View.VISIBLE);
                    binding.tvEmpty.setText(state.message != null ? state.message : getString(R.string.error_loading));
                    break;
            }
        });

        viewModel.getFilteredStaff().observe(getViewLifecycleOwner(), staffList -> {
            if (staffList != null && !staffList.isEmpty()) {
                adapter.submitList(staffList);
                binding.rvStaff.setVisibility(View.VISIBLE);
                binding.layoutEmpty.setVisibility(View.GONE);
            } else {
                binding.rvStaff.setVisibility(View.GONE);
                binding.layoutEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    private void updateConfirmButton() {
        binding.btnConfirm.setEnabled(!selectedStaff.isEmpty());
        binding.btnConfirm.setText(selectedStaff.isEmpty() ? 
                R.string.select_staff : R.string.confirm);
    }

    @Override
    protected void onBottomSheetStateChanged(int state) {
        // Handle state changes if needed
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // ============ ViewModel ============

    public static class StaffPickerViewModel extends androidx.lifecycle.ViewModel {

        private final MutableLiveData<UiState<List<Staff>>> staffListState = new MutableLiveData<>(UiState.idle());
        private final MutableLiveData<List<Staff>> filteredStaff = new MutableLiveData<>(new ArrayList<>());
        private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

        private List<Staff> allStaff = new ArrayList<>();
        private String currentFilter = "";

        public LiveData<UiState<List<Staff>>> getStaffListState() {
            return staffListState;
        }

        public LiveData<List<Staff>> getFilteredStaff() {
            return filteredStaff;
        }

        public LiveData<String> getErrorMessage() {
            return errorMessage;
        }

        public void loadStaff() {
            staffListState.setValue(UiState.loading());

            try {
                com.example.android.data.repository.UserRepository repo = 
                        com.example.android.data.repository.UserRepository.getInstance();
                repo.getStaff(new com.example.android.data.repository.UserRepository.StaffListCallback() {
                    @Override
                    public void onSuccess(List<Staff> staff) {
                        allStaff = staff;
                        staffListState.postValue(UiState.success(staff));
                        applyFilter(currentFilter);
                    }

                    @Override
                    public void onError(String message) {
                        staffListState.postValue(UiState.error(message));
                        errorMessage.postValue(message);
                    }
                });
            } catch (Exception e) {
                staffListState.setValue(UiState.error(e.getMessage()));
                errorMessage.setValue(e.getMessage());
            }
        }

        public void filterStaff(String query) {
            currentFilter = query != null ? query.toLowerCase() : "";
            applyFilter(currentFilter);
        }

        private void applyFilter(String query) {
            if (query == null || query.isEmpty()) {
                filteredStaff.setValue(allStaff);
            } else {
                List<Staff> filtered = new ArrayList<>();
                for (Staff staff : allStaff) {
                    if (staff.getDisplayName().toLowerCase().contains(query) ||
                        staff.getPositionDisplayName().toLowerCase().contains(query)) {
                        filtered.add(staff);
                    }
                }
                filteredStaff.setValue(filtered);
            }
        }

        public void refresh() {
            loadStaff();
        }

        // ============ UiState ============

        public static class UiState<T> {
            public final State state;
            public final T data;
            public final String message;

            public enum State {
                LOADING, SUCCESS, ERROR, EMPTY, IDLE
            }

            private UiState(State state, T data, String message) {
                this.state = state;
                this.data = data;
                this.message = message;
            }

            public static <T> UiState<T> loading() {
                return new UiState<>(State.LOADING, null, null);
            }

            public static <T> UiState<T> success(T data) {
                return new UiState<>(State.SUCCESS, data, null);
            }

            public static <T> UiState<T> error(String message) {
                return new UiState<>(State.ERROR, null, message);
            }

            public static <T> UiState<T> idle() {
                return new UiState<>(State.IDLE, null, null);
            }
        }
    }
}
