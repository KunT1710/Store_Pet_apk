package com.example.android.navigation;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.navigation.NavController;

import com.example.android.R;
import com.example.android.core.constants.RoleConstants;
import com.example.android.core.session.SessionManager;
import com.example.android.ui.admin.AdminMainActivity;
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

/**
 * Navigator for Admin/Staff screens
 * - Admin: Full access to all features
 * - Staff: Limited access (no user/staff management, no promotions management)
 */
public class AdminNavigator extends Navigator {

    private static AdminNavigator instance;
    private SessionManager sessionManager;

    // Navigation destination IDs
    public static final int DEST_DASHBOARD = R.id.dashboardFragment;
    public static final int DEST_PRODUCTS = R.id.productManageFragment;
    public static final int DEST_SERVICES = R.id.serviceManageFragment;
    public static final int DEST_ORDERS = R.id.orderManageFragment;
    public static final int DEST_PETS = R.id.petManageFragment;
    public static final int DEST_CUSTOMERS = R.id.customerManageFragment;
    public static final int DEST_STAFF = R.id.staffManageFragment;
    public static final int DEST_PROMOTIONS = R.id.promotionManageFragment;
    public static final int DEST_REVIEWS = R.id.reviewManageFragment;
    public static final int DEST_LOGIN = R.id.loginFragment;

    private AdminNavigator() {}

    public static synchronized AdminNavigator getInstance() {
        if (instance == null) {
            instance = new AdminNavigator();
        }
        return instance;
    }

    public void init(Context context, FragmentManager fragmentManager, NavController navController) {
        super.init(context, fragmentManager);
        super.init(navController);
        this.sessionManager = SessionManager.getInstance();
    }

    @Override
    public void init(Context context, FragmentManager fragmentManager) {
        super.init(context, fragmentManager);
        this.sessionManager = SessionManager.getInstance();
    }

    @Override
    public void init(NavController navController) {
        super.init(navController);
        this.sessionManager = SessionManager.getInstance();
    }

    // ============ Navigation Methods ============

    public void navigateToDashboard() {
        navigateTo(DEST_DASHBOARD);
    }

    public void navigateToProducts() {
        if (hasPermission(RoleConstants.PERM_VIEW_PRODUCTS)) {
            navigateTo(DEST_PRODUCTS);
        } else {
            showToast("Bạn không có quyền truy cập");
        }
    }

    public void navigateToServices() {
        if (hasPermission(RoleConstants.PERM_VIEW_SERVICES)) {
            navigateTo(DEST_SERVICES);
        } else {
            showToast("Bạn không có quyền truy cập");
        }
    }

    public void navigateToOrders() {
        if (hasPermission(RoleConstants.PERM_VIEW_ORDERS)) {
            navigateTo(DEST_ORDERS);
        } else {
            showToast("Bạn không có quyền truy cập");
        }
    }

    public void navigateToPets() {
        if (hasPermission(RoleConstants.PERM_VIEW_PETS)) {
            navigateTo(DEST_PETS);
        } else {
            showToast("Bạn không có quyền truy cập");
        }
    }

    public void navigateToCustomers() {
        if (hasPermission(RoleConstants.PERM_VIEW_CUSTOMERS)) {
            navigateTo(DEST_CUSTOMERS);
        } else {
            showToast("Bạn không có quyền truy cập");
        }
    }

    public void navigateToStaff() {
        // Only Admin can view staff management
        if (isAdmin()) {
            navigateTo(DEST_STAFF);
        } else {
            showToast("Chỉ Quản trị viên mới có quyền quản lý nhân viên");
        }
    }

    public void navigateToPromotions() {
        // Only Admin can manage promotions
        if (isAdmin()) {
            navigateTo(DEST_PROMOTIONS);
        } else {
            showToast("Chỉ Quản trị viên mới có quyền quản lý khuyến mãi");
        }
    }

    public void navigateToReviews() {
        if (hasPermission(RoleConstants.PERM_VIEW_REVIEWS)) {
            navigateTo(DEST_REVIEWS);
        } else {
            showToast("Bạn không có quyền truy cập");
        }
    }

