package com.example.android.ui.customer.profile;

import android.os.Bundle;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.android.R;
import com.example.android.core.ui.UiState;
import com.example.android.databinding.FragmentChangePasswordBinding;

/**
 * Change Password Fragment - Customer app
 */
public class ChangePasswordFragment extends Fragment {

    private FragmentChangePasswordBinding binding;
    private ChangePasswordViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentChangePasswordBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(ChangePasswordViewModel.class);

        setupToolbar();
        setupListeners();
        observeData();
    }

    private void setupToolbar() {
        binding.toolbar.tvTitle.setText(R.string.change_password);
        binding.toolbar.ivBack.setOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
    }

    private void setupListeners() {
        binding.btnSave.setOnClickListener(v -> changePassword());
    }

    private void changePassword() {
        String currentPassword = binding.etCurrentPassword.getText().toString().trim();
        String newPassword = binding.etNewPassword.getText().toString().trim();
        String confirmPassword = binding.etConfirmPassword.getText().toString().trim();

        // Validation
        if (currentPassword.isEmpty()) {
            binding.tilCurrentPassword.setError(getString(R.string.error_current_password_required));
            return;
        }
        binding.tilCurrentPassword.setError(null);

        if (newPassword.isEmpty()) {
            binding.tilNewPassword.setError(getString(R.string.error_new_password_required));
            return;
        }
        if (newPassword.length() < 6) {
            binding.tilNewPassword.setError(getString(R.string.error_password_too_short));
            return;
        }
        binding.tilNewPassword.setError(null);

        if (!newPassword.equals(confirmPassword)) {
            binding.tilConfirmPassword.setError(getString(R.string.error_password_mismatch));
            return;
        }
        binding.tilConfirmPassword.setError(null);

        viewModel.changePassword(currentPassword, newPassword);
    }

    private void observeData() {
        viewModel.getResult().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            showLoading(state.isLoading());

            if (state.isSuccess()) {
                Toast.makeText(requireContext(), 
                    R.string.password_changed, Toast.LENGTH_SHORT).show();
                requireActivity().getOnBackPressedDispatcher().onBackPressed();
            } else if (state.isError()) {
                Toast.makeText(requireContext(), 
                    state.getMessageOrNull(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLoading(boolean show) {
        binding.btnSave.setEnabled(!show);
        binding.layoutLoading.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
