package com.example.android.core.constants;

public class RoleConstants {

    // ============ ROLE NAMES ============
    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_STAFF = "staff";
    public static final String ROLE_CUSTOMER = "customer";

    // ============ ROLE DISPLAY NAMES ============
    public static final String ROLE_ADMIN_DISPLAY = "Quản trị viên";
    public static final String ROLE_STAFF_DISPLAY = "Nhân viên";
    public static final String ROLE_CUSTOMER_DISPLAY = "Khách hàng";

    // ============ PERMISSIONS ============
    // Dashboard permissions
    public static final String PERM_VIEW_DASHBOARD = "view_dashboard";
    public static final String PERM_VIEW_STATS = "view_stats";

    // User management permissions
    public static final String PERM_VIEW_USERS = "view_users";
    public static final String PERM_CREATE_USER = "create_user";
    public static final String PERM_EDIT_USER = "edit_user";
    public static final String PERM_DELETE_USER = "delete_user";

    // Staff management permissions
    public static final String PERM_VIEW_STAFF = "view_staff";
    public static final String PERM_CREATE_STAFF = "create_staff";
    public static final String PERM_EDIT_STAFF = "edit_staff";
    public static final String PERM_DELETE_STAFF = "delete_staff";

    // Customer management permissions
    public static final String PERM_VIEW_CUSTOMERS = "view_customers";
    public static final String PERM_EDIT_CUSTOMER = "edit_customer";

    // Pet management permissions
    public static final String PERM_VIEW_PETS = "view_pets";
    public static final String PERM_CREATE_PET = "create_pet";
    public static final String PERM_EDIT_PET = "edit_pet";
    public static final String PERM_DELETE_PET = "delete_pet";

    // Product management permissions
    public static final String PERM_VIEW_PRODUCTS = "view_products";
    public static final String PERM_CREATE_PRODUCT = "create_product";
    public static final String PERM_EDIT_PRODUCT = "edit_product";
    public static final String PERM_DELETE_PRODUCT = "delete_product";
    public static final String PERM_MANAGE_INVENTORY = "manage_inventory";

    // Service management permissions
    public static final String PERM_VIEW_SERVICES = "view_services";
    public static final String PERM_CREATE_SERVICE = "create_service";
    public static final String PERM_EDIT_SERVICE = "edit_service";
    public static final String PERM_DELETE_SERVICE = "delete_service";

    // Order management permissions
    public static final String PERM_VIEW_ORDERS = "view_orders";
    public static final String PERM_EDIT_ORDER = "edit_order";
    public static final String PERM_CANCEL_ORDER = "cancel_order";
    public static final String PERM_REFUND_ORDER = "refund_order";

    // Appointment management permissions
    public static final String PERM_VIEW_APPOINTMENTS = "view_appointments";
    public static final String PERM_CREATE_APPOINTMENT = "create_appointment";
    public static final String PERM_EDIT_APPOINTMENT = "edit_appointment";
    public static final String PERM_CANCEL_APPOINTMENT = "cancel_appointment";
    public static final String PERM_COMPLETE_APPOINTMENT = "complete_appointment";

    // Promotion management permissions
    public static final String PERM_VIEW_PROMOTIONS = "view_promotions";
    public static final String PERM_CREATE_PROMOTION = "create_promotion";
    public static final String PERM_EDIT_PROMOTION = "edit_promotion";
    public static final String PERM_DELETE_PROMOTION = "delete_promotion";
    public static final String PERM_APPLY_PROMOTION = "apply_promotion";

    // Review management permissions
    public static final String PERM_VIEW_REVIEWS = "view_reviews";
    public static final String PERM_DELETE_REVIEW = "delete_review";
    public static final String PERM_HIDE_REVIEW = "hide_review";

    // Report permissions
    public static final String PERM_VIEW_REPORTS = "view_reports";
    public static final String PERM_EXPORT_REPORTS = "export_reports";

