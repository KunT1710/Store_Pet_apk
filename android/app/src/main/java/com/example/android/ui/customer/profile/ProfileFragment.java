package com.example.android.ui.customer.profile;

import android.os.Bundle;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.android.R;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.user.User;
import com.example.android.databinding.FragmentProfileBinding;
import com.example.android.ui.auth.AuthActivity;
import com.example.android.ui.customer.pet.list.PetListFragment;
import com.example.android.ui.customer.pet.order.list.OrderListFragment;
import com.example.android.ui.customer.pet.appointment.list.AppointmentListFragment;

/**
 * Profile Fragment - Customer app
 */
public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private ProfileViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        setupListeners();
        observeData();

        viewModel.loadProfile();
    }

    private void setupListeners() {
        // Edit profile
        binding.btnEditProfile.setOnClickListener(v -> navigateToEditProfile());

        // Menu items
        binding.menuMyPets.setOnClickListener(v -> navigateToPets());
        binding.menuAppointments.setOnClickListener(v -> navigateToAppointments());
        binding.menuOrders.setOnClickListener(v -> navigateToOrders());
        binding.menuSettings.setOnClickListener(v -> navigateToChangePassword());

        // Logout
        binding.btnLogout.setOnClickListener(v -> showLogoutConfirmation());
        
        // Guest buttons
        binding.btnLogin.setOnClickListener(v -> navigateToLogin());
        binding.btnRegister.setOnClickListener(v -> {
            // Navigate to register (via AuthActivity)
            navigateToLogin();
        });
    }

    private void observeData() {
        viewModel.getProfileState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            if (state.isLoading()) {
                // Show loading if needed
            } else if (state.isSuccess()) {
                User user = state.getDataOrNull();
                if (user != null) {
                    binding.loggedInView.setVisibility(View.VISIBLE);
                    binding.guestView.setVisibility(View.GONE);
                    displayUserInfo(user);
                } else {
                    binding.loggedInView.setVisibility(View.GONE);
                    binding.guestView.setVisibility(View.VISIBLE);
                }
            } else if (state.isError()) {
                binding.loggedInView.setVisibility(View.GONE);
                binding.guestView.setVisibility(View.VISIBLE);
            }
        });
    }

    private void displayUserInfo(User user) {
        // Avatar
        if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
            Glide.with(this)
                .load(user.getAvatar())
                .placeholder(R.drawable.ic_profile)
                .circleCrop()
                .into(binding.ivAvatar);
        } else {
            binding.ivAvatar.setImageResource(R.drawable.ic_profile);
        }

        // Name
        String displayName = user.getFullName();
        binding.tvUserName.setText(displayName != null && !displayName.isEmpty() ? 
            displayName : getString(R.string.guest));

        // Email
        binding.tvUserEmail.setText(user.getEmail());
    }

    // Navigation methods
    private void navigateToPets() {
        if (getActivity() instanceof NavigationHost) {
            ((NavigationHost) getActivity()).navigateTo(new PetListFragment());
        }
    }

    private void navigateToAppointments() {
        if (getActivity() instanceof NavigationHost) {
            ((NavigationHost) getActivity()).navigateTo(new AppointmentListFragment());
        }
    }

    private void navigateToOrders() {
        if (getActivity() instanceof NavigationHost) {
            ((NavigationHost) getActivity()).navigateTo(new OrderListFragment());
        }
    }

    private void navigateToEditProfile() {
        if (getActivity() instanceof NavigationHost) {
            ((NavigationHost) getActivity()).navigateTo(new EditProfileFragment());
        }
    }

    private void navigateToChangePassword() {
        if (getActivity() instanceof NavigationHost) {
            ((NavigationHost) getActivity()).navigateTo(new ChangePasswordFragment());
        }
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(requireContext())
            .setTitle(R.string.logout)
            .setMessage(R.string.logout_confirmation)
            .setPositiveButton(R.string.logout, (dialog, which) -> {
                viewModel.logout();
                navigateToLogin();
            })
            .setNegativeButton(R.string.cancel, null)
            .show();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(requireContext(), AuthActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        if (getActivity() != null) {
            getActivity().finish();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        viewModel.refresh();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // Navigation host interface
    public interface NavigationHost {
        void navigateTo(Fragment fragment);
        void navigateToWithArgs(Fragment fragment, Bundle args);
    }
}
