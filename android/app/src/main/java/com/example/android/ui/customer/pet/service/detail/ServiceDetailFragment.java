package com.example.android.ui.customer.pet.service.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.android.R;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.review.Review;
import com.example.android.data.model.service.Service;
import com.example.android.data.model.service.ServicePrice;
import com.example.android.databinding.FragmentServiceDetailBinding;
import com.example.android.databinding.ItemReviewBinding;
import com.example.android.databinding.ItemServicePriceBinding;
import com.example.android.ui.customer.pet.appointment.create.AppointmentCreateFragment;

import java.util.List;

/**
 * Service Detail Fragment - Customer app
 */
public class ServiceDetailFragment extends Fragment {

    private FragmentServiceDetailBinding binding;
    private ServiceDetailViewModel viewModel;
    private PriceAdapter priceAdapter;
    private ReviewAdapter reviewAdapter;
    private String serviceId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentServiceDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            serviceId = getArguments().getString("serviceId");
        }

        if (serviceId == null) {
            showError(getString(R.string.error_service_not_found));
            return;
        }

        viewModel = new ViewModelProvider(this).get(ServiceDetailViewModel.class);

        setupUI();
        setupRecyclerView();
        setupListeners();
        observeData();

        viewModel.loadService(serviceId);
    }

    private void setupUI() {
        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.refresh());
    }

    private void setupRecyclerView() {
        // Price adapter
        priceAdapter = new PriceAdapter();
        binding.rvPrices.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPrices.setAdapter(priceAdapter);

        // Review adapter
        reviewAdapter = new ReviewAdapter();
        binding.rvReviews.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvReviews.setAdapter(reviewAdapter);
    }

    private void setupListeners() {
        binding.toolbar.setNavigationOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });

        binding.btnBookNow.setOnClickListener(v -> {
            navigateToBookAppointment();
        });

        binding.tvSeeAllReviews.setOnClickListener(v -> {
            // Navigate to all reviews screen if needed
        });
    }

    private void observeData() {
        viewModel.getServiceState().observe(getViewLifecycleOwner(), state -> {
            if (state.isLoading()) {
                showLoading(true);
            } else if (state.isSuccess()) {
                showLoading(false);
                binding.swipeRefresh.setRefreshing(false);
                Service service = state.getDataOrNull();
                if (service != null) {
                    displayService(service);
                }
            } else if (state.isError()) {
                showLoading(false);
                binding.swipeRefresh.setRefreshing(false);
                showError(state.getMessageOrNull());
            }
        });

        viewModel.getPricesState().observe(getViewLifecycleOwner(), state -> {
            if (state.isSuccess() && state.getDataOrNull() != null) {
                binding.cardPrices.setVisibility(View.VISIBLE);
                priceAdapter.submitList(state.getDataOrNull());
            } else {
                binding.cardPrices.setVisibility(View.GONE);
            }
        });

        viewModel.getReviewsState().observe(getViewLifecycleOwner(), state -> {
            if (state.isSuccess() && state.getDataOrNull() != null) {
                binding.cardReviews.setVisibility(View.VISIBLE);
                reviewAdapter.submitList(state.getDataOrNull());
            } else {
                binding.cardReviews.setVisibility(View.GONE);
            }
        });

        viewModel.getRatingStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats != null) {
                binding.tvRatingAverage.setText(String.format("%.1f", stats.averageRating));
                binding.tvRatingCount.setText(String.format("(%d đánh giá)", stats.totalReviews));
            }
        });
    }

    private void displayService(Service service) {
        binding.contentLayout.setVisibility(View.VISIBLE);
        binding.tvError.setVisibility(View.GONE);

        // Image
        if (service.getImage() != null && !service.getImage().isEmpty()) {
            Glide.with(this)
                .load(service.getImage())
                .placeholder(R.drawable.ic_image_placeholder)
                .error(R.drawable.ic_image_placeholder)
                .into(binding.ivService);
        } else {
            binding.ivService.setImageResource(R.drawable.ic_image_placeholder);
        }

        // Name
        binding.tvServiceName.setText(service.getName());

        // Category
        if (service.getCategory() != null) {
            binding.tvCategory.setText(service.getCategory().getDisplayName());
            binding.tvCategory.setVisibility(View.VISIBLE);
        } else {
            binding.tvCategory.setVisibility(View.GONE);
        }

        // Description
        if (service.hasDescription()) {
            binding.tvDescription.setText(service.getDescription());
            binding.tvDescription.setVisibility(View.VISIBLE);
        } else {
            binding.tvDescription.setVisibility(View.GONE);
        }

        // Base price
        binding.tvBasePrice.setText(service.getFormattedPrice());
        binding.tvTotalPrice.setText(service.getFormattedPrice());

        // Duration
        if (service.hasDuration()) {
            binding.tvDuration.setText(service.getDurationDisplay());
            binding.tvDuration.setVisibility(View.VISIBLE);
        } else {
            binding.tvDuration.setVisibility(View.GONE);
        }

        // Book button state
        if (!viewModel.canBookAppointment()) {
            binding.btnBookNow.setEnabled(false);
            binding.btnBookNow.setText(R.string.login_to_book);
        } else {
            binding.btnBookNow.setEnabled(true);
            binding.btnBookNow.setText(R.string.book_now);
        }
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

    private void navigateToBookAppointment() {
        if (getActivity() instanceof NavigationHost) {
            Bundle args = new Bundle();
            args.putString("serviceId", serviceId);
            ((NavigationHost) getActivity()).navigateToWithArgs(new AppointmentCreateFragment(), args);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (serviceId != null) {
            viewModel.loadService(serviceId);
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

    // Price adapter
    private static class PriceAdapter extends androidx.recyclerview.widget.ListAdapter<ServicePrice, PriceViewHolder> {

        PriceAdapter() {
            super(new androidx.recyclerview.widget.DiffUtil.ItemCallback<ServicePrice>() {
                @Override
                public boolean areItemsTheSame(@NonNull ServicePrice oldItem, @NonNull ServicePrice newItem) {
                    return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull ServicePrice oldItem, @NonNull ServicePrice newItem) {
                    return oldItem.getPrice() == newItem.getPrice() && 
                           oldItem.getPetTypeName().equals(newItem.getPetTypeName());
                }
            });
        }

        @NonNull
        @Override
        public PriceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemServicePriceBinding binding = ItemServicePriceBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
            return new PriceViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull PriceViewHolder holder, int position) {
            holder.bind(getItem(position));
        }
    }

    private static class PriceViewHolder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        private final ItemServicePriceBinding binding;

        PriceViewHolder(ItemServicePriceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(ServicePrice price) {
            String petInfo = price.getPetTypeName();
            if (price.hasWeightRange()) {
                petInfo += " (" + price.getWeightRangeDisplay() + ")";
            }
            binding.tvPetTypeName.setText(petInfo);
            binding.tvPrice.setText(price.getFormattedPrice());
        }
    }

    // Review adapter
    private static class ReviewAdapter extends androidx.recyclerview.widget.ListAdapter<Review, ReviewViewHolder> {

        ReviewAdapter() {
            super(new androidx.recyclerview.widget.DiffUtil.ItemCallback<Review>() {
                @Override
                public boolean areItemsTheSame(@NonNull Review oldItem, @NonNull Review newItem) {
                    return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Review oldItem, @NonNull Review newItem) {
                    return oldItem.getRating() == newItem.getRating() && 
                           (oldItem.getComment() != null ? oldItem.getComment().equals(newItem.getComment()) : newItem.getComment() == null);
                }
            });
        }

        @NonNull
        @Override
        public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemReviewBinding binding = ItemReviewBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
            return new ReviewViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
            holder.bind(getItem(position));
        }
    }

    private static class ReviewViewHolder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        private final ItemReviewBinding binding;

        ReviewViewHolder(ItemReviewBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Review review) {
            binding.tvUserName.setText(review.getCustomerName());
            binding.tvDate.setText(review.getCreatedAt()); // Should format date
            binding.tvReviewText.setText(review.getComment());
            
            // Set stars
            int rating = review.getRating();
            ImageView[] stars = {binding.ivStar1, binding.ivStar2, binding.ivStar3, binding.ivStar4, binding.ivStar5};
            for (int i = 0; i < 5; i++) {
                if (i < rating) {
                    stars[i].setImageResource(R.drawable.ic_star);
                    stars[i].setColorFilter(binding.getRoot().getContext().getResources().getColor(R.color.star_filled));
                } else {
                    stars[i].setImageResource(R.drawable.ic_star);
                    stars[i].setColorFilter(binding.getRoot().getContext().getResources().getColor(R.color.star_empty));
                }
            }

            if (review.getCustomerAvatar() != null && !review.getCustomerAvatar().isEmpty()) {
                Glide.with(binding.getRoot().getContext())
                    .load(review.getCustomerAvatar())
                    .placeholder(R.drawable.ic_profile)
                    .into(binding.ivUserAvatar);
            } else {
                binding.ivUserAvatar.setImageResource(R.drawable.ic_profile);
            }
        }
    }
}
