package com.example.android.ui.customer.pet.appointment.list;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.R;
import com.example.android.data.model.appointment.Appointment;
import com.example.android.databinding.FragmentAppointmentListBinding;
import com.example.android.ui.customer.pet.appointment.detail.AppointmentDetailFragment;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

/**
 * Appointment List Fragment - Customer app
 * Shows user's appointments with filter tabs
 */
public class AppointmentListFragment extends Fragment {

    private FragmentAppointmentListBinding binding;
    private AppointmentListViewModel viewModel;
    private AppointmentListAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAppointmentListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(AppointmentListViewModel.class);

        setupRecyclerView();
        setupListeners();
        observeData();

        viewModel.loadAppointments();
    }

    private void setupRecyclerView() {
        adapter = new AppointmentListAdapter(appointment -> navigateToDetail(appointment.getId()));
        binding.rvAppointments.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvAppointments.setAdapter(adapter);
    }

    private void setupListeners() {
        // Tab Layout for filtering
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0: viewModel.setFilter("all"); break;
                    case 1: viewModel.setFilter("upcoming"); break;
                    case 2: viewModel.setFilter("completed"); break;
                    case 3: viewModel.setFilter("cancelled"); break;
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void observeData() {
        viewModel.getAppointmentsState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            binding.layoutLoading.getRoot().setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);
            binding.layoutEmpty.getRoot().setVisibility(state.isEmpty() ? View.VISIBLE : View.GONE);
            binding.layoutError.getRoot().setVisibility(state.isError() ? View.VISIBLE : View.GONE);
            binding.rvAppointments.setVisibility(state.isSuccess() ? View.VISIBLE : View.GONE);

            if (state.isSuccess()) {
                adapter.submitList(state.getDataOrNull());
            }
        });
    }

    private void navigateToDetail(String appointmentId) {
        if (getActivity() instanceof NavigationHost) {
            Bundle args = new Bundle();
            args.putString("appointmentId", appointmentId);
            ((NavigationHost) getActivity()).navigateToWithArgs(new AppointmentDetailFragment(), args);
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
}
