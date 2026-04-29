package com.example.android.ui.auth.register;

import android.content.Intent;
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
import com.example.android.core.network.ApiService;
import com.example.android.core.network.RetrofitClient;
import com.example.android.core.session.SessionManager;
import com.example.android.data.model.ApiResponse;
import com.example.android.data.model.user.User;
import com.example.android.databinding.FragmentRegisterBinding;
import com.example.android.ui.customer.MainActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterFragment extends Fragment {

    private FragmentRegisterBinding binding;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sessionManager = SessionManager.getInstance();

        setupListeners();
    }

    private void setupListeners() {
        // Back button
        binding.btnBack.setOnClickListener(v -> {
            Navigation.findNavController(v).navigateUp();
        });

        // Register button
        binding.btnRegister.setOnClickListener(v -> performRegister());

        // Login link
        binding.tvLogin.setOnClickListener(v -> {
            Navigation.findNavController(v).navigateUp();
        });

        // Terms checkbox
        binding.cbTerms.setOnCheckedChangeListener((buttonView, isChecked) -> {
            binding.btnRegister.setEnabled(isChecked);
        });
    }

    private void performRegister() {
        String name = binding.etName.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String phone = binding.etPhone.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirmPassword = binding.etConfirmPassword.getText().toString().trim();

        // Validation
        if (name.isEmpty()) {
            binding.tilName.setError(getString(R.string.error_name_required));
            return;
        }
        binding.tilName.setError(null);

        if (email.isEmpty()) {
            binding.tilEmail.setError(getString(R.string.error_email_required));
            return;
        }
        binding.tilEmail.setError(null);

        if (phone.isEmpty()) {
            binding.tilPhone.setError(getString(R.string.error_phone_required));
            return;
        }
        binding.tilPhone.setError(null);

        if (password.isEmpty()) {
            binding.tilPassword.setError(getString(R.string.error_password_required));
            return;
        }
        if (password.length() < 6) {
            binding.tilPassword.setError(getString(R.string.error_password_short));
            return;
        }
        binding.tilPassword.setError(null);

        if (!password.equals(confirmPassword)) {
            binding.tilConfirmPassword.setError(getString(R.string.error_password_mismatch));
            return;
        }
        binding.tilConfirmPassword.setError(null);

        if (!binding.cbTerms.isChecked()) {
            Toast.makeText(requireContext(), R.string.error_agree_terms, Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading
        setLoading(true);

        // Call API
        ApiService.RegisterRequest request = new ApiService.RegisterRequest();
        request.full_name = name;
        request.email = email;
        request.password = password;
        request.phone = phone;

        RetrofitClient.getInstance().getApiService().register(request).enqueue(new Callback<ApiResponse<ApiService.RegisterResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<ApiService.RegisterResponse>> call, Response<ApiResponse<ApiService.RegisterResponse>> response) {
                setLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<ApiService.RegisterResponse> apiResponse = response.body();

                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        // Auto login after register
                        String token = apiResponse.getData().token;
                        if (token != null) {
                            sessionManager.saveToken(token);
                        }

                        // Navigate to MainActivity
                        Intent intent = new Intent(requireContext(), MainActivity.class);
                        intent.putExtra("MODE", "LOGGED_IN");
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        requireActivity().finish();

                        Toast.makeText(requireContext(), R.string.register_success, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(requireContext(), apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(requireContext(), R.string.register_failed, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<ApiService.RegisterResponse>> call, Throwable t) {
                setLoading(false);
                Toast.makeText(requireContext(), getString(R.string.error_network, t.getMessage()), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setLoading(boolean isLoading) {
        binding.btnRegister.setEnabled(!isLoading);
        binding.btnRegister.setText(isLoading ? getString(R.string.loading) : getString(R.string.register));
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
