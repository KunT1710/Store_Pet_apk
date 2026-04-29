package com.example.android.ui.common.image;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.android.R;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

public class ImageViewerActivity extends AppCompatActivity {

    public static final String EXTRA_IMAGES = "extra_images";
    public static final String EXTRA_POSITION = "extra_position";

    private ViewPager2 viewPager;
    private TabLayout indicator;
    private TextView tvCounter;
    private ProgressBar progressLoading;

    private ImagePagerAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_viewer);

        initViews();
        setupListeners();
        loadData();
    }

    private void initViews() {
        viewPager = findViewById(R.id.viewPager);
        indicator = findViewById(R.id.indicator);
        tvCounter = findViewById(R.id.tvCounter);
        progressLoading = findViewById(R.id.progressLoading);
    }

    private void setupListeners() {
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        findViewById(R.id.ivShare).setOnClickListener(v -> shareImage());
    }

    private void loadData() {
        Intent intent = getIntent();
        List<String> images = intent.getStringArrayListExtra(EXTRA_IMAGES);
        int position = intent.getIntExtra(EXTRA_POSITION, 0);

        if (images == null || images.isEmpty()) {
            finish();
            return;
        }

        adapter = new ImagePagerAdapter(images);
        viewPager.setAdapter(adapter);
        viewPager.setCurrentItem(position, false);

        // Setup indicator
        new TabLayoutMediator(indicator, viewPager, (tab, position1) -> {}).attach();

        // Update counter
        updateCounter(position, images.size());
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int pos) {
                updateCounter(pos, images.size());
            }
        });
    }

    private void updateCounter(int position, int total) {
        tvCounter.setText((position + 1) + " / " + total);
    }

    private void shareImage() {
        int currentPosition = viewPager.getCurrentItem();
        if (adapter != null && currentPosition < adapter.getItemCount()) {
            String imageUrl = adapter.getImageUrl(currentPosition);
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, imageUrl);
            startActivity(Intent.createChooser(shareIntent, "Chia sẻ qua"));
        }
    }

    public static void start(AppCompatActivity activity, ArrayList<String> images, int position) {
        Intent intent = new Intent(activity, ImageViewerActivity.class);
        intent.putStringArrayListExtra(EXTRA_IMAGES, images);
        intent.putExtra(EXTRA_POSITION, position);
        activity.startActivity(intent);
    }
}
