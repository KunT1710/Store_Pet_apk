package com.example.android.ui.admin.dashboard;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.constants.RoleConstants;
import com.example.android.core.session.SessionManager;
import com.example.android.core.ui.UiState;
import com.example.android.data.model.dashboard.DashboardSummary;
import com.example.android.data.model.dashboard.LowStockProduct;
import com.example.android.data.model.dashboard.RevenueStat;
import com.example.android.data.model.dashboard.TopService;
import com.example.android.data.repository.DashboardRepository;

import java.util.List;

/**
 * ViewModel for Admin Dashboard
 */
public class DashboardViewModel extends ViewModel {

    private final DashboardRepository dashboardRepository;
    private final SessionManager sessionManager;

    // Dashboard summary
    private final MutableLiveData<UiState<DashboardSummary>> dashboardState = new MutableLiveData<>();
    public LiveData<UiState<DashboardSummary>> getDashboardState() {
        return dashboardState;
    }

    // Revenue stats
    private final MutableLiveData<UiState<List<RevenueStat>>> revenueStatsState = new MutableLiveData<>();
    public LiveData<UiState<List<RevenueStat>>> getRevenueStatsState() {
        return revenueStatsState;
    }

    // Top services
    private final MutableLiveData<UiState<List<TopService>>> topServicesState = new MutableLiveData<>();
    public LiveData<UiState<List<TopService>>> getTopServicesState() {
        return topServicesState;
    }

    // Low stock products
    private final MutableLiveData<UiState<List<LowStockProduct>>> lowStockState = new MutableLiveData<>();
    public LiveData<UiState<List<LowStockProduct>>> getLowStockState() {
        return lowStockState;
    }

    // Loading state
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public DashboardViewModel() {
        this.dashboardRepository = DashboardRepository.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }

    public void loadDashboard() {
        if (!hasViewPermission()) {
            dashboardState.setValue(UiState.error("error_loading_dashboard"));
            return;
        }

        dashboardState.setValue(UiState.loading());
        isLoading.setValue(true);

        dashboardRepository.getDashboardSummary(new DashboardRepository.DashboardCallback() {
            @Override
            public void onSuccess(DashboardSummary summary) {
                dashboardState.setValue(UiState.success(summary));
                isLoading.setValue(false);
            }

            @Override
            public void onError(String message) {
                dashboardState.setValue(UiState.error(message));
                isLoading.setValue(false);
            }
        });
    }

    public void loadRevenueStats(String period) {
        if (!hasViewPermission()) {
            revenueStatsState.setValue(UiState.error("error_no_permission"));
            return;
        }

        revenueStatsState.setValue(UiState.loading());

        dashboardRepository.getRevenueStats(period, new DashboardRepository.RevenueStatsCallback() {
            @Override
            public void onSuccess(List<RevenueStat> stats) {
                revenueStatsState.setValue(UiState.success(stats));
            }

            @Override
            public void onError(String message) {
                revenueStatsState.setValue(UiState.error(message));
            }
        });
    }

    public void loadTopServices() {
        if (!hasViewPermission()) {
            topServicesState.setValue(UiState.error("error_no_permission"));
            return;
        }

        topServicesState.setValue(UiState.loading());

        dashboardRepository.getTopServices(10, new DashboardRepository.TopServicesCallback() {
            @Override
            public void onSuccess(List<TopService> services) {
                topServicesState.setValue(UiState.success(services));
            }

            @Override
            public void onError(String message) {
                topServicesState.setValue(UiState.error(message));
            }
        });
    }

    public void loadLowStockProducts() {
        if (!hasViewPermission()) {
            lowStockState.setValue(UiState.error("error_no_permission"));
            return;
        }

        lowStockState.setValue(UiState.loading());

        dashboardRepository.getLowStockProducts(10, new DashboardRepository.LowStockCallback() {
            @Override
            public void onSuccess(List<LowStockProduct> products) {
                lowStockState.setValue(UiState.success(products));
            }

            @Override
            public void onError(String message) {
                lowStockState.setValue(UiState.error(message));
            }
        });
    }

    public void refresh() {
        loadDashboard();
        loadRevenueStats("week");
        loadTopServices();
        loadLowStockProducts();
    }

    public boolean hasViewPermission() {
        String role = sessionManager.getCurrentRole();
        return RoleConstants.hasPermission(role, RoleConstants.PERM_VIEW_DASHBOARD);
    }

    public boolean hasExportPermission() {
        String role = sessionManager.getCurrentRole();
        return RoleConstants.hasPermission(role, RoleConstants.PERM_EXPORT_REPORTS);
    }

    public String getUserName() {
        return sessionManager.getUserDisplayName();
    }

    public String getRoleName() {
        return RoleConstants.getDisplayName(sessionManager.getCurrentRole());
    }

    public boolean isAdmin() {
        return sessionManager.isAdmin();
    }
}
