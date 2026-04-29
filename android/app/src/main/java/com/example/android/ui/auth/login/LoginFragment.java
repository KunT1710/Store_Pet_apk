package com.example.android.ui.auth.login;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.android.R;
import com.example.android.core.constants.RoleConstants;
import com.example.android.core.session.SessionManager;
import com.example.android.core.network.NetworkResult;
import com.example.android.data.model.auth.LoginRequest;
import com.example.android.data.model.auth.LoginResponse;
import com.example.android.data.repository.AuthRepository;
import com.example.android.databinding.FragmentLoginBinding;
import com.example.android.navigation.AuthNavigator;
import com.example.android.ui.admin.AdminMainActivity;
import com.example.android.ui.customer.MainActivity;

/**
 * Login Fragment for user authentication
 */
public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;
    private SessionManager sessionManager;
    private AuthNavigator authNavigator;
    private AuthRepository authRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize
        SessionManager.init(requireContext());
        this.sessionManager = SessionManager.getInstance();
        this.authRepository = AuthRepository.getInstance();
        this.authNavigator = AuthNavigator.getInstance();
        authNavigator.init(requireContext(), getParentFragmentManager());

        setupListeners();
        checkIfAlreadyLoggedIn();
    }

    private void setupListeners() {
        // Login button
        binding.btnLogin.setOnClickListener(v -> performLogin());

        // Register link
        binding.tvRegister.setOnClickListener(v -> {
            if (authNavigator != null) {
                authNavigator.navigateToRegister();
            }
        });

        // Forgot password
        binding.tvForgotPassword.setOnClickListener(v -> {
            if (authNavigator != null) {
                authNavigator.navigateToForgotPassword();
            }
        });

        // Back button removed as it's not in the layout
    }

    private void checkIfAlreadyLoggedIn() {
        // If already logged in, navigate to appropriate screen
        if (sessionManager.isLoggedIn()) {
            navigateToMainScreen();
        }
    }

    private void performLogin() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        // Validation
        if (email.isEmpty()) {
            binding.tilEmail.setError(getString(R.string.error_email_required));
            return;
        }
        if (!isValidEmail(email)) {
            binding.tilEmail.setError(getString(R.string.error_email_invalid));
            return;
        }
        binding.tilEmail.setError(null);

        if (password.isEmpty()) {
            binding.tilPassword.setError(getString(R.string.error_password_required));
            return;
        }
        binding.tilPassword.setError(null);

        // Show loading
        setLoading(true);

        // Call API
        LoginRequest request = new LoginRequest(email, password);
        authRepository.login(email, password, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(com.example.android.data.model.user.User user, String token) {
                if (isAdded()) {
                    setLoading(false);
                    // Use setters as fields are private
                    LoginResponse response = new LoginResponse();
                    response.setToken(token);
                    response.setUser(user);
                    handleLoginSuccess(response);
                }
            }

            @Override
            public void onError(String message) {
                if (isAdded()) {
                    setLoading(false);
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void handleLoginSuccess(LoginResponse response) {
        // Save session
        sessionManager.onLoginSuccess(response.getToken(), response.getRefreshToken(), response.getUser());

        Toast.makeText(requireContext(), R.string.login_success, Toast.LENGTH_SHORT).show();

        // Navigate to main screen based on role
        navigateToMainScreen();
    }

    private void navigateToMainScreen() {
        Intent intent;
        String role = sessionManager.getCurrentRole();

        if (RoleConstants.isAdmin(role) || RoleConstants.isStaff(role)) {
            // Admin or Staff -> Go to Admin
            intent = new Intent(requireContext(), AdminMainActivity.class);
        } else {
            // Customer -> Go to MainActivity
            intent = new Intent(requireContext(), MainActivity.class);
            intent.putExtra("MODE", "LOGGED_IN");
        }

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }

    private void setLoading(boolean isLoading) {
        binding.btnLogin.setEnabled(!isLoading);
        binding.btnLogin.setText(isLoading ? getString(R.string.loading) : getString(R.string.login));
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);

        if (isLoading) {
            binding.btnLogin.setAlpha(0.7f);
        } else {
            binding.btnLogin.setAlpha(1.0f);
        }
    }

    private boolean isValidEmail(String email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
