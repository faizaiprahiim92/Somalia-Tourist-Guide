package com.somalia.touristguide.ui.details;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.somalia.touristguide.ui.gallery.ImageGalleryActivity;
import com.somalia.touristguide.utils.ImageUtils;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.somalia.touristguide.R;
import com.somalia.touristguide.data.models.Category;
import com.somalia.touristguide.data.models.Destination;
import com.somalia.touristguide.data.models.VerificationStatus;
import com.somalia.touristguide.data.repositories.CategoryRepository;
import com.somalia.touristguide.data.repositories.DestinationRepository;
import com.somalia.touristguide.data.repositories.FavoritesRepository;
import com.somalia.touristguide.databinding.ActivityDestinationDetailsBinding;
import com.somalia.touristguide.ui.BaseActivity;
import com.somalia.touristguide.ui.home.DestinationCardAdapter;
import com.somalia.touristguide.utils.LocaleHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class DestinationDetailsActivity extends BaseActivity {

    public static final String EXTRA_DESTINATION_ID = "destination_id";

    private ActivityDestinationDetailsBinding binding;
    private Destination destination;
    private FavoritesRepository favoritesRepository;
    private DestinationCardAdapter relatedAdapter;

    private List<Destination> relatedItems = new ArrayList<>();
    private Set<String> favoriteIds = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDestinationDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String destinationId = getIntent().getStringExtra(EXTRA_DESTINATION_ID);
        destination = DestinationRepository.getInstance().findById(destinationId);
        if (destination == null) {
            finish();
            return;
        }

        favoritesRepository = FavoritesRepository.getInstance(this);
        bindContent();
        setUpRelated();
        setUpActions();
        observeFavorites();
    }

    private void bindContent() {
        String language = LocaleHelper.getLanguage(this);

        ImageUtils.loadDestinationImage(binding.ivHero, destination.getPrimaryImageUrl());
        binding.ivHero.setOnClickListener(v -> openGallery(0));
        if (destination.getImagesOrEmpty().size() > 1) {
            binding.tvGalleryHint.setVisibility(View.VISIBLE);
            binding.tvGalleryHint.setText(getString(R.string.details_tap_gallery));
        } else {
            binding.tvGalleryHint.setVisibility(View.GONE);
        }

        Category category = CategoryRepository.getInstance()
                .findById(destination.getCategoryId());
        binding.tvDetailCategory.setText(category != null
                ? category.getDisplayName(this)
                : destination.getType());

        binding.tvDetailName.setText(destination.getNameForLanguage(language));
        binding.tvDetailLocation.setText(getString(R.string.details_coordinates,
                destination.getCity(), destination.getRegion()));
        binding.tvDetailDescription.setText(destination.getDescriptionForLanguage(language));
        binding.tvDetailTips.setText(bulletList(destination.getTipsOrEmpty(),
                getString(R.string.details_no_tips)));
        binding.tvDetailSafety.setText(TextUtils.isEmpty(destination.getSafetyNotes())
                ? getString(R.string.details_no_safety)
                : destination.getSafetyNotes());

        String credit = destination.getPrimaryImageCredit();
        if (TextUtils.isEmpty(credit)) {
            binding.tvImageCredit.setVisibility(View.GONE);
        } else {
            binding.tvImageCredit.setVisibility(View.VISIBLE);
            binding.tvImageCredit.setText(getString(R.string.details_photo_credit, credit));
        }

        bindSource();
        bindStatus();
        bindActivities();
    }

    private void bindSource() {
        String source = destination.getSource();
        if (TextUtils.isEmpty(source)) {
            binding.tvDetailSource.setVisibility(View.GONE);
            return;
        }
        Uri uri = Uri.parse(source);
        String host = uri.getHost();
        binding.tvDetailSource.setText(getString(R.string.details_source,
                TextUtils.isEmpty(host) ? source : host));
        binding.tvDetailSource.setOnClickListener(v -> openSource(source));
        binding.tvDetailSource.setVisibility(View.VISIBLE);
    }

    private void openSource(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException exception) {
            Snackbar.make(binding.detailsScroll, R.string.error_no_app,
                    Snackbar.LENGTH_SHORT).show();
        }
    }

    private void bindStatus() {
        String status = destination.getVerificationStatus();
        if (VerificationStatus.NEEDS_REVIEW.name().equals(status)) {
            binding.tvDetailStatus.setText(R.string.status_needs_review);
            binding.tvDetailStatus.setBackgroundResource(R.drawable.bg_pill_dark);
            binding.tvDetailStatus.setTextColor(ContextCompat.getColor(this, R.color.gold_soft));
        } else if (VerificationStatus.SAFETY_WARNING.name().equals(status)) {
            binding.tvDetailStatus.setText(R.string.status_safety_warning);
            binding.tvDetailStatus.setBackgroundResource(R.drawable.bg_pill_dark);
            binding.tvDetailStatus.setTextColor(ContextCompat.getColor(this, R.color.white));
        } else if (VerificationStatus.TEMPORARILY_UNAVAILABLE.name().equals(status)) {
            binding.tvDetailStatus.setText(R.string.status_unavailable);
            binding.tvDetailStatus.setBackgroundResource(R.drawable.bg_pill_dark);
            binding.tvDetailStatus.setTextColor(ContextCompat.getColor(this,
                    R.color.on_dark_secondary));
        } else if (VerificationStatus.VERIFIED.name().equals(status)) {
            binding.tvDetailStatus.setText(R.string.status_verified);
            binding.tvDetailStatus.setBackgroundResource(R.drawable.bg_pill_gold);
            binding.tvDetailStatus.setTextColor(ContextCompat.getColor(this,
                    R.color.primary_emerald_dark));
        } else {
            binding.tvDetailStatus.setText(R.string.status_needs_review);
            binding.tvDetailStatus.setBackgroundResource(R.drawable.bg_pill_dark);
            binding.tvDetailStatus.setTextColor(ContextCompat.getColor(this, R.color.gold_soft));
        }
    }

    private void bindActivities() {
        ChipGroup group = binding.chipGroupActivities;
        group.removeAllViews();
        List<String> activities = destination.getActivitiesOrEmpty();
        if (activities.isEmpty()) {
            group.addView(createChip(getString(R.string.details_no_activities)));
            return;
        }
        for (String activity : activities) {
            group.addView(createChip(activity));
        }
    }

    private Chip createChip(String text) {
        Chip chip = new Chip(this);
        chip.setText(text);
        chip.setCheckable(false);
        chip.setClickable(false);
        chip.setEnsureMinTouchTargetSize(false);
        chip.setChipBackgroundColor(ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.surface_muted)));
        chip.setTextColor(ContextCompat.getColor(this, R.color.text_primary_light));
        chip.setChipStrokeColor(ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.divider_soft)));
        chip.setChipStrokeWidth(dp(1));
        return chip;
    }

    private void setUpRelated() {
        relatedAdapter = new DestinationCardAdapter(new DestinationCardAdapter.Listener() {
            @Override
            public void onDestinationClick(@NonNull Destination related) {
                Intent intent = new Intent(DestinationDetailsActivity.this,
                        DestinationDetailsActivity.class);
                intent.putExtra(EXTRA_DESTINATION_ID, related.getId());
                startActivity(intent);
            }

            @Override
            public void onFavoriteClick(@NonNull Destination related) {
                favoritesRepository.toggle(related.getId());
            }
        });

        binding.recyclerRelated.setLayoutManager(new LinearLayoutManager(
                this, RecyclerView.HORIZONTAL, false));
        binding.recyclerRelated.setAdapter(relatedAdapter);

        relatedItems = DestinationRepository.getInstance().getRelated(destination, 4);
        if (relatedItems.isEmpty()) {
            binding.recyclerRelated.setVisibility(View.GONE);
        } else {
            relatedAdapter.submitList(relatedItems, favoritesRepository.getFavorites().getValue());
        }
    }

    private void setUpActions() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnShare.setOnClickListener(v -> shareDestination());
        binding.btnFavorite.setOnClickListener(v -> {
            boolean wasFavorite = favoritesRepository.isFavorite(destination.getId());
            favoritesRepository.toggle(destination.getId());
            Snackbar.make(binding.detailsScroll,
                    wasFavorite ? R.string.details_removed_favorite
                            : R.string.details_added_favorite,
                    Snackbar.LENGTH_SHORT).show();
        });
        binding.btnOpenMaps.setOnClickListener(v -> openInMaps());
    }

    private void observeFavorites() {
        favoritesRepository.getFavorites().observe(this, ids -> {
            favoriteIds = ids == null ? new HashSet<>() : new HashSet<>(ids);
            updateFavoriteIcon();
            if (!relatedItems.isEmpty()) {
                relatedAdapter.submitList(relatedItems, favoriteIds);
            }
        });
    }

    private void updateFavoriteIcon() {
        boolean favorite = favoriteIds.contains(destination.getId());
        binding.btnFavorite.setImageResource(favorite
                ? R.drawable.ic_favorite_filled
                : R.drawable.ic_favorite);
        binding.btnFavorite.setImageTintList(ColorStateList.valueOf(
                ContextCompat.getColor(this, favorite ? R.color.accent_gold : R.color.white)));
        binding.btnFavorite.setContentDescription(getString(favorite
                ? R.string.cd_favorite_remove
                : R.string.cd_favorite_save));
    }

    private void shareDestination() {
        String text = getString(R.string.details_share_text,
                destination.getNameForLanguage(LocaleHelper.getLanguage(this)));
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(intent, getString(R.string.action_share)));
    }

    private void openGallery(int startIndex) {
        List<String> images = destination.getImagesOrEmpty();
        if (images.isEmpty()) return;
        ArrayList<String> urls = new ArrayList<>(images);
        ArrayList<String> credits = new ArrayList<>();
        for (int i = 0; i < urls.size(); i++) {
            String credit = destination.getImageCreditAt(i);
            credits.add(credit == null ? "" : credit);
        }
        Intent intent = new Intent(this, ImageGalleryActivity.class);
        intent.putStringArrayListExtra(ImageGalleryActivity.EXTRA_IMAGE_URLS, urls);
        intent.putStringArrayListExtra(ImageGalleryActivity.EXTRA_IMAGE_CREDITS, credits);
        intent.putExtra(ImageGalleryActivity.EXTRA_START_INDEX, startIndex);
        intent.putExtra(ImageGalleryActivity.EXTRA_TITLE, destination.getNameEn());
        startActivity(intent);
    }

    private void openInMaps() {
        String coordinates = destination.getLatitude() + "," + destination.getLongitude();
        Uri geoUri = Uri.parse("geo:" + coordinates + "?q=" + coordinates
                + "(" + Uri.encode(destination.getNameEn()) + ")");
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, geoUri));
        } catch (ActivityNotFoundException exception) {
            Uri webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query="
                    + coordinates);
            startActivity(new Intent(Intent.ACTION_VIEW, webUri));
        }
    }

    private String bulletList(List<String> items, String fallback) {
        if (items == null || items.isEmpty()) return fallback;
        return "• " + TextUtils.join("\n• ", items);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
