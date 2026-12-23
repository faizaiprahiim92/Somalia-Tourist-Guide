package com.somalia.touristguide.ui.gallery;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.viewpager2.widget.ViewPager2;

import com.somalia.touristguide.databinding.ActivityImageGalleryBinding;
import com.somalia.touristguide.ui.BaseActivity;

import java.util.ArrayList;

public class ImageGalleryActivity extends BaseActivity {

    public static final String EXTRA_IMAGE_URLS = "extra_image_urls";
    public static final String EXTRA_IMAGE_CREDITS = "extra_image_credits";
    public static final String EXTRA_START_INDEX = "extra_start_index";
    public static final String EXTRA_TITLE = "extra_title";

    private ActivityImageGalleryBinding binding;
    private ArrayList<String> imageUrls = new ArrayList<>();
    private ArrayList<String> imageCredits = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityImageGalleryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getIntent().getStringArrayListExtra(EXTRA_IMAGE_URLS) != null) {
            imageUrls = getIntent().getStringArrayListExtra(EXTRA_IMAGE_URLS);
        }
        if (getIntent().getStringArrayListExtra(EXTRA_IMAGE_CREDITS) != null) {
            imageCredits = getIntent().getStringArrayListExtra(EXTRA_IMAGE_CREDITS);
        }
        int startIndex = getIntent().getIntExtra(EXTRA_START_INDEX, 0);
        if (imageUrls.isEmpty()) {
            finish();
            return;
        }
        if (startIndex < 0 || startIndex >= imageUrls.size()) startIndex = 0;

        ImageGalleryAdapter adapter = new ImageGalleryAdapter(null);
        adapter.submit(imageUrls, imageCredits);
        binding.galleryViewPager.setAdapter(adapter);
        binding.galleryViewPager.setCurrentItem(startIndex, false);
        binding.galleryViewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateCaption(position);
            }
        });

        binding.btnGalleryBack.setOnClickListener(v -> finish());
        updateCaption(startIndex);
    }

    private void updateCaption(int position) {
        binding.tvGalleryCounter.setText((position + 1) + " / " + imageUrls.size());
        String credit = "";
        if (imageCredits != null && position < imageCredits.size()) {
            credit = imageCredits.get(position);
        }
        if (TextUtils.isEmpty(credit)) {
            binding.tvGalleryCredit.setVisibility(View.GONE);
        } else {
            binding.tvGalleryCredit.setVisibility(View.VISIBLE);
            binding.tvGalleryCredit.setText(credit);
        }
    }
}
