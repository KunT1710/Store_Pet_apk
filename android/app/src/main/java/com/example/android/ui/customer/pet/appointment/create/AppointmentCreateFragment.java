package com.example.android.ui.customer.pet.appointment.create;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.R;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.pet.Pet;
import com.example.android.data.model.service.Service;
import com.example.android.databinding.FragmentAppointmentCreateBinding;
import com.example.android.ui.customer.pet.appointment.list.AppointmentListFragment;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Appointment Create Fragment - Customer app
 */
public class AppointmentCreateFragment extends Fragment {

    private FragmentAppointmentCreateBinding binding;
    private AppointmentCreateViewModel viewModel;
    private ServiceSelectAdapter serviceAdapter;
    private PetSelectAdapter petAdapter;
    private List<Pet> pets = new ArrayList<>();
    private List<Service> services = new ArrayList<>();
    private List<String> selectedServiceIds = new ArrayList<>();
    private String selectedPetId;
    private String selectedDate;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAppointmentCreateBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Get optional pet ID from arguments
        String petId = null;
        if (getArguments() != null) {
            petId = getArguments().getString("petId");
        }

        viewModel = new ViewModelProvider(this).get(AppointmentCreateViewModel.class);
        viewModel.init(petId);

        setupUI();
        setupRecyclerView();
        setupListeners();
        observeData();
    }

    private void setupUI() {
        // Nothing for swipe refresh
    }

    private void setupRecyclerView() {
        petAdapter = new PetSelectAdapter(new PetSelectAdapter.OnPetSelectListener() {
            @Override
            public void onPetSelected(Pet pet) {
                selectedPetId = pet.getId();
                viewModel.selectPet(pet.getId());
            }
        });
        binding.rvPets.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvPets.setAdapter(petAdapter);

        serviceAdapter = new ServiceSelectAdapter(new ServiceSelectAdapter.OnServiceSelectListener() {
            @Override
            public void onServiceSelected(Service service, boolean selected) {
                if (selected) {
                    selectedServiceIds.add(service.getId());
                } else {
                    selectedServiceIds.remove(service.getId());
                }
                viewModel.selectServices(new ArrayList<>(selectedServiceIds));
                updateTotalPrice();
            }
        });
        binding.rvServices.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvServices.setAdapter(serviceAdapter);
    }

    private void setupListeners() {
        binding.toolbar.setNavigationOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });

        // Date picker
        binding.cardDatePicker.setOnClickListener(v -> showDatePicker());

        // Time slots
        binding.chipGroupTime.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId != View.NO_ID) {
                com.google.android.material.chip.Chip chip = group.findViewById(checkedId);
                if (chip != null) {
                    String time = chip.getText().toString();
                    viewModel.selectTime(time);
                }
            }
        });

        // Create button
        binding.btnSubmit.setOnClickListener(v -> createAppointment());
    }

    private void observeData() {
        viewModel.getPetsState().observe(getViewLifecycleOwner(), state -> {
            if (state.isLoading()) {
                binding.progressBar.setVisibility(View.VISIBLE);
            } else if (state.isSuccess()) {
                binding.progressBar.setVisibility(View.GONE);
                pets = state.getDataOrNull();
                if (pets != null) {
                    displayPets(pets);
                }
            } else if (state.isError()) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), state.getMessageOrNull(), Toast.LENGTH_SHORT).show();
            } else if (state.isEmpty()) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), "Bạn chưa có thú cưng nào", Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getServicesState().observe(getViewLifecycleOwner(), state -> {
            if (state.isSuccess() && state.getDataOrNull() != null) {
                services = state.getDataOrNull();
                displayServices(services);
            }
        });

        viewModel.getTimeSlotsState().observe(getViewLifecycleOwner(), state -> {
            if (state.isSuccess() && state.getDataOrNull() != null) {
                displayTimeSlots(state.getDataOrNull());
            } else if (state.isEmpty()) {
                binding.chipGroupTime.removeAllViews();
                Toast.makeText(requireContext(), "Không có giờ trống cho ngày này", Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getCreateState().observe(getViewLifecycleOwner(), state -> {
            if (state.isLoading()) {
                setLoading(true);
            } else if (state.isSuccess()) {
                setLoading(false);
                Toast.makeText(requireContext(), R.string.appointment_created, Toast.LENGTH_SHORT).show();
                navigateToList();
            } else if (state.isError()) {
                setLoading(false);
                Toast.makeText(requireContext(), state.getMessageOrNull(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayPets(List<Pet> petList) {
        petAdapter.submitList(petList);

        // Auto-select pet if passed as argument
        if (viewModel.getSelectedPetId() != null) {
            for (int i = 0; i < petList.size(); i++) {
                if (petList.get(i).getId().equals(viewModel.getSelectedPetId())) {
                    petAdapter.setSelectedPosition(i);
                    break;
                }
            }
        }
    }

    private void displayServices(List<Service> serviceList) {
        serviceAdapter.submitList(serviceList);
    }

    private void displayTimeSlots(List<String> slots) {
        binding.chipGroupTime.removeAllViews();

        for (String time : slots) {
            com.google.android.material.chip.Chip chip = new com.google.android.material.chip.Chip(requireContext());
            chip.setText(time);
            chip.setCheckable(true);
            chip.setId(View.generateViewId());
            binding.chipGroupTime.addView(chip);
        }
    }

    private void updateTotalPrice() {
        double total = 0;
        List<String> serviceNames = new ArrayList<>();
        for (Service service : services) {
            if (selectedServiceIds.contains(service.getId())) {
                total += service.getBasePrice();
                serviceNames.add(service.getName());
            }
        }
        
        if (selectedServiceIds.isEmpty()) {
            binding.cardSelectedServices.setVisibility(View.GONE);
        } else {
            binding.cardSelectedServices.setVisibility(View.VISIBLE);
            binding.tvSelectedServices.setText(String.join(", ", serviceNames));
            binding.tvServicesTotal.setText("Tổng: " + com.example.android.core.utils.CurrencyFormatter.format(total));
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            requireContext(),
            (view, year, month, dayOfMonth) -> {
                String date = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                selectedDate = date;
                binding.tvSelectedDate.setText(date);
                viewModel.selectDate(date);
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        // Set minimum date to today
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void createAppointment() {
        String notes = binding.etNotes.getText() != null ? binding.etNotes.getText().toString().trim() : "";
        viewModel.createAppointment(notes);
    }

    private void setLoading(boolean loading) {
        binding.btnSubmit.setEnabled(!loading);
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void navigateToList() {
        if (getActivity() instanceof NavigationHost) {
            ((NavigationHost) getActivity()).navigateTo(new AppointmentListFragment());
        }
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

    // Simple pet selection adapter
    private static class PetSelectAdapter extends androidx.recyclerview.widget.ListAdapter<Pet, 
            PetSelectAdapter.PetViewHolder> {

        private final OnPetSelectListener listener;
        private int selectedPosition = -1;

        interface OnPetSelectListener {
            void onPetSelected(Pet pet);
        }

        PetSelectAdapter(OnPetSelectListener listener) {
            super(new androidx.recyclerview.widget.DiffUtil.ItemCallback<Pet>() {
                @Override
                public boolean areItemsTheSame(@NonNull Pet oldItem, @NonNull Pet newItem) {
                    return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Pet oldItem, @NonNull Pet newItem) {
                    return oldItem.getName() != null && oldItem.getName().equals(newItem.getName());
                }
            });
            this.listener = listener;
        }

        public void setSelectedPosition(int position) {
            int oldPosition = selectedPosition;
            selectedPosition = position;
            notifyItemChanged(oldPosition);
            notifyItemChanged(selectedPosition);
            if (position >= 0 && position < getCurrentList().size() && listener != null) {
                listener.onPetSelected(getCurrentList().get(position));
            }
        }

        @NonNull
        @Override
        public PetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pet_checkbox, parent, false);
            return new PetViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull PetViewHolder holder, int position) {
            Pet pet = getItem(position);
            holder.bind(pet, position == selectedPosition);
            
            View.OnClickListener clickListener = v -> {
                int oldPosition = selectedPosition;
                selectedPosition = holder.getAdapterPosition();
                notifyItemChanged(oldPosition);
                notifyItemChanged(selectedPosition);
                if (listener != null) listener.onPetSelected(pet);
            };
            holder.itemView.setOnClickListener(clickListener);
            if (holder.cbSelect != null) holder.cbSelect.setOnClickListener(clickListener);
        }
        
        class PetViewHolder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
            android.widget.TextView tvName;
            android.widget.TextView tvInfo;
            com.google.android.material.checkbox.MaterialCheckBox cbSelect;
            
            PetViewHolder(View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvPetName);
                tvInfo = itemView.findViewById(R.id.tvPetInfo);
                cbSelect = itemView.findViewById(R.id.cbPet);
            }
            void bind(Pet pet, boolean isSelected) {
                if (tvName != null) tvName.setText(pet.getName());
                if (tvInfo != null) tvInfo.setText(pet.getFullBreedName());
                if (cbSelect != null) cbSelect.setChecked(isSelected);
            }
        }
    }

    // Simple service selection adapter
    private static class ServiceSelectAdapter extends androidx.recyclerview.widget.ListAdapter<Service, 
            ServiceSelectAdapter.ServiceViewHolder> {

        private final OnServiceSelectListener listener;
        private final List<String> selectedIds = new ArrayList<>();

        interface OnServiceSelectListener {
            void onServiceSelected(Service service, boolean selected);
        }

        ServiceSelectAdapter(OnServiceSelectListener listener) {
            super(new androidx.recyclerview.widget.DiffUtil.ItemCallback<Service>() {
                @Override
                public boolean areItemsTheSame(@NonNull Service oldItem, @NonNull Service newItem) {
                    return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Service oldItem, @NonNull Service newItem) {
                    return oldItem.getName() != null && oldItem.getName().equals(newItem.getName());
                }
            });
            this.listener = listener;
        }

        @NonNull
        @Override
        public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_service_checkbox, parent, false);
            return new ServiceViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
            Service service = getItem(position);
            holder.bind(service, selectedIds.contains(service.getId()));
            
            View.OnClickListener clickListener = v -> {
                boolean isSelected = selectedIds.contains(service.getId());
                if (isSelected) {
                    selectedIds.remove(service.getId());
                } else {
                    selectedIds.add(service.getId());
                }
                notifyItemChanged(position);
                if (listener != null) listener.onServiceSelected(service, !isSelected);
            };
            holder.itemView.setOnClickListener(clickListener);
            if (holder.cbSelect != null) holder.cbSelect.setOnClickListener(clickListener);
        }
        
        class ServiceViewHolder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
            android.widget.TextView tvName;
            android.widget.TextView tvInfo;
            android.widget.TextView tvPrice;
            com.google.android.material.checkbox.MaterialCheckBox cbSelect;
            
            ServiceViewHolder(View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvServiceName);
                tvInfo = itemView.findViewById(R.id.tvServiceInfo);
                tvPrice = itemView.findViewById(R.id.tvPrice);
                cbSelect = itemView.findViewById(R.id.cbService);
            }
            void bind(Service service, boolean isSelected) {
                if (tvName != null) tvName.setText(service.getName());
                if (tvPrice != null) tvPrice.setText(service.getFormattedPrice());
                if (cbSelect != null) cbSelect.setChecked(isSelected);
                if (tvInfo != null) tvInfo.setText(service.getDurationDisplay());
            }
        }
    }
}
