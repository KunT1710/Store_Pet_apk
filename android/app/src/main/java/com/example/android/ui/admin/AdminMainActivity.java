package com.example.android.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.android.R;
import com.example.android.core.constants.RoleConstants;
import com.example.android.core.session.SessionManager;
import com.example.android.databinding.ActivityAdminMainBinding;
import com.example.android.navigation.AdminNavigator;
import com.example.android.ui.admin.customer.CustomerManageFragment;
import com.example.android.ui.admin.dashboard.DashboardFragment;
import com.example.android.ui.admin.order.OrderManageFragment;
import com.example.android.ui.admin.pet.PetManageFragment;
import com.example.android.ui.admin.product.ProductManageFragment;
import com.example.android.ui.admin.promotion.PromotionManageFragment;
import com.example.android.ui.admin.review.ReviewManageFragment;
import com.example.android.ui.admin.service.ServiceManageFragment;
import com.example.android.ui.admin.staff.StaffManageFragment;
import com.example.android.ui.auth.AuthActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

/**
 * Main Activity for Admin/Staff
 * - Admin: Full access to all features
 * - Staff: Limited access (no staff/promotion management)
 */
public class AdminMainActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener, SessionManager.Provider {

    private ActivityAdminMainBinding binding;
    private AdminNavigator navigator;
    private SessionManager sessionManager;

    // Fragment tags for back stack management
    private static final String TAG_DASHBOARD = "dashboard";
    private static final String TAG_PRODUCTS = "products";
    private static final String TAG_SERVICES = "services";
    private static final String TAG_ORDERS = "orders";
    private static final String TAG_PETS = "pets";
    private static final String TAG_CUSTOMERS = "customers";
    private static final String TAG_STAFF = "staff";
    private static final String TAG_PROMOTIONS = "promotions";
    private static final String TAG_REVIEWS = "reviews";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize session manager
        SessionManager.init(this);
        this.sessionManager = SessionManager.getInstance();

        // Check if user has access
        if (!sessionManager.isAdmin() && !sessionManager.isStaff()) {
            navigateToLogin();
            return;
        }

        // Initialize navigator
        navigator = AdminNavigator.getInstance();
        navigator.init(this, getSupportFragmentManager());

        setupToolbar();
        setupBottomNavigation();
        setupUserInfo();
        setupBackPressed();

