package com.example.android;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;
import com.airbnb.lottie.LottieAnimationView;

public class SplashActivity extends AppCompatActivity {

    private LottieAnimationView lottieAnimationView;
    private boolean isNavigating = false;
    private static final int MAX_WAIT_TIME = 4000; // 4 seconds backup

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Khởi tạo SplashScreen API (nên gọi trước super.onCreate)
        SplashScreen.installSplashScreen(this);
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Áp dụng theme splash (nếu manifest chưa áp dụng đúng)
        setTheme(R.style.Theme_Android_Splash);

        lottieAnimationView = findViewById(R.id.lottieAnimationView);

        // Đảm bảo animation được chạy
        if (lottieAnimationView != null) {
            lottieAnimationView.playAnimation();
            
            lottieAnimationView.addAnimatorListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    navigateToMain();
                }
            });
        }

        // Backup: Tự động chuyển màn hình sau một khoảng thời gian nếu animation lỗi hoặc quá dài
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (!isFinishing()) {
                navigateToMain();
            }
        }, MAX_WAIT_TIME);
    }

    private synchronized void navigateToMain() {
        if (!isNavigating) {
            isNavigating = true;
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
            
            // Hiệu ứng chuyển cảnh mượt mà
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (lottieAnimationView != null) {
            lottieAnimationView.cancelAnimation();
        }
    }
}
