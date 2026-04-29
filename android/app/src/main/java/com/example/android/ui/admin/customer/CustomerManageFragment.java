package com.example.android.ui.admin.customer;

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
import com.example.android.databinding.FragmentCustomerManageBinding;
import com.example.android.ui.common.dialog.ConfirmDialogFragment;

import java.util.ArrayList;

/**
 * Customer Management Fragment for Admin
 * Displays list of customers with search and filtering
 */
public class CustomerManageFragment extends Fragment {

    private FragmentCustomerManageBinding binding;
    private CustomerManageViewModel viewModel;
    private CustomerManageAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                            @Nullable Bundle savedInstanceState) {
        binding = FragmentCustomerManageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(CustomerManageViewModel.class);

        setupViews();
        setupRecyclerView();
        observeData();
        viewModel.loadCustomers();
    }

    private void setupViews() {
        // Search
        binding.etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.search(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void setupRecyclerView() {
        adapter = new CustomerManageAdapter();
        adapter.setOnCustomerClickListener(this::onCustomerClick);
        adapter.setOnCustomerCallListener(this::onCallCustomer);

        binding.rvCustomers.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCustomers.setAdapter(adapter);
    }

    private void observeData() {
        viewModel.getCustomersState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            if (state.isLoading()) {
                binding.progressBar.setVisibility(View.VISIBLE);
                binding.rvCustomers.setVisibility(View.GONE);
                binding.emptyState.setVisibility(View.GONE);
            } else if (state.isSuccess()) {
                binding.progressBar.setVisibility(View.GONE);
                java.util.List<com.example.android.data.model.user.Customer> data = state.getDataOrNull();
                if (data != null && !data.isEmpty()) {
                    binding.rvCustomers.setVisibility(View.VISIBLE);
                    binding.emptyState.setVisibility(View.GONE);
                    adapter.submitList(data);
                } else {
                    binding.rvCustomers.setVisibility(View.GONE);
                    binding.emptyState.setVisibility(View.VISIBLE);
                }
            } else if (state.isError()) {
                binding.progressBar.setVisibility(View.GONE);
                binding.rvCustomers.setVisibility(View.GONE);
                binding.emptyState.setVisibility(View.VISIBLE);
            }
        });
    }

    private void onCustomerClick(com.example.android.data.model.user.Customer customer) {
        // Navigate to customer detail
        CustomerDetailFragment fragment = CustomerDetailFragment.newInstance(customer.getId());
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit();
    }

    private void onCallCustomer(com.example.android.data.model.user.Customer customer) {
        if (customer.getPhone() == null || customer.getPhone().isEmpty()) return;

        // Show call confirmation using Fluent API
        ConfirmDialogFragment.newInstance(
                getString(R.string.call_customer),
                getString(R.string.call_customer_message, customer.getPhone()),
                getString(R.string.call), // Confirm text
                getString(R.string.cancel) // Cancel text
        ).setOnConfirmListener(() -> {
            // Intent to call
            android.content.Intent intent = new android.content.Intent(
                    android.content.Intent.ACTION_DIAL,
                    android.net.Uri.parse("tel:" + customer.getPhone())
            );
            startActivity(intent);
        }).show(getChildFragmentManager(), "call_confirm");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
