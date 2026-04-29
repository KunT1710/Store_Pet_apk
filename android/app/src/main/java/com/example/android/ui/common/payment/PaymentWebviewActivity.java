package com.example.android.ui.common.payment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.example.android.databinding.ActivityPaymentWebviewBinding;

public class PaymentWebviewActivity extends AppCompatActivity {

    public static final String EXTRA_URL = "extra_url";
    public static final String EXTRA_AMOUNT = "extra_amount";

    private ActivityPaymentWebviewBinding binding;
    private String paymentUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPaymentWebviewBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        paymentUrl = getIntent().getStringExtra(EXTRA_URL);
        double amount = getIntent().getDoubleExtra(EXTRA_AMOUNT, 0);

        setupToolbar();
        setupWebView();
        setupBottomBar(amount);
        setupBackPressed();
    }

    private void setupBackPressed() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (binding.webView.canGoBack()) {
                    binding.webView.goBack();
                } else {
                    setResult(RESULT_CANCELED);
                    finish();
                }
            }
        });
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void setupWebView() {
        binding.webView.getSettings().setJavaScriptEnabled(true);
        binding.webView.getSettings().setDomStorageEnabled(true);

        binding.webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                binding.layoutLoading.setVisibility(android.view.View.VISIBLE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                binding.layoutLoading.setVisibility(android.view.View.GONE);

                // Check for payment success/cancel callback
                if (url.contains("success") || url.contains("payment_success")) {
                    setResult(RESULT_OK);
                    finish();
                } else if (url.contains("cancel") || url.contains("error")) {
                    setResult(RESULT_CANCELED);
                    finish();
                }
            }
        });

        binding.webView.setWebChromeClient(new WebChromeClient());

        if (paymentUrl != null) {
            binding.webView.loadUrl(paymentUrl);
        }
    }

    private void setupBottomBar(double amount) {
        binding.tvAmount.setText(com.example.android.core.utils.CurrencyFormatter.format(amount));
        binding.btnPay.setOnClickListener(v -> {
            // Logic thanh toán nếu có
        });
    }

    public static void start(androidx.appcompat.app.AppCompatActivity activity, String url, double amount) {
        android.content.Intent intent = new android.content.Intent(activity, PaymentWebviewActivity.class);
        intent.putExtra(EXTRA_URL, url);
        intent.putExtra(EXTRA_AMOUNT, amount);
        activity.startActivityForResult(intent, 100);
    }
}
