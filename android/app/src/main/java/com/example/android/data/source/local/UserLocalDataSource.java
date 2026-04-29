package com.example.android.data.source.local;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.android.core.constants.AppConstants;
import com.example.android.data.model.common.DropdownItem;
import com.example.android.data.model.product.ProductCategory;
import com.example.android.data.model.service.ServiceCategory;
import com.example.android.data.model.pet.PetType;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Local data source for user preferences and cached data
 */
public class UserLocalDataSource {

    private static UserLocalDataSource instance;
    private final SharedPreferences prefs;
    private final Gson gson;

    private UserLocalDataSource(Context context) {
        this.prefs = context.getSharedPreferences(AppConstants.PREFS_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new UserLocalDataSource(context);
        }
    }

    public static UserLocalDataSource getInstance() {
        if (instance == null) {
            throw new IllegalStateException("UserLocalDataSource not initialized. Call init(Context) first.");
        }
        return instance;
    }

    // ============ App Settings ============

    public void saveDarkMode(boolean enabled) {
        prefs.edit().putBoolean(AppConstants.PREFS_DARK_MODE, enabled).apply();
    }

    public boolean isDarkModeEnabled() {
        return prefs.getBoolean(AppConstants.PREFS_DARK_MODE, false);
    }

    public void saveNotificationsEnabled(boolean enabled) {
        prefs.edit().putBoolean(AppConstants.PREFS_NOTIFICATION_ENABLED, enabled).apply();
    }

    public boolean isNotificationsEnabled() {
        return prefs.getBoolean(AppConstants.PREFS_NOTIFICATION_ENABLED, true);
    }

    public void saveLanguage(String languageCode) {
        prefs.edit().putString(AppConstants.PREFS_LANGUAGE, languageCode).apply();
    }

    public String getLanguage() {
        return prefs.getString(AppConstants.PREFS_LANGUAGE, "vi");
    }

    public boolean isFirstLaunch() {
        return prefs.getBoolean(AppConstants.PREFS_FIRST_LAUNCH, true);
    }

    public void setFirstLaunchCompleted() {
        prefs.edit().putBoolean(AppConstants.PREFS_FIRST_LAUNCH, false).apply();
    }

    // ============ Cached Data ============

    public <T> void cacheData(String key, T data) {
        String json = gson.toJson(data);
        prefs.edit().putString(key, json).apply();
    }

    public <T> T getCachedData(String key, Class<T> classOfT) {
        String json = prefs.getString(key, null);
        if (json == null) return null;
        return gson.fromJson(json, classOfT);
    }

    public <T> List<T> getCachedList(String key, Class<T> classOfT) {
        String json = prefs.getString(key, null);
        if (json == null) return new ArrayList<>();
        Type listType = TypeToken.getParameterized(List.class, classOfT).getType();
        return gson.fromJson(json, listType);
    }

    public void removeCachedData(String key) {
        prefs.edit().remove(key).apply();
    }

    public void clearAllCache() {
        prefs.edit().clear().apply();
    }

    // ============ Search History ============

    private static final String KEY_SEARCH_HISTORY = "search_history";
    private static final int MAX_SEARCH_HISTORY = 10;

    public List<String> getSearchHistory() {
        Set<String> set = prefs.getStringSet(KEY_SEARCH_HISTORY, new HashSet<>());
        return new ArrayList<>(set);
    }

    public void addSearchQuery(String query) {
        if (query == null || query.trim().isEmpty()) return;

        Set<String> history = new HashSet<>(getSearchHistory());
        history.remove(query);
        List<String> list = new ArrayList<>(history);
        list.add(0, query);

        if (list.size() > MAX_SEARCH_HISTORY) {
            list = list.subList(0, MAX_SEARCH_HISTORY);
        }

        prefs.edit().putStringSet(KEY_SEARCH_HISTORY, new HashSet<>(list)).apply();
    }

    public void removeSearchQuery(String query) {
        Set<String> history = new HashSet<>(getSearchHistory());
        history.remove(query);
        prefs.edit().putStringSet(KEY_SEARCH_HISTORY, history).apply();
    }

    public void clearSearchHistory() {
        prefs.edit().remove(KEY_SEARCH_HISTORY).apply();
    }

    // ============ Cached Categories ============

    private static final String KEY_PRODUCT_CATEGORIES = "cached_product_categories";
    private static final String KEY_SERVICE_CATEGORIES = "cached_service_categories";
    private static final String KEY_PET_TYPES = "cached_pet_types";

    public void cacheProductCategories(List<ProductCategory> categories) {
        cacheData(KEY_PRODUCT_CATEGORIES, categories);
    }

    public List<ProductCategory> getCachedProductCategories() {
        return getCachedList(KEY_PRODUCT_CATEGORIES, ProductCategory.class);
    }

    public void cacheServiceCategories(List<ServiceCategory> categories) {
        cacheData(KEY_SERVICE_CATEGORIES, categories);
    }

    public List<ServiceCategory> getCachedServiceCategories() {
        return getCachedList(KEY_SERVICE_CATEGORIES, ServiceCategory.class);
    }

    public void cachePetTypes(List<PetType> petTypes) {
        cacheData(KEY_PET_TYPES, petTypes);
    }

    public List<PetType> getCachedPetTypes() {
        return getCachedList(KEY_PET_TYPES, PetType.class);
    }

    // ============ Recently Viewed ============

    private static final String KEY_RECENTLY_VIEWED_PRODUCTS = "recently_viewed_products";
    private static final int MAX_RECENT_ITEMS = 20;

    public List<String> getRecentlyViewedProductIds() {
        return getCachedList(KEY_RECENTLY_VIEWED_PRODUCTS, String.class);
    }

    public void addRecentlyViewedProduct(String productId) {
        List<String> ids = new ArrayList<>(getRecentlyViewedProductIds());
        ids.remove(productId);
        ids.add(0, productId);
        if (ids.size() > MAX_RECENT_ITEMS) {
            ids = ids.subList(0, MAX_RECENT_ITEMS);
        }
        cacheData(KEY_RECENTLY_VIEWED_PRODUCTS, ids);
    }

    public void clearRecentlyViewedProducts() {
        removeCachedData(KEY_RECENTLY_VIEWED_PRODUCTS);
    }

    // ============ Favorite Items ============

    private static final String KEY_FAVORITE_PRODUCTS = "favorite_products";

    public List<String> getFavoriteProductIds() {
        return getCachedList(KEY_FAVORITE_PRODUCTS, String.class);
    }

    public void addFavoriteProduct(String productId) {
        List<String> ids = getFavoriteProductIds();
        if (!ids.contains(productId)) {
            ids.add(productId);
            cacheData(KEY_FAVORITE_PRODUCTS, ids);
        }
    }

    public void removeFavoriteProduct(String productId) {
        List<String> ids = new ArrayList<>(getFavoriteProductIds());
        ids.remove(productId);
        cacheData(KEY_FAVORITE_PRODUCTS, ids);
    }

    public boolean isFavoriteProduct(String productId) {
        return getFavoriteProductIds().contains(productId);
    }

    public void clearFavorites() {
        removeCachedData(KEY_FAVORITE_PRODUCTS);
    }
}
