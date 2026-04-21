package com.example.android;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.airbnb.lottie.LottieAnimationView;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;

public class SplashActivity extends AppCompatActivity {

    private LottieAnimationView lottieAnimationView;
    private static final int SPLASH_DURATION = 3000; // 3 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Set splash theme before setContentView (for smooth transition)
        setTheme(R.style.Theme_Android_Splash);
        
        setContentView(R.layout.activity_splash);

        // Initialize Lottie
        lottieAnimationView = findViewById(R.id.lottieAnimationView);
        
        // Set animation listener
        lottieAnimationView.addAnimatorListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                // Animation ended, navigate to main
                navigateToMain();
            }
        });

        // Alternative: Use Handler with delay (if animation doesn't have end listener)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (!isFinishing()) {
                navigateToMain();
            }
        }, SPLASH_DURATION);
    }

    private void navigateToMain() {
        startActivity(new Intent(SplashActivity.this, MainActivity.class));
        finish();
        
        // Add transition animation
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (lottieAnimationView != null) {
            lottieAnimationView.cancelAnimation();
        }
    }
}
