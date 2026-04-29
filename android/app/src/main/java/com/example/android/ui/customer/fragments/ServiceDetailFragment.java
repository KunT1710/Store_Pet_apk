package com.example.android.ui.customer.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.android.R;
import com.example.android.data.model.service.Service;
import com.example.android.data.repository.ServiceRepository;
import com.example.android.databinding.FragmentServiceDetailBinding;
import com.example.android.ui.customer.MainActivity;

public class ServiceDetailFragment extends Fragment {

    private FragmentServiceDetailBinding binding;
    private ServiceRepository repository;
    private Service service;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentServiceDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = ServiceRepository.getInstance();

        setupListeners();
        loadService();
    }

    private void setupListeners() {
        binding.toolbar.setNavigationOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });

        // Book now
        binding.btnBookNow.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                MainActivity activity = (MainActivity) getActivity();
                if (!activity.isLoggedIn()) {
                    activity.showLoginScreen();
                    return;
                }
                // Navigate to booking - Ở đây bạn có thể mở BookingFragment
                Toast.makeText(requireContext(), "Mở form đặt lịch cho: " + (service != null ? service.getName() : ""), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadService() {
        if (getArguments() != null) {
            String serviceId = getArguments().getString("serviceId");
            if (serviceId != null) {
                repository.getServiceById(serviceId, new ServiceRepository.ServiceCallback() {
                    @Override
                    public void onSuccess(Service data) {
                        service = data;
                        displayService(data);
                    }

                    @Override
                    public void onError(String message) {
                        if (isAdded()) {
                            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        }
    }

    private void displayService(Service service) {
        binding.tvServiceName.setText(service.getName());
        binding.tvCategory.setText(service.getCategoryName());
        binding.tvDescription.setText(service.getDescription());
        binding.tvBasePrice.setText(service.getFormattedPrice());
        binding.tvTotalPrice.setText(service.getFormattedPrice());
        binding.tvDuration.setText(service.getDurationDisplay());
        
        // Rating giả lập vì model chưa có
        binding.tvRatingAverage.setText("5.0");
        binding.tvRatingCount.setText("(0 đánh giá)");

        // Load image - Service model currently doesn't have an image field, using default
        Glide.with(this)
                .load(R.drawable.ic_service)
                .placeholder(R.drawable.ic_image_placeholder)
                .error(R.drawable.ic_image_placeholder)
                .into(binding.ivService);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
