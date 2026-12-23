package com.somalia.touristguide.ui.places;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.snackbar.Snackbar;
import com.somalia.touristguide.R;
import com.somalia.touristguide.data.models.VerificationStatus;
import com.somalia.touristguide.data.models.Venue;
import com.somalia.touristguide.data.repositories.FavoritesRepository;
import com.somalia.touristguide.data.repositories.VenueRepository;
import com.somalia.touristguide.databinding.ActivityVenueDetailsBinding;
import com.somalia.touristguide.ui.BaseActivity;
import com.somalia.touristguide.utils.ImageUtils;
import com.somalia.touristguide.utils.LocaleHelper;

import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;

public class VenueDetailsActivity extends BaseActivity {

    public static final String EXTRA_VENUE_ID = "venue_id";

    private ActivityVenueDetailsBinding binding;
    private Venue venue;

    public static Intent createIntent(android.content.Context context, String venueId) {
        return new Intent(context, VenueDetailsActivity.class)
                .putExtra(EXTRA_VENUE_ID, venueId);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityVenueDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        venue = VenueRepository.getInstance().findById(getIntent().getStringExtra(EXTRA_VENUE_ID));
        if (venue == null) {
            finish();
            return;
        }

        bindContent();
        setUpActions();
        bindFavorite();
    }

    private void bindFavorite() {
        FavoritesRepository favoritesRepository = FavoritesRepository.getInstance(this);
        favoritesRepository.getFavorites().observe(this, keys -> {
            boolean favorite = keys != null && keys.contains(
                    FavoritesRepository.favoriteKey(FavoritesRepository.TYPE_VENUE,
                            venue.getId()));
            binding.btnVenueFavorite.setImageResource(favorite
                    ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite);
            binding.btnVenueFavorite.setColorFilter(ContextCompat.getColor(this,
                    favorite ? R.color.accent_gold_dark : R.color.primary_emerald_dark));
            binding.btnVenueFavorite.setContentDescription(getString(favorite
                    ? R.string.cd_favorite_remove : R.string.cd_favorite_save));
            binding.btnVenueFavorite.setOnClickListener(v -> {
                boolean saved = favoritesRepository.toggle(
                        FavoritesRepository.TYPE_VENUE, venue.getId());
                Snackbar.make(binding.getRoot(), saved
                                ? R.string.details_added_favorite
                                : R.string.details_removed_favorite,
                        Snackbar.LENGTH_SHORT).show();
            });
        });
    }

