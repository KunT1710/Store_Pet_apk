package com.example.android.ui.admin.review;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.databinding.FragmentReviewManageBinding;

public class ReviewManageFragment extends Fragment {

    private FragmentReviewManageBinding binding;
    private ReviewManageViewModel viewModel;
    private ReviewManageAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentReviewManageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new androidx.lifecycle.ViewModelProvider(this).get(ReviewManageViewModel.class);

        setupRecyclerView();
        observeViewModel();
        loadData();
    }

    private void setupRecyclerView() {
        adapter = new ReviewManageAdapter(new ReviewManageAdapter.OnReviewActionListener() {
            @Override
            public void onDeleteReview(com.example.android.data.model.review.Review review) {
                // TODO: Implement delete review logic
            }

            @Override
            public void onReplyReview(com.example.android.data.model.review.Review review) {
                // TODO: Implement reply review logic
            }
        });
        binding.rvReviews.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvReviews.setAdapter(adapter);
    }

    private void observeViewModel() {
        viewModel.getReviews().observe(getViewLifecycleOwner(), reviews -> {
            adapter.submitList(reviews);
            binding.layoutEmpty.getRoot().setVisibility(reviews == null || reviews.isEmpty() ? View.VISIBLE : View.GONE);
            binding.rvReviews.setVisibility(reviews == null || reviews.isEmpty() ? View.GONE : View.VISIBLE);
        });
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading ->
                binding.layoutLoading.getRoot().setVisibility(isLoading ? View.VISIBLE : View.GONE));
        viewModel.getStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats != null) {
                binding.tvTotalReviews.setText(String.valueOf(stats.total));
                binding.tvAvgRating.setText(String.format("%.1f", stats.avgRating));
            }
        });
    }

    private void loadData() {
        viewModel.loadReviews();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