    public void navigateToLogin() {
        Intent intent = new Intent(context, AuthActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
        if (context instanceof AdminMainActivity) {
            ((AdminMainActivity) context).finish();
        }
    }

    // ============ Permission Checks ============

    /**
     * Check if current user can manage products
     */
    public boolean canManageProducts() {
        return hasPermission(RoleConstants.PERM_CREATE_PRODUCT) || 
               hasPermission(RoleConstants.PERM_EDIT_PRODUCT) ||
               hasPermission(RoleConstants.PERM_DELETE_PRODUCT);
    }

    /**
     * Check if current user can manage services
     */
    public boolean canManageServices() {
        return hasPermission(RoleConstants.PERM_CREATE_SERVICE) || 
               hasPermission(RoleConstants.PERM_EDIT_SERVICE) ||
               hasPermission(RoleConstants.PERM_DELETE_SERVICE);
    }

    /**
     * Check if current user can manage orders
     */
    public boolean canManageOrders() {
        return hasPermission(RoleConstants.PERM_EDIT_ORDER) || 
               hasPermission(RoleConstants.PERM_CANCEL_ORDER) ||
               hasPermission(RoleConstants.PERM_REFUND_ORDER);
    }

    /**
     * Check if current user can manage inventory
     */
    public boolean canManageInventory() {
        return hasPermission(RoleConstants.PERM_MANAGE_INVENTORY);
    }

    /**
     * Check if current user can manage promotions
     */
    public boolean canManagePromotions() {
        return isAdmin() && hasPermission(RoleConstants.PERM_CREATE_PROMOTION);
    }

    /**
     * Check if current user can manage users/staff
     */
    public boolean canManageUsers() {
        return isAdmin();
    }

    /**
     * Check if current user can view reports
     */
    public boolean canViewReports() {
        return hasPermission(RoleConstants.PERM_VIEW_REPORTS);
    }

    /**
     * Check if current user can export reports
     */
    public boolean canExportReports() {
        return hasPermission(RoleConstants.PERM_EXPORT_REPORTS);
    }

    /**
     * Check if current user can manage appointments
     */
    public boolean canManageAppointments() {
        return hasPermission(RoleConstants.PERM_EDIT_APPOINTMENT) ||
               hasPermission(RoleConstants.PERM_COMPLETE_APPOINTMENT);
    }

    /**
     * Check if current user can delete reviews
     */
    public boolean canDeleteReviews() {
        return hasPermission(RoleConstants.PERM_DELETE_REVIEW);
    }

    // ============ Role Helpers ============

    public boolean isAdmin() {
        return sessionManager != null && sessionManager.isAdmin();
    }

    public boolean isStaff() {
        return sessionManager != null && sessionManager.isStaff();
    }

    public boolean canAccessAdmin() {
        return sessionManager != null && sessionManager.isAdmin() || sessionManager.isStaff();
    }

    /**
     * Get role display name
     */
    public String getRoleDisplayName() {
        if (sessionManager != null) {
            return RoleConstants.getDisplayName(sessionManager.getCurrentRole());
        }
        return "";
    }

    /**
     * Get user display name
     */
    public String getUserDisplayName() {
        if (sessionManager != null) {
            return sessionManager.getUserDisplayName();
        }
        return "";
    }

    /**
     * Logout and navigate to login
     */
    public void logout() {
        if (sessionManager != null) {
            sessionManager.logout();
        }
        navigateToLogin();
    }

    // ============ Bottom Navigation Menu ============

    /**
     * Get menu items based on role
     */
    public int[] getVisibleMenuItems() {
        if (isAdmin()) {
            // Admin: All menu items visible
            return new int[] {
                R.id.nav_admin_dashboard,
                R.id.nav_admin_appointments,
                R.id.nav_admin_orders,
                R.id.nav_admin_catalog,
                R.id.nav_admin_account
            };
        } else if (isStaff()) {
            // Staff: Limited menu items
            return new int[] {
                R.id.nav_admin_dashboard,
                R.id.nav_admin_appointments,
                R.id.nav_admin_orders,
                R.id.nav_admin_catalog,
                R.id.nav_admin_account
            };
        }
        return new int[] {R.id.nav_admin_dashboard};
    }

    /**
     * Check if should show specific menu item
     */
    public boolean shouldShowMenuItem(int menuId) {
        return true; // Use role-based permissions inside fragments instead
    }
}
