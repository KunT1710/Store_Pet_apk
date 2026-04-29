package com.example.android.ui.splash;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.android.core.constants.RoleConstants;
import com.example.android.databinding.ActivitySplashBinding;
import com.example.android.ui.admin.AdminMainActivity;
import com.example.android.ui.auth.AuthActivity;
import com.example.android.ui.customer.MainActivity;

/**
 * Splash Activity - App entry point
 * Handles initialization and navigates based on login state
 */
@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    private ActivitySplashBinding binding;
    private SplashViewModel viewModel;
    private static final long SPLASH_DELAY = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(SplashViewModel.class);

        playAnimations();
        observeNavigation();
        viewModel.initialize();
    }

    private void playAnimations() {
        Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
        Animation slideUp = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left);

        if (binding != null) {
            if (binding.ivLogo != null) {
                binding.ivLogo.startAnimation(fadeIn);
            }
            if (binding.tvAppName != null) {
                binding.tvAppName.startAnimation(slideUp);
            }
            if (binding.tvSlogan != null) {
                binding.tvSlogan.startAnimation(slideUp);
            }
            if (binding.progressBar != null) {
                binding.progressBar.startAnimation(fadeIn);
            }
        }
    }

    private void observeNavigation() {
        viewModel.getNavigationState().observe(this, state -> {
            if (state == null) return;

            navigateToNextScreen(state.destination, state.isLoggedIn());
        });
    }

    private void navigateToNextScreen(String destination, boolean isLoggedIn) {
        binding.getRoot().postDelayed(() -> {
            if (isFinishing()) return;

            Intent intent;

            switch (destination) {
                case SplashViewModel.DEST_ADMIN:
                    intent = new Intent(SplashActivity.this, AdminMainActivity.class);
                    break;
                case SplashViewModel.DEST_CUSTOMER:
                    intent = new Intent(SplashActivity.this, MainActivity.class);
                    intent.putExtra("MODE", "LOGGED_IN");
                    break;
                case SplashViewModel.DEST_GUEST:
                    intent = new Intent(SplashActivity.this, MainActivity.class);
                    intent.putExtra("MODE", "GUEST");
                    break;
                case SplashViewModel.DEST_LOGIN:
                default:
                    intent = new Intent(SplashActivity.this, AuthActivity.class);
                    break;
            }

            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, SPLASH_DELAY);
    }
}
