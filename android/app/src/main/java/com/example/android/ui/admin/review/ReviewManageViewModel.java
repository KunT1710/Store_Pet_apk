package com.example.android.ui.admin.review;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.data.model.review.Review;

import java.util.ArrayList;
import java.util.List;

public class ReviewManageViewModel extends ViewModel {
    private final MutableLiveData<List<Review>> reviews = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<ReviewStats> stats = new MutableLiveData<>();

    public LiveData<List<Review>> getReviews() { return reviews; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<ReviewStats> getStats() { return stats; }

    public void loadReviews() {
        isLoading.setValue(true);
        new android.os.Handler().postDelayed(() -> {
            List<Review> mockReviews = generateMockReviews();
            reviews.setValue(mockReviews);
            double avg = mockReviews.stream().mapToInt(Review::getRating).average().orElse(0);
            stats.setValue(new ReviewStats(mockReviews.size(), avg));
            isLoading.setValue(false);
        }, 500);
    }

    private List<Review> generateMockReviews() {
        List<Review> reviewsList = new ArrayList<>();
        String[] users = {"John D.", "Sarah M.", "Mike R."};
        String[] services = {"Grooming Premium", "Spa", "Tắm rửa"};
        int[] ratings = {5, 4, 5};

        for (int i = 0; i < users.length; i++) {
            Review review = new Review();
            review.setId("REV" + (i + 1));
            
            com.example.android.data.model.user.Customer customer = new com.example.android.data.model.user.Customer();
            com.example.android.data.model.user.User user = new com.example.android.data.model.user.User();
            user.setFullName(users[i]);
            customer.setUser(user);
            review.setCustomer(customer);

            com.example.android.data.model.service.Service service = new com.example.android.data.model.service.Service();
            service.setName(services[i]);
            review.setService(service);

            review.setRating(ratings[i]);
            review.setComment("Dịch vụ rất tốt!");
            reviewsList.add(review);
        }
        return reviewsList;
    }

    public static class ReviewStats {
        public final int total;
        public final double avgRating;
        public ReviewStats(int total, double avgRating) { this.total = total; this.avgRating = avgRating; }
    }
}
