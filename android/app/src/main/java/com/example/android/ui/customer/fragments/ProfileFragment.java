package com.example.android.ui.customer.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.android.databinding.FragmentProfileBinding;
import com.example.android.ui.customer.MainActivity;
import com.example.android.core.session.SessionManager;

/**
 * Fragment hồ sơ cá nhân của khách hàng
 */
public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sessionManager = SessionManager.getInstance();

        setupViews();
        setupListeners();
    }

    private void setupViews() {
        if (sessionManager.isLoggedIn()) {
            showLoggedInView();
        } else {
            showGuestView();
        }
    }

    private void showLoggedInView() {
        binding.guestView.setVisibility(View.GONE);
        binding.loggedInView.setVisibility(View.VISIBLE);

        binding.tvUserName.setText(sessionManager.getUserDisplayName());
        // Hiển thị email hoặc các thông tin khác nếu cần
    }

    private void showGuestView() {
        binding.guestView.setVisibility(View.VISIBLE);
        binding.loggedInView.setVisibility(View.GONE);
    }

    private void setupListeners() {
        if (sessionManager.isLoggedIn()) {
            // Đăng xuất
            binding.btnLogout.setOnClickListener(v -> {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Đăng xuất")
                        .setMessage("Bạn có chắc muốn đăng xuất?")
                        .setPositiveButton("Đăng xuất", (dialog, which) -> {
                            if (getActivity() instanceof MainActivity) {
                                ((MainActivity) getActivity()).onLogout();
                            }
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            });
            
            // Edit profile
            binding.btnEditProfile.setOnClickListener(v -> {
                // Điều hướng đến màn hình chỉnh sửa profile
            });
        } else {
            // Nút đăng nhập/đăng ký cho khách (Guest)
            binding.btnLogin.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).showLoginScreen();
                }
            });

            binding.btnRegister.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).showRegisterScreen();
                }
            });
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
