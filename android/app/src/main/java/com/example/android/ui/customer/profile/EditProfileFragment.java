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

import com.bumptech.glide.Glide;
import com.example.android.R;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.user.User;
import com.example.android.databinding.FragmentEditProfileBinding;

/**
 * Edit Profile Fragment - Customer app
 */
public class EditProfileFragment extends Fragment {

    private FragmentEditProfileBinding binding;
    private EditProfileViewModel viewModel;
    private String selectedAvatarUrl;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEditProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(EditProfileViewModel.class);

        setupToolbar();
        setupListeners();
        observeData();

        viewModel.loadProfile();
    }

    private void setupToolbar() {
        if (binding.toolbar != null) {
            binding.toolbar.tvTitle.setText(R.string.edit_profile);
            binding.toolbar.ivBack.setOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
        }
    }

    private void setupListeners() {
        // Avatar change
        if (binding.fabChangeAvatar != null) {
            binding.fabChangeAvatar.setOnClickListener(v -> showImagePicker());
        }

        // Save button
        binding.btnSave.setOnClickListener(v -> saveProfile());
    }

    private void showImagePicker() {
        // TODO: Show image picker
        android.widget.Toast.makeText(requireContext(), 
            R.string.change_avatar, android.widget.Toast.LENGTH_SHORT).show();
    }

    private void saveProfile() {
        String name = binding.etName.getText().toString().trim();
        String phone = binding.etPhone.getText().toString().trim();
        String address = binding.etAddress.getText().toString().trim();

        // Validation
        if (name.isEmpty()) {
            binding.tilName.setError(getString(R.string.error_name_required));
            return;
        }
        binding.tilName.setError(null);

        viewModel.updateProfile(name, phone, address);
    }

    private void observeData() {
        viewModel.getProfileState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            showLoading(state.isLoading());

            if (state.isSuccess()) {
                User user = state.getDataOrNull();
                if (user != null) {
                    displayProfile(user);
                }
            } else if (state.isError()) {
                Toast.makeText(requireContext(), state.getMessageOrNull(), Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getUpdateState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            showLoading(state.isLoading());

            if (state.isSuccess()) {
                Toast.makeText(requireContext(), 
                    R.string.profile_updated, Toast.LENGTH_SHORT).show();
                requireActivity().getOnBackPressedDispatcher().onBackPressed();
            } else if (state.isError()) {
                Toast.makeText(requireContext(), 
                    state.getMessageOrNull(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayProfile(User user) {
        binding.etName.setText(user.getFullName());
        binding.etEmail.setText(user.getEmail());
        binding.etEmail.setEnabled(false);

        if (user.getPhone() != null) {
            binding.etPhone.setText(user.getPhone());
        }

        if (user.getAddress() != null) {
            binding.etAddress.setText(user.getAddress());
        }

        // Avatar
        if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
            Glide.with(this)
                .load(user.getAvatar())
                .placeholder(R.drawable.ic_person)
                .circleCrop()
                .into(binding.ivAvatar);
        } else {
            binding.ivAvatar.setImageResource(R.drawable.ic_person);
        }
        
        if (binding.tvName != null) {
            binding.tvName.setText(user.getFullName());
        }
        if (binding.tvEmail != null) {
            binding.tvEmail.setText(user.getEmail());
        }
    }

    private void showLoading(boolean show) {
        if (binding.layoutLoading != null) {
            binding.layoutLoading.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
