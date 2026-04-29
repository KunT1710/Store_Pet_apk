package com.example.android.ui.customer.pet.appointment.detail;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.android.R;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.appointment.Appointment;
import com.example.android.data.model.appointment.AppointmentServiceItem;
import com.example.android.databinding.FragmentAppointmentDetailBinding;
import com.example.android.databinding.ItemServiceHorizontalBinding;
import com.example.android.ui.customer.pet.appointment.create.AppointmentCreateFragment;
import com.example.android.ui.customer.pet.review.ReviewCreateFragment;

import java.util.List;

/**
 * Appointment Detail Fragment - Customer app
 */
public class AppointmentDetailFragment extends Fragment {

    private FragmentAppointmentDetailBinding binding;
    private AppointmentDetailViewModel viewModel;
    private AppointmentServiceAdapter serviceAdapter;
    private String appointmentId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAppointmentDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            appointmentId = getArguments().getString("appointmentId");
        }

        if (appointmentId == null) {
            showError(getString(R.string.error_appointment_not_found));
            return;
        }

        viewModel = new ViewModelProvider(this).get(AppointmentDetailViewModel.class);

        setupUI();
        setupRecyclerView();
        setupListeners();
        observeData();

        viewModel.loadAppointment(appointmentId);
    }

    private void setupUI() {
        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.refresh());
    }

    private void setupRecyclerView() {
        serviceAdapter = new AppointmentServiceAdapter();
        binding.rvServices.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvServices.setAdapter(serviceAdapter);
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> {
            requireActivity().onBackPressed();
        });

        binding.btnCancel.setOnClickListener(v -> showCancelConfirmation());

        binding.btnReview.setOnClickListener(v -> navigateToReview());

        binding.btnBookAgain.setOnClickListener(v -> navigateToBookAgain());
    }

    private void observeData() {
        viewModel.getAppointmentState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;
            
            if (state.isLoading()) {
                showLoading(true);
            } else if (state.isSuccess()) {
                showLoading(false);
                binding.swipeRefresh.setRefreshing(false);
                Appointment appointment = state.getDataOrNull();
                if (appointment != null) {
                    displayAppointment(appointment);
                }
            } else if (state.isError()) {
                showLoading(false);
                binding.swipeRefresh.setRefreshing(false);
                showError(state.getMessageOrNull());
            }
        });

        viewModel.getCancelResult().observe(getViewLifecycleOwner(), result -> {
            if (result != null && result) {
                Toast.makeText(requireContext(), 
                    R.string.appointment_cancelled, Toast.LENGTH_SHORT).show();
                viewModel.refresh();
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });
    }

    private void displayAppointment(Appointment appointment) {
        binding.contentLayout.setVisibility(View.VISIBLE);
        binding.tvError.setVisibility(View.GONE);

        // Status badge
        binding.tvStatus.setText(appointment.getStatusDisplayName());
        binding.tvStatus.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(appointment.getStatusColor()));

        // Date and time
        binding.tvDate.setText(appointment.getAppointmentDate());
        binding.tvTime.setText(appointment.getAppointmentTime());

        // Pet info
        if (appointment.getPet() != null) {
            binding.cardPet.setVisibility(View.VISIBLE);
            binding.tvPetName.setText(appointment.getPet().getDisplayName());
            binding.tvPetBreed.setText(appointment.getPet().getFullBreedName());

            if (appointment.getPet().hasImage()) {
                Glide.with(this)
                    .load(appointment.getPet().getImage())
                    .placeholder(R.drawable.ic_image_placeholder)
                    .circleCrop()
                    .into(binding.ivPet);
            }
        } else {
            binding.cardPet.setVisibility(View.GONE);
        }

        // Staff info
        if (appointment.hasStaff()) {
            binding.cardStaff.setVisibility(View.VISIBLE);
            binding.tvStaffName.setText(appointment.getStaffName());
        } else {
            binding.cardStaff.setVisibility(View.GONE);
        }

        // Services
        List<AppointmentServiceItem> services = appointment.getServices();
        if (services != null && !services.isEmpty()) {
            binding.cardServices.setVisibility(View.VISIBLE);
            serviceAdapter.submitList(services);
            binding.tvTotalPrice.setText(
                com.example.android.core.utils.CurrencyFormatter.format(appointment.getTotalPrice()));
        } else {
            binding.cardServices.setVisibility(View.GONE);
        }

        // Notes
        if (appointment.getNotes() != null && !appointment.getNotes().isEmpty()) {
            binding.cardNotes.setVisibility(View.VISIBLE);
            binding.tvNotes.setText(appointment.getNotes());
        } else {
            binding.cardNotes.setVisibility(View.GONE);
        }

        // Action buttons
        binding.btnCancel.setVisibility(viewModel.canCancel() ? View.VISIBLE : View.GONE);
        binding.btnReview.setVisibility(viewModel.canReview() ? View.VISIBLE : View.GONE);
        binding.btnBookAgain.setVisibility(viewModel.canBookAgain() ? View.VISIBLE : View.GONE);
    }

    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show) {
            binding.contentLayout.setVisibility(View.GONE);
        }
    }

    private void showError(String message) {
        binding.contentLayout.setVisibility(View.GONE);
        binding.tvError.setVisibility(View.VISIBLE);
        binding.tvError.setText(message != null ? message : getString(R.string.error_loading));
    }

    private void showCancelConfirmation() {
        EditText etReason = new EditText(requireContext());
        etReason.setHint(R.string.reason_cancel_hint);
        int padding = getResources().getDimensionPixelSize(R.dimen.space_16);
        etReason.setPadding(padding, padding, padding, padding);
        
        new AlertDialog.Builder(requireContext())
            .setTitle(R.string.cancel_appointment)
            .setMessage(R.string.cancel_appointment_confirmation)
            .setView(etReason)
            .setPositiveButton(R.string.yes, (dialog, which) -> {
                String reason = etReason.getText().toString().trim();
                viewModel.cancelAppointment(appointmentId, reason);
            })
            .setNegativeButton(R.string.no, null)
            .show();
    }

    private void navigateToReview() {
        if (getActivity() instanceof NavigationHost) {
            Bundle args = new Bundle();
            args.putString("appointmentId", appointmentId);
            ((NavigationHost) getActivity()).navigateToWithArgs(new ReviewCreateFragment(), args);
        }
    }

    private void navigateToBookAgain() {
        if (getActivity() instanceof NavigationHost) {
            Bundle args = new Bundle();
            Appointment appointment = viewModel.getAppointmentState().getValue() != null ? 
                viewModel.getAppointmentState().getValue().getDataOrNull() : null;
            args.putString("petId", appointment != null ? appointment.getPetId() : null);
            ((NavigationHost) getActivity()).navigateToWithArgs(new AppointmentCreateFragment(), args);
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

    public interface NavigationHost {
        void navigateTo(Fragment fragment);
        void navigateToWithArgs(Fragment fragment, Bundle args);
    }

    private static class AppointmentServiceAdapter extends androidx.recyclerview.widget.ListAdapter<AppointmentServiceItem, 
            AppointmentServiceAdapter.ViewHolder> {

        AppointmentServiceAdapter() {
            super(new androidx.recyclerview.widget.DiffUtil.ItemCallback<AppointmentServiceItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull AppointmentServiceItem oldItem, @NonNull AppointmentServiceItem newItem) {
                    return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull AppointmentServiceItem oldItem, @NonNull AppointmentServiceItem newItem) {
                    return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
                }
            });
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemServiceHorizontalBinding binding = ItemServiceHorizontalBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            holder.bind(getItem(position));
        }

        static class ViewHolder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
            private final ItemServiceHorizontalBinding binding;

            ViewHolder(ItemServiceHorizontalBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }

            void bind(AppointmentServiceItem item) {
                if (item.getService() != null) {
                    binding.tvServiceName.setText(item.getService().getName());
                    binding.tvServicePrice.setText(com.example.android.core.utils.CurrencyFormatter.format(item.getPrice()));
                    
                    // Note: Service model currently doesn't have an image field. 
                    // Using placeholder for now.
                    Glide.with(itemView.getContext())
                        .load(R.drawable.ic_service)
                        .centerCrop()
                        .into(binding.ivServiceImage);
                } else {
                    binding.tvServiceName.setText(R.string.unknown_service);
                    binding.tvServicePrice.setText(com.example.android.core.utils.CurrencyFormatter.format(item.getPrice()));
                }
            }
        }
    }
}
