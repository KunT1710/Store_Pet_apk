package com.example.android.ui.common.picker;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.R;
import com.example.android.base.BaseBottomSheetDialogFragment;
import com.example.android.data.model.service.Service;
import com.example.android.databinding.BottomSheetServicePickerBinding;
import com.example.android.ui.common.adapters.ServiceCheckboxAdapter;

import java.util.ArrayList;
import java.util.List;

public class ServicePickerBottomSheet extends BaseBottomSheetDialogFragment {

    private BottomSheetServicePickerBinding binding;
    private ServiceCheckboxAdapter adapter;
    private final List<Service> selectedServices = new ArrayList<>();
    private OnServiceSelectedListener listener;

    public interface OnServiceSelectedListener {
        void onServicesSelected(List<Service> selectedServices);
    }

    public static ServicePickerBottomSheet newInstance() {
        return new ServicePickerBottomSheet();
    }

    public void setOnServiceSelectedListener(OnServiceSelectedListener listener) {
        this.listener = listener;
    }

    @Override
    protected int getLayoutResourceId() {
        return R.layout.bottom_sheet_service_picker;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = BottomSheetServicePickerBinding.bind(view);
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    protected void setupViews() {
        adapter = new ServiceCheckboxAdapter(selectedServices);
        binding.rvServices.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvServices.setAdapter(adapter);

        // Load sample services (replace with actual data)
        List<Service> services = getSampleServices();
        adapter.submitList(services);
        updateSelectedCount();
    }

    @Override
    protected void setupListeners() {
        binding.btnClose.setOnClickListener(v -> dismiss());

        binding.btnConfirm.setOnClickListener(v -> {
            if (listener != null) {
                listener.onServicesSelected(new ArrayList<>(selectedServices));
            }
            dismiss();
        });

        adapter.setOnServiceCheckedChangeListener((service, isChecked) -> {
            if (isChecked) {
                if (!selectedServices.contains(service)) {
                    selectedServices.add(service);
                }
            } else {
                selectedServices.remove(service);
            }
            updateSelectedCount();
        });
    }

    private void updateSelectedCount() {
        if (binding.tvSelectedCount != null) {
            binding.tvSelectedCount.setText(getString(R.string.selected_count, selectedServices.size()));
        }
    }

    private List<Service> getSampleServices() {
        return new ArrayList<>();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
