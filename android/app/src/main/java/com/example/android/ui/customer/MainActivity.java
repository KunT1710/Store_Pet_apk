package com.example.android.ui.customer;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.android.R;
import com.example.android.core.session.SessionManager;
import com.example.android.databinding.ActivityMainBinding;
import com.example.android.navigation.CustomerNavigator;
import com.example.android.ui.auth.AuthActivity;
import com.example.android.ui.customer.fragments.CartFragment;
import com.example.android.ui.customer.fragments.HomeFragment;
import com.example.android.ui.customer.fragments.ProductListFragment;
import com.example.android.ui.customer.fragments.ProfileFragment;
import com.example.android.ui.customer.fragments.ServiceListFragment;

/**
 * Main Activity for Customer
 * Handles customer navigation with bottom navigation bar
 */
public class MainActivity extends AppCompatActivity implements SessionManager.Provider {

    private ActivityMainBinding binding;
    private SessionManager sessionManager;
    private CustomerNavigator customerNavigator;
    private String currentMode = MODE_GUEST;

    public static final String MODE_GUEST = "GUEST";
    public static final String MODE_LOGGED_IN = "LOGGED_IN";

    private Runnable pendingLoginCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize session manager
        SessionManager.init(this);
        this.sessionManager = SessionManager.getInstance();
        this.customerNavigator = CustomerNavigator.getInstance();
        customerNavigator.init(this, getSupportFragmentManager());

        // Get mode from intent
        currentMode = getIntent().getStringExtra("MODE");
        if (currentMode == null) {
            currentMode = sessionManager.isLoggedIn() ? MODE_LOGGED_IN : MODE_GUEST;
        }

        setupBottomNavigation();
        setupListeners();
        setupBackPressed();

        // Load default fragment
        if (savedInstanceState == null) {
            replaceFragment(new HomeFragment(), false);
            updateUIForMode();
        }
    }

    private void setupBottomNavigation() {
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                replaceFragment(new HomeFragment(), false);
                return true;
            } else if (itemId == R.id.nav_shop) {
                replaceFragment(new ProductListFragment(), false);
                return true;
            } else if (itemId == R.id.nav_services) {
                replaceFragment(new ServiceListFragment(), false);
                return true;
            } else if (itemId == R.id.nav_cart) {
                if (!sessionManager.isLoggedIn()) {
                    showLoginRequired();
                    return false;
                }
                replaceFragment(new CartFragment(), false);
                return true;
            } else if (itemId == R.id.nav_profile) {
                if (!sessionManager.isLoggedIn()) {
                    showLoginRequired();
                    return false;
                }
                replaceFragment(new ProfileFragment(), false);
                return true;
            }

            return false;
        });
    }

    private void setupListeners() {
        // Additional listeners if needed
    }

    /**
     * Thay thế fragment hiện tại
     * @param fragment Fragment mới
     * @param addToBackStack Có lưu vào backstack không
     */
    public void replaceFragment(Fragment fragment, boolean addToBackStack) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragmentContainer, fragment);
        if (addToBackStack) {
            transaction.addToBackStack(null);
        }
        transaction.commit();
    }

    private void updateUIForMode() {
        if (MODE_LOGGED_IN.equals(currentMode)) {
            binding.bottomNav.getMenu().findItem(R.id.nav_profile).setTitle(R.string.profile);
        } else {
            binding.bottomNav.getMenu().findItem(R.id.nav_profile).setTitle(R.string.login);
        }
    }

    private void showLoginRequired() {
        new AlertDialog.Builder(this)
            .setTitle(R.string.login_required)
            .setMessage(R.string.login_required_message)
            .setPositiveButton(R.string.login, (dialog, which) -> {
                navigateToLogin();
            })
            .setNegativeButton(R.string.cancel, null)
            .show();
    }

    public void showLoginScreen() {
        replaceFragment(new com.example.android.ui.auth.login.LoginFragment(), true);
    }

    public void showRegisterScreen() {
        replaceFragment(new com.example.android.ui.auth.register.RegisterFragment(), true);
    }

    public void onLoginSuccess() {
        currentMode = MODE_LOGGED_IN;
        this.sessionManager = SessionManager.getInstance();
        this.customerNavigator = CustomerNavigator.getInstance();

        binding.bottomNav.setSelectedItemId(R.id.nav_profile);
        updateUIForMode();

        Toast.makeText(this, R.string.login_success, Toast.LENGTH_SHORT).show();

        if (pendingLoginCallback != null) {
            pendingLoginCallback.run();
            pendingLoginCallback = null;
        }
    }

    public void onLogout() {
        currentMode = MODE_GUEST;
        sessionManager.logout();

        binding.bottomNav.setSelectedItemId(R.id.nav_home);
        updateUIForMode();

        Toast.makeText(this, R.string.logout_success, Toast.LENGTH_SHORT).show();
    }

    public boolean isLoggedIn() {
        return sessionManager != null && sessionManager.isLoggedIn();
    }

    public boolean isCustomer() {
        return sessionManager != null && sessionManager.isCustomer();
    }

    public void requireLogin(Runnable onLoginSuccess) {
        if (sessionManager.isLoggedIn()) {
            onLoginSuccess.run();
        } else {
            showLoginScreen();
            pendingLoginCallback = onLoginSuccess;
        }
    }

    public void requireLogin(Runnable onLoginSuccess, Runnable onCancel) {
        if (sessionManager.isLoggedIn()) {
            onLoginSuccess.run();
        } else {
            new AlertDialog.Builder(this)
                .setTitle(R.string.login_required)
                .setMessage(R.string.login_required_message)
                .setPositiveButton(R.string.login, (dialog, which) -> {
                    showLoginScreen();
                    pendingLoginCallback = onLoginSuccess;
                })
                .setNegativeButton(R.string.cancel, (dialog, which) -> {
                    if (onCancel != null) onCancel.run();
                })
                .show();
        }
    }

    @Override
    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public void navigateToLogin() {
        Intent intent = new Intent(this, AuthActivity.class);
        startActivity(intent);
    }

    private void setupBackPressed() {
        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                    getSupportFragmentManager().popBackStack();
                } else if (binding.bottomNav.getSelectedItemId() != R.id.nav_home) {
                    binding.bottomNav.setSelectedItemId(R.id.nav_home);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    // ============ Cart Management ============

    private int cartItemCount = 0;

    public void updateCartBadge(int count) {
        this.cartItemCount = count;
        invalidateOptionsMenu();
    }

    public int getCartItemCount() {
        return cartItemCount;
    }

    public void addToCart(Runnable onSuccess) {
        if (sessionManager.isLoggedIn()) {
            onSuccess.run();
        } else {
            requireLogin(onSuccess);
        }
    }
}
