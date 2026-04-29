package com.example.android;

import android.app.Application;

import com.example.android.core.network.RetrofitClient;

/**
 * Application class - khởi tạo toàn cục
 */
public class StorePetApp extends Application {

    private static StorePetApp instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        
        // Initialize API Client
        RetrofitClient.init(this);
    }

    public static StorePetApp getInstance() {
        return instance;
    }
}
