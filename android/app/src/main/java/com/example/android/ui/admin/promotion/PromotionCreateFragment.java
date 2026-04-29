package com.example.android.ui.admin.promotion;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.android.R;
import com.example.android.data.model.promotion.Promotion;
import com.example.android.data.repository.PromotionRepository;
import com.example.android.databinding.FragmentPromotionCreateBinding;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class PromotionCreateFragment extends Fragment {

    private FragmentPromotionCreateBinding binding;
    private PromotionRepository repository;
    private String promotionId = null;
    private Promotion promotion;
    private Calendar startDate = Calendar.getInstance();
    private Calendar endDate = Calendar.getInstance();

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPromotionCreateBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = PromotionRepository.getInstance();

        // Check if editing existing promotion
        if (getArguments() != null) {
            promotionId = getArguments().getString("promotionId");
        }

        setupViews();
        setupListeners();

        if (promotionId != null) {
            binding.tvTitle.setText("Sửa khuyến mãi");
            loadPromotion(promotionId);
        } else {
            binding.tvTitle.setText("Tạo khuyến mãi");
            // Set default date (today for start, +30 days for end)
            endDate.add(Calendar.DAY_OF_MONTH, 30);
            updateDateFields();
        }
    }

    private void setupViews() {
        // Discount type chip group listener
        binding.chipGroupDiscountType.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chipPercent)) {
                binding.tilDiscountValue.setSuffixText("%");
                binding.tilMaxDiscount.setVisibility(View.VISIBLE);
            } else {
                binding.tilDiscountValue.setSuffixText("đ");
                binding.tilMaxDiscount.setVisibility(View.GONE);
            }
        });
    }

    private void setupListeners() {
        binding.toolbar.setNavigationOnClickListener(v ->
                Navigation.findNavController(v).navigateUp());

        // Start date picker
        binding.etStartDate.setOnClickListener(v -> showDatePicker(startDate, selectedDate -> {
            startDate = selectedDate;
            binding.etStartDate.setText(dateFormat.format(startDate.getTime()));
        }));

        // End date picker
        binding.etEndDate.setOnClickListener(v -> showDatePicker(endDate, selectedDate -> {
            endDate = selectedDate;
            binding.etEndDate.setText(dateFormat.format(endDate.getTime()));
        }));

        // Save button
        binding.btnSave.setOnClickListener(v -> savePromotion());
    }

    private void showDatePicker(Calendar initialDate, OnDateSelectedListener listener) {
        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth);
                    listener.onDateSelected(selected);
                },
                initialDate.get(Calendar.YEAR),
                initialDate.get(Calendar.MONTH),
                initialDate.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void loadPromotion(String id) {
        repository.getPromotionById(id, new PromotionRepository.PromotionCallback() {
            @Override
            public void onSuccess(Promotion data) {
                promotion = data;
                populateFields(data);
            }

            @Override
            public void onError(String message) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateFields(Promotion promotion) {
        binding.etName.setText(promotion.getName());
        binding.etDescription.setText(promotion.getDescription());
        binding.etDiscountValue.setText(String.valueOf((int) promotion.getDiscountValue()));
        binding.etMaxDiscount.setText(promotion.getMaxDiscountAmount() != null ? 
                String.valueOf(promotion.getMaxDiscountAmount().intValue()) : "");
        binding.etMinOrder.setText(promotion.getMinOrderValue() != null ? 
                String.valueOf(promotion.getMinOrderValue().intValue()) : "");
        binding.etUsageLimit.setText(String.valueOf(promotion.getUsageLimit()));
        binding.switchActive.setChecked(promotion.isActive());

        if (promotion.isPercentage()) {
            binding.chipPercent.setChecked(true);
        } else {
            binding.chipFixed.setChecked(true);
        }

        // Parse dates
        try {
            SimpleDateFormat apiFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            startDate.setTime(apiFormat.parse(promotion.getStartDate()));
            endDate.setTime(apiFormat.parse(promotion.getEndDate()));
            updateDateFields();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateDateFields() {
        binding.etStartDate.setText(dateFormat.format(startDate.getTime()));
        binding.etEndDate.setText(dateFormat.format(endDate.getTime()));
    }

    private void savePromotion() {
        // Validate
        String name = binding.etName.getText().toString().trim();
        if (name.isEmpty()) {
            binding.tilName.setError("Vui lòng nhập tên khuyến mãi");
            return;
        }

        String discountValueStr = binding.etDiscountValue.getText().toString().trim();
        if (discountValueStr.isEmpty()) {
            binding.tilDiscountValue.setError("Vui lòng nhập giá trị giảm");
            return;
        }

        // Build promotion object
        Promotion promotionData = new Promotion();
        if (promotionId != null) {
            promotionData.setId(promotionId);
        }

        promotionData.setName(name);
        promotionData.setDescription(binding.etDescription.getText().toString().trim());
        promotionData.setDiscountValue(Double.parseDouble(discountValueStr));
        promotionData.setDiscountType(binding.chipPercent.isChecked() ? "percentage" : "fixed");

        String maxDiscount = binding.etMaxDiscount.getText().toString().trim();
        if (!maxDiscount.isEmpty()) {
            promotionData.setMaxDiscountAmount(Double.parseDouble(maxDiscount));
        }

        String minOrder = binding.etMinOrder.getText().toString().trim();
        if (!minOrder.isEmpty()) {
            promotionData.setMinOrderValue(Double.parseDouble(minOrder));
        }

        String usageLimit = binding.etUsageLimit.getText().toString().trim();
        if (!usageLimit.isEmpty()) {
            promotionData.setUsageLimit(Integer.parseInt(usageLimit));
        }

        SimpleDateFormat apiFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        promotionData.setStartDate(apiFormat.format(startDate.getTime()));
        promotionData.setEndDate(apiFormat.format(endDate.getTime()));
        promotionData.setActive(binding.switchActive.isChecked());

        // Save
        binding.btnSave.setEnabled(false);
        binding.btnSave.setText("Đang lưu...");

        PromotionRepository.PromotionCallback callback = new PromotionRepository.PromotionCallback() {
            @Override
            public void onSuccess(Promotion data) {
                binding.btnSave.setEnabled(true);
                binding.btnSave.setText("Lưu khuyến mãi");
                Toast.makeText(requireContext(), 
                        promotionId != null ? "Cập nhật thành công!" : "Tạo thành công!", 
                        Toast.LENGTH_SHORT).show();
                Navigation.findNavController(requireView()).navigateUp();
            }

            @Override
            public void onError(String message) {
                binding.btnSave.setEnabled(true);
                binding.btnSave.setText("Lưu khuyến mãi");
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        };

        if (promotionId != null) {
            repository.updatePromotion(promotionId, promotionData, callback);
        } else {
            repository.createPromotion(promotionData, callback);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    interface OnDateSelectedListener {
        void onDateSelected(Calendar date);
    }
}