        // Load default fragment
        if (savedInstanceState == null) {
            loadFragment(new DashboardFragment(), TAG_DASHBOARD);
            binding.bottomNavigation.setSelectedItemId(R.id.nav_admin_dashboard);
        }
    }

    private void setupBackPressed() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
                if (!(currentFragment instanceof DashboardFragment)) {
                    // Nếu không ở Dashboard, quay về Dashboard
                    binding.bottomNavigation.setSelectedItemId(R.id.nav_admin_dashboard);
                } else {
                    // Nếu đã ở Dashboard, đóng Activity (thoát app)
                    finish();
                }
            }
        });
    }

    private void setupToolbar() {
        binding.toolbar.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_admin_account) {
                // Điều hướng đến trang tài khoản
                loadFragment(new CustomerManageFragment(), TAG_CUSTOMERS);
                binding.bottomNavigation.setSelectedItemId(R.id.nav_admin_account);
                return true;
            } else if (item.getTitle().toString().contains("Đăng xuất")) {
                logout();
                return true;
            }
            return false;
        });
    }

    private void setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener(this);
        
        // Update menu visibility based on role
        updateMenuVisibility();
    }

    private void updateMenuVisibility() {
        MenuItem staffItem = binding.bottomNavigation.getMenu().findItem(R.id.nav_admin_account); // Changed to an ID that exists for testing
        // Note: admin_nav_menu.xml has: nav_admin_dashboard, nav_admin_appointments, nav_admin_orders, nav_admin_catalog, nav_admin_account
        
        // Let's hide/show based on what's actually in admin_nav_menu.xml
        MenuItem catalogItem = binding.bottomNavigation.getMenu().findItem(R.id.nav_admin_catalog);

        if (catalogItem != null) {
            catalogItem.setVisible(sessionManager.isAdmin());
        }
    }

    private void setupUserInfo() {
        // Set title in toolbar instead of individual text views if they don't exist in activity layout
        if (sessionManager.getUser() != null) {
            String displayName = sessionManager.getUserDisplayName();
            binding.toolbar.setTitle(getString(R.string.hello_user, displayName));
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        final int itemId = item.getItemId();

        if (itemId == R.id.nav_admin_dashboard) {
            loadFragment(new DashboardFragment(), TAG_DASHBOARD);
            updateTitle(R.string.dashboard);
            return true;
        } else if (itemId == R.id.nav_admin_orders) {
            loadFragment(new OrderManageFragment(), TAG_ORDERS);
            updateTitle(R.string.orders);
            return true;
        } else if (itemId == R.id.nav_admin_catalog) {
            loadFragment(new ProductManageFragment(), TAG_PRODUCTS);
            updateTitle(R.string.products);
            return true;
        } else if (itemId == R.id.nav_admin_appointments) {
            loadFragment(new ServiceManageFragment(), TAG_SERVICES);
            updateTitle(R.string.services);
            return true;
        } else if (itemId == R.id.nav_admin_account) {
            loadFragment(new CustomerManageFragment(), TAG_CUSTOMERS);
            updateTitle(R.string.customers);
            return true;
        }

        return false;
    }

    private void loadFragment(Fragment fragment, String tag) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragmentContainer, fragment, tag);
        transaction.commit();
    }

    private void updateTitle(int titleResId) {
        if (binding != null && binding.toolbar != null) {
            binding.toolbar.setTitle(titleResId);
        }
    }

    // ============ Permission Checks ============

    /**
     * Check if current user can create products
     */
    public boolean canCreateProducts() {
        return RoleConstants.hasPermission(sessionManager.getCurrentRole(), RoleConstants.PERM_CREATE_PRODUCT);
    }

    /**
     * Check if current user can edit products
     */
    public boolean canEditProducts() {
        return RoleConstants.hasPermission(sessionManager.getCurrentRole(), RoleConstants.PERM_EDIT_PRODUCT);
    }

    /**
     * Check if current user can delete products
     */
    public boolean canDeleteProducts() {
        return RoleConstants.hasPermission(sessionManager.getCurrentRole(), RoleConstants.PERM_DELETE_PRODUCT);
    }

    /**
     * Check if current user can manage inventory
     */
    public boolean canManageInventory() {
        return RoleConstants.hasPermission(sessionManager.getCurrentRole(), RoleConstants.PERM_MANAGE_INVENTORY);
    }

    /**
     * Check if current user can create services
     */
    public boolean canCreateServices() {
        return RoleConstants.hasPermission(sessionManager.getCurrentRole(), RoleConstants.PERM_CREATE_SERVICE);
    }

    /**
     * Check if current user can edit services
     */
    public boolean canEditServices() {
        return RoleConstants.hasPermission(sessionManager.getCurrentRole(), RoleConstants.PERM_EDIT_SERVICE);
    }

    /**
     * Check if current user can delete services
     */
    public boolean canDeleteServices() {
        return RoleConstants.hasPermission(sessionManager.getCurrentRole(), RoleConstants.PERM_DELETE_SERVICE);
    }

    /**
     * Check if current user can edit orders
     */
    public boolean canEditOrders() {
        return RoleConstants.hasPermission(sessionManager.getCurrentRole(), RoleConstants.PERM_EDIT_ORDER);
    }

    /**
     * Check if current user can cancel orders
     */
    public boolean canCancelOrders() {
        return RoleConstants.hasPermission(sessionManager.getCurrentRole(), RoleConstants.PERM_CANCEL_ORDER);
    }

    /**
     * Check if current user can refund orders
     */
    public boolean canRefundOrders() {
        return RoleConstants.hasPermission(sessionManager.getCurrentRole(), RoleConstants.PERM_REFUND_ORDER);
    }

    /**
     * Check if current user can manage promotions
     */
    public boolean canManagePromotions() {
        return sessionManager.isAdmin() && 
               RoleConstants.hasPermission(sessionManager.getCurrentRole(), RoleConstants.PERM_CREATE_PROMOTION);
    }

    /**
     * Check if current user can manage staff
     */
    public boolean canManageStaff() {
        return sessionManager.isAdmin();
    }

    /**
     * Check if current user can delete reviews
     */
    public boolean canDeleteReviews() {
        return RoleConstants.hasPermission(sessionManager.getCurrentRole(), RoleConstants.PERM_DELETE_REVIEW);
    }

    /**
     * Check if current user can export reports
     */
    public boolean canExportReports() {
        return RoleConstants.hasPermission(sessionManager.getCurrentRole(), RoleConstants.PERM_EXPORT_REPORTS);
    }

    // ============ Navigation ============

    public void navigateToLogin() {
        Intent intent = new Intent(this, AuthActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // ============ Actions ============

    public void logout() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(R.string.logout)
            .setMessage(R.string.logout_confirmation)
            .setPositiveButton(R.string.logout, (dialog, which) -> {
                sessionManager.logout();
                navigateToLogin();
            })
            .setNegativeButton(R.string.cancel, null)
            .show();
    }

    // ============ SessionManager.Provider Implementation ============

    @Override
    public SessionManager getSessionManager() {
        return sessionManager;
    }

    // ============ Back Press Handling ============
    // onBackPressed is now handled by OnBackPressedDispatcher in setupBackPressed()
}