    private void bindContent() {
        String language = LocaleHelper.getLanguage(this);

        binding.tvVenueName.setText(venue.getNameForLanguage(language));
        binding.tvVenueLocation.setText(venue.getLocationLine());
        binding.tvVenueAddress.setText(venue.getAddress());
        binding.tvVenueAddress.setVisibility(TextUtils.isEmpty(venue.getAddress())
                ? View.GONE : View.VISIBLE);
        binding.tvVenueDescription.setText(venue.getDescriptionForLanguage(language));
        binding.tvVenueCategory.setText(categoryLabel(venue.getCategory()).toUpperCase(Locale.getDefault()));

        if (TextUtils.isEmpty(venue.getCuisine())) {
            binding.tvVenueCuisine.setVisibility(View.GONE);
        } else {
            binding.tvVenueCuisine.setVisibility(View.VISIBLE);
            binding.tvVenueCuisine.setText(getString(R.string.label_value_format,
                    getString(R.string.venue_cuisine), venue.getCuisine()));
        }

        binding.tvVenuePhone.setText(venue.getPhone());
        binding.tvVenueWebsite.setText(websiteLabel());

        if (venue.getPrimaryImageUrl() != null) {
            binding.venueHeroPending.setVisibility(View.GONE);
            ImageUtils.loadDestinationImage(binding.ivVenueHero, venue.getPrimaryImageUrl());
        } else {
            binding.venueHeroPending.setVisibility(View.VISIBLE);
            binding.ivVenueHero.setImageResource(R.drawable.bg_photo_placeholder);
        }

        String imageCredit = venue.getPrimaryImageCredit();
        if (TextUtils.isEmpty(imageCredit) || venue.getPrimaryImageUrl() == null) {
            binding.tvVenueImageCredit.setVisibility(View.GONE);
        } else {
            binding.tvVenueImageCredit.setVisibility(View.VISIBLE);
            binding.tvVenueImageCredit.setText(
                    getString(R.string.details_photo_credit, imageCredit));
        }

        bindStatus();

        String source = TextUtils.isEmpty(venue.getSourceLabel())
                ? getString(R.string.hotel_source_unknown)
                : getString(R.string.hotel_source_label, venue.getSourceLabel());
        binding.tvVenueSource.setText(source);

        if (venue.getLastUpdated() > 0) {
            String date = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault())
                    .format(new Date(venue.getLastUpdated()));
            binding.tvVenueUpdated.setText(getString(R.string.hotel_last_updated, date));
            binding.tvVenueUpdated.setVisibility(View.VISIBLE);
        } else {
            binding.tvVenueUpdated.setVisibility(View.GONE);
        }
    }

    private void bindStatus() {
        String status = venue.getVerificationStatus();
        if (VerificationStatus.VERIFIED.name().equals(status)) {
            binding.tvVenueStatus.setText(R.string.status_verified);
            binding.tvVenueStatus.setBackgroundResource(R.drawable.bg_badge_verified);
            binding.tvVenueStatus.setTextColor(ContextCompat.getColor(this,
                    R.color.primary_emerald_dark));
        } else if (VerificationStatus.TEMPORARILY_UNAVAILABLE.name().equals(status)) {
            binding.tvVenueStatus.setText(R.string.status_unavailable);
            binding.tvVenueStatus.setBackgroundResource(R.drawable.bg_badge_warning);
            binding.tvVenueStatus.setTextColor(ContextCompat.getColor(this,
                    R.color.status_safety_warning));
        } else {
            binding.tvVenueStatus.setText(R.string.status_needs_review);
            binding.tvVenueStatus.setBackgroundResource(R.drawable.bg_badge_sand);
            binding.tvVenueStatus.setTextColor(ContextCompat.getColor(this,
                    R.color.accent_gold_dark));
        }
    }

    private void setUpActions() {
        binding.btnBack.setOnClickListener(v -> finish());

        boolean hasPhone = !TextUtils.isEmpty(venue.getPhone());
        boolean hasWebsite = !TextUtils.isEmpty(venue.getWebsite());
        boolean hasContact = hasPhone || hasWebsite;

        binding.rowPhone.setVisibility(hasPhone ? View.VISIBLE : View.GONE);
        binding.rowPhone.setOnClickListener(v -> dial());
        binding.rowWebsite.setVisibility(hasWebsite ? View.VISIBLE : View.GONE);
        binding.rowWebsite.setOnClickListener(v -> openWebsite());
        binding.venueContactCard.setVisibility(hasContact ? View.VISIBLE : View.GONE);
        binding.tvVenueContactHeading.setVisibility(hasContact ? View.VISIBLE : View.GONE);

        if (!TextUtils.isEmpty(venue.getSourceUrl())) {
            binding.tvVenueSource.setOnClickListener(v -> openUrl(venue.getSourceUrl()));
        }

        if (venue.hasCoordinates()) {
            binding.btnOpenMap.setVisibility(View.VISIBLE);
            binding.btnOpenMap.setOnClickListener(v -> openInMaps());
        } else {
            binding.btnOpenMap.setVisibility(View.GONE);
        }

        if (hasPhone) {
            binding.btnVenueAction.setText(R.string.hotel_call);
            binding.btnVenueAction.setIconResource(R.drawable.ic_phone);
            binding.btnVenueAction.setOnClickListener(v -> dial());
        } else if (hasWebsite) {
            binding.btnVenueAction.setText(R.string.hotel_website);
            binding.btnVenueAction.setIconResource(R.drawable.ic_globe);
            binding.btnVenueAction.setOnClickListener(v -> openWebsite());
        } else {
            binding.btnVenueAction.setVisibility(View.GONE);
        }

        if (!venue.hasCoordinates() && !hasPhone && !hasWebsite) {
            binding.bottomBar.setVisibility(View.GONE);
        }
    }

    private String categoryLabel(String category) {
        if (Venue.CATEGORY_CAFE.equals(category)) {
            return getString(R.string.venue_category_cafe);
        }
        if (Venue.CATEGORY_BAKERY.equals(category)) {
            return getString(R.string.venue_category_bakery);
        }
        if (Venue.CATEGORY_DESSERT.equals(category)) {
            return getString(R.string.venue_category_dessert);
        }
        return getString(R.string.venue_category_restaurant);
    }

    private String websiteLabel() {
        String website = venue.getWebsite();
        if (TextUtils.isEmpty(website)) return "";
        return website.replaceFirst("^https?://", "").replaceFirst("/$", "");
    }

    private void dial() {
        if (TextUtils.isEmpty(venue.getPhone())) return;
        launch(new Intent(Intent.ACTION_DIAL,
                Uri.parse("tel:" + Uri.encode(venue.getPhone()))));
    }

    private void openWebsite() {
        openUrl(venue.getWebsite());
    }

    private void openUrl(String url) {
        if (TextUtils.isEmpty(url)) return;
        launch(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    private void openInMaps() {
        String coordinates = venue.getLatitude() + "," + venue.getLongitude();
        Uri geoUri = Uri.parse("geo:" + coordinates + "?q=" + coordinates
                + "(" + Uri.encode(venue.getNameEn()) + ")");
        try {
            launch(new Intent(Intent.ACTION_VIEW, geoUri));
        } catch (ActivityNotFoundException exception) {
            launch(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://maps.google.com/?q=" + coordinates)));
        }
    }

    private void launch(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            Snackbar.make(binding.getRoot(), R.string.error_no_app,
                    Snackbar.LENGTH_SHORT).show();
        }
    }
}
