package com.example.android.navigation;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.example.android.R;
import com.example.android.core.constants.RoleConstants;
import com.example.android.core.session.SessionManager;
import com.example.android.ui.auth.AuthActivity;

/**
 * Navigator for Customer screens
 * - Customer: Access to products, services, their pets, appointments, orders
 * - Guest: Limited access, must login for personalized features
 */
public class CustomerNavigator extends Navigator {

    private static CustomerNavigator instance;
    private SessionManager sessionManager;

    // Navigation destination IDs
    public static final int DEST_HOME = R.id.homeFragment;
    public static final int DEST_PRODUCTS = R.id.productListFragment;
    public static final int DEST_SERVICES = R.id.serviceListFragment;
    public static final int DEST_CART = R.id.cartFragment;
    public static final int DEST_PROFILE = R.id.profileFragment;
    public static final int DEST_LOGIN = R.id.loginFragment;

    // Pet related destinations
    public static final int DEST_PET_LIST = R.id.petListFragment;
    public static final int DEST_PET_DETAIL = R.id.petDetailFragment;
    public static final int DEST_PET_ADD = R.id.petFormFragment;
    public static final int DEST_PET_EDIT = R.id.petFormFragment;

    // Appointment related destinations
    public static final int DEST_APPOINTMENT_LIST = R.id.appointmentListFragment;
    public static final int DEST_APPOINTMENT_CREATE = R.id.appointmentCreateFragment;
    public static final int DEST_APPOINTMENT_DETAIL = R.id.appointmentDetailFragment;

    // Order related destinations
    public static final int DEST_ORDER_LIST = R.id.orderListFragment;
    public static final int DEST_ORDER_DETAIL = R.id.orderDetailFragment;

    // Product related destinations
    public static final int DEST_PRODUCT_DETAIL = R.id.productDetailFragment;

    // Service related destinations
    public static final int DEST_SERVICE_DETAIL = R.id.serviceDetailFragment;

    // Promotion related destinations
    public static final int DEST_PROMOTIONS = R.id.promotionListFragment;

    // Review related destinations
    public static final int DEST_REVIEW_CREATE = R.id.reviewCreateFragment;

    private CustomerNavigator() {}

    public static synchronized CustomerNavigator getInstance() {
        if (instance == null) {
            instance = new CustomerNavigator();
        }
        return instance;
    }

    public void init(Context context, androidx.fragment.app.FragmentManager fragmentManager) {
        super.init(context, fragmentManager);
        this.sessionManager = SessionManager.getInstance();
    }

    @Override
    public void init(androidx.navigation.NavController navController) {
        super.init(navController);
        this.sessionManager = SessionManager.getInstance();
    }

    // ============ Main Navigation ============

    public void navigateToHome() {
        navigateTo(DEST_HOME);
    }

    public void navigateToProducts() {
        navigateTo(DEST_PRODUCTS);
    }

    public void navigateToServices() {
        navigateTo(DEST_SERVICES);
    }

    public void navigateToCart() {
        if (isLoggedIn()) {
            navigateTo(DEST_CART);
        } else {
            navigateToLogin();
        }
    }

    public void navigateToProfile() {
        if (isLoggedIn()) {
            navigateTo(DEST_PROFILE);
        } else {
            navigateToLogin();
        }
    }

    public void navigateToLogin() {
        Intent intent = new Intent(context, AuthActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    // ============ Pet Navigation ============

    public void navigateToPetList() {
        if (isLoggedIn()) {
            navigateTo(DEST_PET_LIST);
        } else {
            navigateToLogin();
        }
    }

    public void navigateToPetDetail(String petId) {
        Bundle args = new Bundle();
        args.putString("petId", petId);
        navigateTo(DEST_PET_DETAIL, args);
    }

    public void navigateToAddPet() {
        if (isLoggedIn()) {
            navigateTo(DEST_PET_ADD);
        } else {
            navigateToLogin();
        }
    }

    public void navigateToEditPet(String petId) {
        Bundle args = new Bundle();
        args.putString("petId", petId);
        args.putBoolean("isEdit", true);
        navigateTo(DEST_PET_EDIT, args);
    }

    // ============ Appointment Navigation ============

    public void navigateToAppointmentList() {
        if (isLoggedIn()) {
            navigateTo(DEST_APPOINTMENT_LIST);
        } else {
            navigateToLogin();
        }
    }

    public void navigateToCreateAppointment() {
        if (isLoggedIn()) {
            navigateTo(DEST_APPOINTMENT_CREATE);
        } else {
            navigateToLogin();
        }
    }

    public void navigateToAppointmentDetail(String appointmentId) {
        Bundle args = new Bundle();
        args.putString("appointmentId", appointmentId);
        navigateTo(DEST_APPOINTMENT_DETAIL, args);
    }

    // ============ Order Navigation ============

    public void navigateToOrderList() {
        if (isLoggedIn()) {
            navigateTo(DEST_ORDER_LIST);
        } else {
            navigateToLogin();
        }
    }

    public void navigateToOrderDetail(String orderId) {
        Bundle args = new Bundle();
        args.putString("orderId", orderId);
        navigateTo(DEST_ORDER_DETAIL, args);
    }

    // ============ Product Navigation ============

    public void navigateToProductDetail(String productId) {
        Bundle args = new Bundle();
        args.putString("productId", productId);
        navigateTo(DEST_PRODUCT_DETAIL, args);
    }

    // ============ Service Navigation ============

    public void navigateToServiceDetail(String serviceId) {
        Bundle args = new Bundle();
        args.putString("serviceId", serviceId);
        navigateTo(DEST_SERVICE_DETAIL, args);
    }

    // ============ Promotion Navigation ============

    public void navigateToPromotions() {
        navigateTo(DEST_PROMOTIONS);
    }

    // ============ Review Navigation ============

    public void navigateToCreateReview(String serviceId, String appointmentId) {
        if (isLoggedIn()) {
            Bundle args = new Bundle();
            args.putString("serviceId", serviceId);
            args.putString("appointmentId", appointmentId);
            navigateTo(DEST_REVIEW_CREATE, args);
        } else {
            navigateToLogin();
        }
    }

    // ============ Permission/State Checks ============

    public boolean isLoggedIn() {
        return sessionManager != null && sessionManager.isLoggedIn();
    }

    public boolean isCustomer() {
        return sessionManager != null && sessionManager.isCustomer();
    }

    public String getUserId() {
        if (sessionManager != null) {
            return sessionManager.getUserId();
        }
        return null;
    }

    public String getUserDisplayName() {
        if (sessionManager != null) {
            return sessionManager.getUserDisplayName();
        }
        return "";
    }

    public String getCurrentRole() {
        if (sessionManager != null) {
            return sessionManager.getCurrentRole();
        }
        return null;
    }

    // ============ Cart Helpers ============

    public int getCartItemCount() {
        // This would typically come from a cart repository/session
        return 0;
    }

    public boolean hasCartItems() {
        return getCartItemCount() > 0;
    }

    // ============ Logout ============

    public void logout() {
        if (sessionManager != null) {
            sessionManager.logout();
        }
        navigateToHome();
    }

    // ============ Helper Methods ============

    /**
     * Require login before proceeding with action
     */
    public boolean requireLogin(Runnable onSuccess) {
        if (isLoggedIn()) {
            onSuccess.run();
            return true;
        } else {
            navigateToLogin();
            return false;
        }
    }

    /**
     * Show toast if not logged in
     */
    public void showLoginRequiredMessage() {
        showToast("Vui lòng đăng nhập để sử dụng tính năng này");
    }
}
