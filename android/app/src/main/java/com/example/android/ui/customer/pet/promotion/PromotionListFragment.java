package com.example.android.ui.customer.pet.promotion;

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
import com.example.android.data.model.promotion.Promotion;
import com.example.android.databinding.FragmentPromotionListBinding;

import java.util.List;

/**
 * Promotion List Fragment - Customer app
 */
public class PromotionListFragment extends Fragment {

    private FragmentPromotionListBinding binding;
    private PromotionListViewModel viewModel;
    private PromotionAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPromotionListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(PromotionListViewModel.class);

        setupUI();
        setupRecyclerView();
        setupListeners();
        observeData();

        viewModel.loadPromotions();
    }

    private void setupUI() {
        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.refresh());
    }

    private void setupRecyclerView() {
        adapter = new PromotionAdapter(new PromotionAdapter.OnPromotionClickListener() {
            @Override
            public void onPromotionClick(Promotion promotion) {
                // Show promotion detail
            }

            @Override
            public void onApplyClick(Promotion promotion) {
                applyPromotion(promotion);
            }
        });

        binding.rvPromotions.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPromotions.setAdapter(adapter);
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });

        // Filter chips
        binding.chipAvailable.setOnClickListener(v -> {
            viewModel.setFilter("available");
        });

        binding.chipAll.setOnClickListener(v -> {
            viewModel.setFilter("all");
        });
    }

    private void observeData() {
        viewModel.getPromotionsState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            showLoading(state.isLoading());
            binding.swipeRefresh.setRefreshing(state.isLoading());

            if (state.isSuccess()) {
                List<Promotion> promotions = state.getDataOrNull();
                if (promotions != null && !promotions.isEmpty()) {
                    showPromotions(promotions);
                } else {
                    showEmpty();
                }
            } else if (state.isError()) {
                showError(state.getMessageOrNull());
            } else if (state.isEmpty()) {
                showEmpty();
            }
        });
    }

    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void showPromotions(List<Promotion> promotions) {
        binding.layoutEmpty.getRoot().setVisibility(View.GONE);
        binding.rvPromotions.setVisibility(View.VISIBLE);
        adapter.submitList(promotions);
    }

    private void showEmpty() {
        binding.layoutEmpty.getRoot().setVisibility(View.VISIBLE);
        binding.rvPromotions.setVisibility(View.GONE);
        binding.layoutEmpty.tvTitle.setText(R.string.no_promotions);
        binding.layoutEmpty.tvSubtitle.setText(R.string.promotion_hint);
    }

    private void showError(String message) {
        binding.layoutEmpty.getRoot().setVisibility(View.VISIBLE);
        binding.rvPromotions.setVisibility(View.GONE);
        binding.layoutEmpty.tvTitle.setText(R.string.error_loading);
        binding.layoutEmpty.tvSubtitle.setText(message != null ? message : getString(R.string.error_network, ""));
    }

    private void applyPromotion(Promotion promotion) {
        // TODO: Apply promotion to cart or store in session
        android.widget.Toast.makeText(requireContext(), 
            getString(R.string.promotion_applied, promotion.getCode()), 
            android.widget.Toast.LENGTH_SHORT).show();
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
