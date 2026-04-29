package com.example.android.core.network;

import android.content.Context;

import com.example.android.core.constants.ApiConstants;
import com.example.android.core.session.TokenManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Retrofit client singleton class for API communication
 */
public class RetrofitClient {

    private static volatile RetrofitClient instance;
    private final Retrofit retrofit;
    private final ApiService apiService;
    private final OkHttpClient okHttpClient;

    private RetrofitClient(Context context) {
        // Initialize TokenManager
        TokenManager.init(context.getApplicationContext());

        // Configure Gson
        Gson gson = new GsonBuilder()
                .setDateFormat(ApiConstants.DATE_FORMAT_ISO)
                .setLenient()
                .create();

        // Configure logging interceptor
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        // Build OkHttpClient
        okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(ApiConstants.CONNECT_TIMEOUT, TimeUnit.MILLISECONDS)
                .readTimeout(ApiConstants.READ_TIMEOUT, TimeUnit.MILLISECONDS)
                .writeTimeout(ApiConstants.WRITE_TIMEOUT, TimeUnit.MILLISECONDS)
                .addInterceptor(loggingInterceptor)
                .addInterceptor(new AuthInterceptor())
                .retryOnConnectionFailure(true)
                .build();

        // Build Retrofit
        retrofit = new Retrofit.Builder()
                .baseUrl(ApiConstants.BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();

        // Create API service
        apiService = retrofit.create(ApiService.class);
    }

    /**
     * Initialize RetrofitClient (call once in Application class)
     */
    public static synchronized void init(Context context) {
        if (instance == null) {
            synchronized (RetrofitClient.class) {
                if (instance == null) {
                    instance = new RetrofitClient(context);
                }
            }
        }
    }

    /**
     * Get singleton instance
     */
    public static RetrofitClient getInstance() {
        if (instance == null) {
            throw new IllegalStateException("RetrofitClient not initialized. Call init(Context) first.");
        }
        return instance;
    }

    /**
     * Get Retrofit instance
     */
    public Retrofit getRetrofit() {
        return retrofit;
    }

    /**
     * Get OkHttpClient instance
     */
    public OkHttpClient getOkHttpClient() {
        return okHttpClient;
    }

    /**
     * Get ApiService instance
     */
    public ApiService getApiService() {
        return apiService;
    }

    /**
     * Create a new ApiService instance (for different base URLs if needed)
     */
    public <T> T createService(Class<T> serviceClass) {
        return retrofit.create(serviceClass);
    }

    /**
     * Create a new Retrofit instance with custom configuration
     */
    public Retrofit createNewRetrofit(String baseUrl) {
        return new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    /**
     * Get Gson instance
     */
    public Gson getGson() {
        return new GsonBuilder()
                .setDateFormat(ApiConstants.DATE_FORMAT_ISO)
                .setLenient()
                .create();
    }

    /**
     * Get current base URL
     */
    public String getBaseUrl() {
        return ApiConstants.BASE_URL;
    }

    /**
     * Check if client is initialized
     */
    public static boolean isInitialized() {
        return instance != null;
    }
}
