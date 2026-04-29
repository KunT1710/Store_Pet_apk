package com.example.android.core.constants;

public class AppConstants {

    // App Info
    public static final String APP_NAME = "StorePet";
    public static final String APP_VERSION = "1.0.0";

    // SharedPreferences Keys
    public static final String PREFS_NAME = "store_pet_prefs";
    public static final String PREFS_TOKEN = "auth_token";
    public static final String PREFS_REFRESH_TOKEN = "refresh_token";
    public static final String PREFS_USER_ID = "user_id";
    public static final String PREFS_USER_ROLE = "user_role";
    public static final String PREFS_USER_NAME = "user_name";
    public static final String PREFS_USER_EMAIL = "user_email";
    public static final String PREFS_USER_AVATAR = "user_avatar";
    public static final String PREFS_IS_LOGGED_IN = "is_logged_in";
    public static final String PREFS_FIRST_LAUNCH = "first_launch";
    public static final String PREFS_NOTIFICATION_ENABLED = "notification_enabled";
    public static final String PREFS_DARK_MODE = "dark_mode";
    public static final String PREFS_LANGUAGE = "language";

    // Intent/Bundle Keys
    public static final String KEY_USER = "user";
    public static final String KEY_TOKEN = "token";
    public static final String KEY_ROLE = "role";
    public static final String KEY_FROM_NOTIFICATION = "from_notification";

    // Request Codes
    public static final int REQUEST_LOGIN = 1001;
    public static final int REQUEST_REGISTER = 1002;
    public static final int REQUEST_PERMISSION_CAMERA = 2001;
    public static final int REQUEST_PERMISSION_STORAGE = 2002;
    public static final int REQUEST_PERMISSION_LOCATION = 2003;
    public static final int REQUEST_IMAGE_PICKER = 3001;
    public static final int REQUEST_CAMERA = 3002;

    // Result Codes
    public static final int RESULT_SUCCESS = 1;
    public static final int RESULT_CANCELLED = 0;
    public static final int RESULT_ERROR = -1;

    // Date/Time Formats
    public static final String DATE_FORMAT_FULL = "dd/MM/yyyy HH:mm:ss";
    public static final String DATE_FORMAT_SHORT = "dd/MM/yyyy";
    public static final String DATE_FORMAT_TIME = "HH:mm";
    public static final String DATE_FORMAT_ISO = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
    public static final String DATE_FORMAT_DISPLAY = "dd MMM yyyy";
    public static final String DATE_FORMAT_MONTH_YEAR = "MMM yyyy";

    // Animation Durations (ms)
    public static final int ANIMATION_SHORT = 150;
    public static final int ANIMATION_MEDIUM = 300;
    public static final int ANIMATION_LONG = 500;

    // UI Constants
    public static final int CORNER_RADIUS_SMALL = 4;
    public static final int CORNER_RADIUS_MEDIUM = 8;
    public static final int CORNER_RADIUS_LARGE = 16;
    public static final int CORNER_RADIUS_ROUND = 24;

    public static final int ELEVATION_LOW = 2;
    public static final int ELEVATION_MEDIUM = 4;
    public static final int ELEVATION_HIGH = 8;

    // Validation Limits
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MAX_PASSWORD_LENGTH = 50;
    public static final int MIN_NAME_LENGTH = 2;
    public static final int MAX_NAME_LENGTH = 100;
    public static final int PHONE_LENGTH = 10;
    public static final int MAX_BIO_LENGTH = 500;

    // Image Constraints
    public static final int MAX_IMAGE_SIZE = 5 * 1024 * 1024; // 5MB
    public static final int IMAGE_COMPRESSION_QUALITY = 80;
    public static final int THUMBNAIL_SIZE = 200;
    public static final int AVATAR_SIZE = 400;

    // Pagination
    public static final int PAGE_SIZE_DEFAULT = 20;
    public static final int PAGE_SIZE_LARGE = 50;

    // Cache
    public static final long CACHE_EXPIRY_SHORT = 5 * 60 * 1000; // 5 minutes
    public static final long CACHE_EXPIRY_MEDIUM = 30 * 60 * 1000; // 30 minutes
    public static final long CACHE_EXPIRY_LONG = 24 * 60 * 60 * 1000; // 24 hours

    // Notification
    public static final String CHANNEL_ID_DEFAULT = "store_pet_default";
    public static final String CHANNEL_ID_ORDER = "store_pet_order";
    public static final String CHANNEL_ID_PROMOTION = "store_pet_promotion";
    public static final String CHANNEL_ID_APPOINTMENT = "store_pet_appointment";

    // Payment Methods
    public static final String PAYMENT_CASH = "cash";
    public static final String PAYMENT_CARD = "card";
    public static final String PAYMENT_VNPAY = "vnpay";
    public static final String PAYMENT_WALLET = "wallet";

    // Order Status
    public static final String ORDER_PENDING = "pending";
    public static final String ORDER_CONFIRMED = "confirmed";
    public static final String ORDER_PROCESSING = "processing";
    public static final String ORDER_SHIPPING = "shipping";
    public static final String ORDER_DELIVERED = "delivered";
    public static final String ORDER_CANCELLED = "cancelled";
    public static final String ORDER_REFUNDED = "refunded";

    // Appointment Status
    public static final String APPOINTMENT_PENDING = "pending";
    public static final String APPOINTMENT_CONFIRMED = "confirmed";
    public static final String APPOINTMENT_COMPLETED = "completed";
    public static final String APPOINTMENT_CANCELLED = "cancelled";
    public static final String APPOINTMENT_NO_SHOW = "no_show";

    // Pet Types
    public static final String PET_DOG = "dog";
    public static final String PET_CAT = "cat";
    public static final String PET_BIRD = "bird";
    public static final String PET_FISH = "fish";
    public static final String PET_OTHER = "other";

    // Membership Tiers
    public static final String MEMBER_BRONZE = "bronze";
    public static final String MEMBER_SILVER = "silver";
    public static final String MEMBER_GOLD = "gold";
    public static final String MEMBER_PLATINUM = "platinum";
}