    // ============ PERMISSION SETS ============
    // Admin has all permissions
    public static final String[] ADMIN_PERMISSIONS = {
        PERM_VIEW_DASHBOARD, PERM_VIEW_STATS,
        PERM_VIEW_USERS, PERM_CREATE_USER, PERM_EDIT_USER, PERM_DELETE_USER,
        PERM_VIEW_STAFF, PERM_CREATE_STAFF, PERM_EDIT_STAFF, PERM_DELETE_STAFF,
        PERM_VIEW_CUSTOMERS, PERM_EDIT_CUSTOMER,
        PERM_VIEW_PETS, PERM_CREATE_PET, PERM_EDIT_PET, PERM_DELETE_PET,
        PERM_VIEW_PRODUCTS, PERM_CREATE_PRODUCT, PERM_EDIT_PRODUCT, PERM_DELETE_PRODUCT, PERM_MANAGE_INVENTORY,
        PERM_VIEW_SERVICES, PERM_CREATE_SERVICE, PERM_EDIT_SERVICE, PERM_DELETE_SERVICE,
        PERM_VIEW_ORDERS, PERM_EDIT_ORDER, PERM_CANCEL_ORDER, PERM_REFUND_ORDER,
        PERM_VIEW_APPOINTMENTS, PERM_CREATE_APPOINTMENT, PERM_EDIT_APPOINTMENT, PERM_CANCEL_APPOINTMENT, PERM_COMPLETE_APPOINTMENT,
        PERM_VIEW_PROMOTIONS, PERM_CREATE_PROMOTION, PERM_EDIT_PROMOTION, PERM_DELETE_PROMOTION, PERM_APPLY_PROMOTION,
        PERM_VIEW_REVIEWS, PERM_DELETE_REVIEW, PERM_HIDE_REVIEW,
        PERM_VIEW_REPORTS, PERM_EXPORT_REPORTS
    };

    // Staff has limited permissions
    public static final String[] STAFF_PERMISSIONS = {
        PERM_VIEW_DASHBOARD, PERM_VIEW_STATS,
        PERM_VIEW_USERS,
        PERM_VIEW_CUSTOMERS, PERM_EDIT_CUSTOMER,
        PERM_VIEW_PETS, PERM_CREATE_PET, PERM_EDIT_PET,
        PERM_VIEW_PRODUCTS, PERM_EDIT_PRODUCT, PERM_MANAGE_INVENTORY,
        PERM_VIEW_SERVICES,
        PERM_VIEW_ORDERS, PERM_EDIT_ORDER,
        PERM_VIEW_APPOINTMENTS, PERM_CREATE_APPOINTMENT, PERM_EDIT_APPOINTMENT, PERM_COMPLETE_APPOINTMENT,
        PERM_VIEW_PROMOTIONS, PERM_APPLY_PROMOTION,
        PERM_VIEW_REVIEWS,
        PERM_VIEW_REPORTS
    };

    // Customer has minimal permissions
    public static final String[] CUSTOMER_PERMISSIONS = {
        PERM_VIEW_PRODUCTS,
        PERM_VIEW_SERVICES,
        PERM_CREATE_PET, PERM_EDIT_PET, PERM_DELETE_PET,
        PERM_VIEW_ORDERS,
        PERM_CREATE_APPOINTMENT, PERM_CANCEL_APPOINTMENT,
        PERM_APPLY_PROMOTION
    };

    /**
     * Check if a role has a specific permission
     */
    public static boolean hasPermission(String role, String permission) {
        String[] permissions = getPermissionsForRole(role);
        for (String p : permissions) {
            if (p.equals(permission)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get all permissions for a role
     */
    public static String[] getPermissionsForRole(String role) {
        switch (role) {
            case ROLE_ADMIN:
                return ADMIN_PERMISSIONS;
            case ROLE_STAFF:
                return STAFF_PERMISSIONS;
            case ROLE_CUSTOMER:
                return CUSTOMER_PERMISSIONS;
            default:
                return new String[]{};
        }
    }

    /**
     * Get display name for role
     */
    public static String getDisplayName(String role) {
        switch (role) {
            case ROLE_ADMIN:
                return ROLE_ADMIN_DISPLAY;
            case ROLE_STAFF:
                return ROLE_STAFF_DISPLAY;
            case ROLE_CUSTOMER:
                return ROLE_CUSTOMER_DISPLAY;
            default:
                return role;
        }
    }

    /**
     * Check if role is admin
     */
    public static boolean isAdmin(String role) {
        return ROLE_ADMIN.equals(role);
    }

    /**
     * Check if role is staff
     */
    public static boolean isStaff(String role) {
        return ROLE_STAFF.equals(role);
    }

    /**
     * Check if role is customer
     */
    public static boolean isCustomer(String role) {
        return ROLE_CUSTOMER.equals(role);
    }

    /**
     * Check if role can access admin panel
     */
    public static boolean canAccessAdmin(String role) {
        return isAdmin(role) || isStaff(role);
    }
}
