package com.example.android.core.constants;

public class ApiConstants {

    // Base URL - Thay đổi theo server thực tế
    public static final String BASE_URL = "http://10.0.2.2:5000/api/"; // Emulator localhost
    // public static final String BASE_URL = "http://YOUR_IP:5000/api/"; // Device/Real device

    // Date format
    public static final String DATE_FORMAT_ISO = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";

    // API Endpoints - Auth
    public static final String AUTH_LOGIN = "auth/login";
    public static final String AUTH_REGISTER = "auth/register";
    public static final String AUTH_LOGOUT = "auth/logout";
    public static final String AUTH_REFRESH_TOKEN = "auth/refresh-token";
    public static final String AUTH_FORGOT_PASSWORD = "auth/forgot-password";
    public static final String AUTH_RESET_PASSWORD = "auth/reset-password";
    public static final String AUTH_CHANGE_PASSWORD = "auth/change-password";
    public static final String AUTH_ME = "auth/me";

    // API Endpoints - User
    public static final String USERS = "users";
    public static final String USERS_PROFILE = "users/profile";
    public static final String CUSTOMERS = "customers";
    public static final String STAFF = "staff";

    // API Endpoints - Pet
    public static final String PETS = "pets";
    public static final String PET_TYPES = "pet-types";
    public static final String PET_BREEDS = "pet-breeds";

    // API Endpoints - Product
    public static final String PRODUCTS = "products";
    public static final String PRODUCT_CATEGORIES = "product-categories";
    public static final String PRODUCTS_SEARCH = "products/search";
    public static final String PRODUCTS_FEATURED = "products/featured";
    public static final String PRODUCTS_BEST_SELLING = "products/best-selling";

    // API Endpoints - Service
    public static final String SERVICES = "services";
    public static final String SERVICE_CATEGORIES = "service-categories";
    public static final String SERVICE_PRICES = "service-prices";

    // API Endpoints - Appointment
    public static final String APPOINTMENTS = "appointments";
    public static final String APPOINTMENTS_AVAILABLE_SLOTS = "appointments/available-slots";
    public static final String APPOINTMENTS_STAFF = "appointments/staff";

    // API Endpoints - Order
    public static final String ORDERS = "orders";
    public static final String ORDERS_STATUS = "orders/status";
    public static final String ORDERS_STATS = "orders/stats";

    // API Endpoints - Promotion
    public static final String PROMOTIONS = "promotions";
    public static final String PROMOTIONS_ACTIVE = "promotions/active";
    public static final String PROMOTIONS_MY = "promotions/my";

    // API Endpoints - Review
    public static final String REVIEWS = "reviews";
    public static final String REVIEWS_PRODUCT = "reviews/product";
    public static final String REVIEWS_SERVICE = "reviews/service";

    // API Endpoints - Dashboard
    public static final String DASHBOARD = "dashboard";
    public static final String DASHBOARD_STATS = "dashboard/stats";
    public static final String DASHBOARD_REVENUE = "dashboard/revenue";
    public static final String DASHBOARD_TOP_PRODUCTS = "dashboard/top-products";
    public static final String DASHBOARD_TOP_SERVICES = "dashboard/top-services";

    // API Endpoints - Upload
    public static final String UPLOAD_IMAGE = "upload/image";
    public static final String UPLOAD_AVATAR = "upload/avatar";

    // Timeouts (milliseconds)
    public static final int CONNECT_TIMEOUT = 30_000;
    public static final int READ_TIMEOUT = 30_000;
    public static final int WRITE_TIMEOUT = 30_000;

    // Headers
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String HEADER_CONTENT_TYPE = "Content-Type";
    public static final String HEADER_ACCEPT = "Accept";
    public static final String HEADER_LANGUAGE = "Accept-Language";

    // Content Types
    public static final String CONTENT_TYPE_JSON = "application/json";
    public static final String CONTENT_TYPE_FORM = "multipart/form-data";

    // Pagination
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    // Error Codes
    public static final int ERROR_NETWORK = -1;
    public static final int ERROR_TIMEOUT = -2;
    public static final int ERROR_PARSE = -3;
    public static final int ERROR_UNKNOWN = -4;
    public static final int ERROR_UNAUTHORIZED = 401;
    public static final int ERROR_FORBIDDEN = 403;
    public static final int ERROR_NOT_FOUND = 404;
    public static final int ERROR_SERVER = 500;

    // Date format constants
    public static final String DATE_FORMAT_SHORT = "dd/MM/yyyy";
    public static final String DATE_FORMAT_LONG = "dd MMMM yyyy";
    public static final String TIME_FORMAT = "HH:mm";
}
