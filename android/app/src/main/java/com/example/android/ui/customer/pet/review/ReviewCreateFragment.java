package com.example.android.ui.customer.pet.review;

import android.os.Bundle;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.android.R;
import com.example.android.core.ui.UiState;
import com.example.android.databinding.FragmentReviewCreateBinding;

/**
 * Review Create Fragment - Customer app
 */
public class ReviewCreateFragment extends Fragment {

    private FragmentReviewCreateBinding binding;
    private ReviewCreateViewModel viewModel;
    private String appointmentId;
    private String serviceId;
    private int currentRating = 5;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentReviewCreateBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Get arguments
        if (getArguments() != null) {
            appointmentId = getArguments().getString("appointmentId");
            serviceId = getArguments().getString("serviceId");
        }

        viewModel = new ViewModelProvider(this).get(ReviewCreateViewModel.class);
        viewModel.init(appointmentId, serviceId);

        setupUI();
        setupListeners();
        observeData();
    }

    private void setupUI() {
        // Initialize rating
        updateRatingDisplay(currentRating);
    }

    private void setupListeners() {
        // Back button
        binding.btnBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });

        // Star rating
        binding.ivStar1.setOnClickListener(v -> setRating(1));
        binding.ivStar2.setOnClickListener(v -> setRating(2));
        binding.ivStar3.setOnClickListener(v -> setRating(3));
        binding.ivStar4.setOnClickListener(v -> setRating(4));
        binding.ivStar5.setOnClickListener(v -> setRating(5));

        // Submit button
        binding.btnSubmit.setOnClickListener(v -> submitReview());
    }

    private void setRating(int rating) {
        currentRating = rating;
        viewModel.setRating(rating);
        updateRatingDisplay(rating);
    }

    private void updateRatingDisplay(int rating) {
        binding.ivStar1.setImageResource(rating >= 1 ? R.drawable.ic_star_filled : R.drawable.ic_star_outline);
        binding.ivStar2.setImageResource(rating >= 2 ? R.drawable.ic_star_filled : R.drawable.ic_star_outline);
        binding.ivStar3.setImageResource(rating >= 3 ? R.drawable.ic_star_filled : R.drawable.ic_star_outline);
        binding.ivStar4.setImageResource(rating >= 4 ? R.drawable.ic_star_filled : R.drawable.ic_star_outline);
        binding.ivStar5.setImageResource(rating >= 5 ? R.drawable.ic_star_filled : R.drawable.ic_star_outline);

        // Update rating text
        String[] ratingTexts = {
            "", "Rất tệ", "Tệ", "Bình thường", "Tốt", "Rất tốt"
        };
        binding.tvRatingText.setText(ratingTexts[rating]);
    }

    private void submitReview() {
        String comment = binding.etComment.getText().toString().trim();

        // Validation
        if (comment.isEmpty()) {
            binding.tilComment.setError(getString(R.string.error_review_required));
            return;
        }
        binding.tilComment.setError(null);

        if (comment.length() < 10) {
            binding.tilComment.setError(getString(R.string.error_review_too_short));
            return;
        }

        viewModel.createReview(comment);
    }

    private void observeData() {
        viewModel.getCreateState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            setLoading(state.isLoading());
            binding.progressBar.setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);

            if (state.isSuccess()) {
                Toast.makeText(requireContext(), R.string.review_submitted, Toast.LENGTH_SHORT).show();
                navigateBack();
            } else if (state.isError()) {
                Toast.makeText(requireContext(), state.getMessageOrNull(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.btnSubmit.setEnabled(!loading);
        binding.etComment.setEnabled(!loading);
    }

    private void navigateBack() {
        if (getActivity() != null) {
            getActivity().onBackPressed();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
