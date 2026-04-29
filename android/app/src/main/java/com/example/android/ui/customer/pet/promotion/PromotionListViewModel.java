package com.example.android.ui.customer.pet.promotion;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.ui.UiState;
import com.example.android.data.model.promotion.Promotion;
import com.example.android.data.repository.PromotionRepository;

import java.util.List;

/**
 * ViewModel for Promotion List screen - Customer app
 */
public class PromotionListViewModel extends ViewModel {

    private final PromotionRepository promotionRepository;

    // Promotions state
    private final MutableLiveData<UiState<List<Promotion>>> promotionsState = new MutableLiveData<>();
    public LiveData<UiState<List<Promotion>>> getPromotionsState() {
        return promotionsState;
    }

    // Filter: available, expired, all
    private String currentFilter = "available";

    public PromotionListViewModel() {
        this.promotionRepository = PromotionRepository.getInstance();
    }

    public void loadPromotions() {
        promotionsState.setValue(UiState.loading());

        promotionRepository.getActivePromotions(new PromotionRepository.PromotionListCallback() {
            @Override
            public void onSuccess(List<Promotion> promotions) {
                if (promotions != null && !promotions.isEmpty()) {
                    promotionsState.setValue(UiState.success(filterByStatus(promotions)));
                } else {
                    promotionsState.setValue(UiState.empty());
                }
            }

            @Override
            public void onError(String message) {
                promotionsState.setValue(UiState.error(message));
            }
        });
    }

    public void loadAllPromotions() {
        currentFilter = "all";
        promotionsState.setValue(UiState.loading());

        promotionRepository.getAllPromotions(new PromotionRepository.PromotionListCallback() {
            @Override
            public void onSuccess(List<Promotion> promotions) {
                if (promotions != null && !promotions.isEmpty()) {
                    promotionsState.setValue(UiState.success(promotions));
                } else {
                    promotionsState.setValue(UiState.empty());
                }
            }

            @Override
            public void onError(String message) {
                promotionsState.setValue(UiState.error(message));
            }
        });
    }

    public void refresh() {
        if ("all".equals(currentFilter)) {
            loadAllPromotions();
        } else {
            loadPromotions();
        }
    }

    public void setFilter(String filter) {
        this.currentFilter = filter;
        refresh();
    }

    private List<Promotion> filterByStatus(List<Promotion> promotions) {
        switch (currentFilter) {
            case "available":
                return filterAvailable(promotions);
            case "expired":
                return filterExpired(promotions);
            default:
                return promotions;
        }
    }

    private List<Promotion> filterAvailable(List<Promotion> promotions) {
        java.util.ArrayList<Promotion> result = new java.util.ArrayList<>();
        java.util.Date now = new java.util.Date();
        for (Promotion p : promotions) {
            if (p.isValid(now)) {
                result.add(p);
            }
        }
        return result;
    }

    private List<Promotion> filterExpired(List<Promotion> promotions) {
        java.util.ArrayList<Promotion> result = new java.util.ArrayList<>();
        java.util.Date now = new java.util.Date();
        for (Promotion p : promotions) {
            if (!p.isValid(now)) {
                result.add(p);
            }
        }
        return result;
    }

    public String getCurrentFilter() {
        return currentFilter;
    }
}
