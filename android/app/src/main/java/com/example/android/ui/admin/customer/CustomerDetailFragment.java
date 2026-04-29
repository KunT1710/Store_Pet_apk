package com.example.android.ui.admin.customer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.databinding.FragmentCustomerDetailBinding;

/**
 * Customer Detail Fragment - displays customer information and their pets
 */
public class CustomerDetailFragment extends Fragment {

    private FragmentCustomerDetailBinding binding;
    private CustomerDetailViewModel viewModel;
    private CustomerPetAdapter adapter;

    private String customerId;

    public static CustomerDetailFragment newInstance(String customerId) {
        CustomerDetailFragment fragment = new CustomerDetailFragment();
        Bundle args = new Bundle();
        args.putString("customer_id", customerId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            customerId = getArguments().getString("customer_id");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                            @Nullable Bundle savedInstanceState) {
        binding = FragmentCustomerDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new androidx.lifecycle.ViewModelProvider(this).get(CustomerDetailViewModel.class);

        setupToolbar();
        setupRecyclerView();
        observeViewModel();

        if (customerId != null) {
            viewModel.loadCustomer(customerId);
        }
    }

    private void setupToolbar() {
        if (binding.toolbar != null) {
            binding.toolbar.ivBack.setOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
        }
    }

    private void setupRecyclerView() {
        adapter = new CustomerPetAdapter();
        binding.rvPets.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPets.setAdapter(adapter);
    }

    private void observeViewModel() {
        viewModel.getCustomer().observe(getViewLifecycleOwner(), customer -> {
            if (customer != null) {
                binding.tvName.setText(customer.getDisplayName());
                binding.tvEmail.setText(customer.getEmail());
                binding.tvPhone.setText(customer.getPhone());
            }
        });

        viewModel.getPets().observe(getViewLifecycleOwner(), pets -> {
            if (pets != null) {
                adapter.submitList(pets);
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading ->
                binding.layoutLoading.getRoot().setVisibility(isLoading ? View.VISIBLE : View.GONE));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
