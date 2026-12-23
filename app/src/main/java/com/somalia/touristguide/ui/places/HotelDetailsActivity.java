package com.somalia.touristguide.ui.places;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.somalia.touristguide.R;
import com.somalia.touristguide.data.models.Hotel;
import com.somalia.touristguide.data.models.VerificationStatus;
import com.somalia.touristguide.data.repositories.FavoritesRepository;
import com.somalia.touristguide.data.repositories.HotelRepository;
import com.somalia.touristguide.databinding.ActivityHotelDetailsBinding;
import com.somalia.touristguide.ui.BaseActivity;
import com.somalia.touristguide.utils.ImageUtils;
import com.somalia.touristguide.utils.LocaleHelper;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HotelDetailsActivity extends BaseActivity {

    public static final String EXTRA_HOTEL_ID = "hotel_id";

    private ActivityHotelDetailsBinding binding;
    private Hotel hotel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHotelDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String hotelId = getIntent().getStringExtra(EXTRA_HOTEL_ID);
        hotel = HotelRepository.getInstance().findById(hotelId);
        if (hotel == null) {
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
                    FavoritesRepository.favoriteKey(FavoritesRepository.TYPE_HOTEL,
                            hotel.getId()));
            binding.btnHotelFavorite.setImageResource(favorite
                    ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite);
            binding.btnHotelFavorite.setColorFilter(ContextCompat.getColor(this,
                    favorite ? R.color.accent_gold_dark : R.color.primary_emerald_dark));
            binding.btnHotelFavorite.setContentDescription(getString(favorite
                    ? R.string.cd_favorite_remove : R.string.cd_favorite_save));
            binding.btnHotelFavorite.setOnClickListener(v -> {
                boolean saved = favoritesRepository.toggle(
                        FavoritesRepository.TYPE_HOTEL, hotel.getId());
                Snackbar.make(binding.getRoot(), saved
                                ? R.string.details_added_favorite
                                : R.string.details_removed_favorite,
                        Snackbar.LENGTH_SHORT).show();
            });
        });
    }

    private void bindContent() {
        String language = LocaleHelper.getLanguage(this);

        binding.tvHotelName.setText(hotel.getNameForLanguage(language));
        binding.tvHotelLocation.setText(hotel.getLocationLine());
        binding.tvHotelAddress.setText(hotel.getAddress());
        binding.tvHotelAddress.setVisibility(TextUtils.isEmpty(hotel.getAddress())
                ? View.GONE : View.VISIBLE);
        binding.tvHotelDescription.setText(hotel.getDescriptionForLanguage(language));
        binding.tvHotelPhone.setText(phoneLine());
        binding.tvHotelEmail.setText(hotel.getEmail());
        binding.tvHotelWebsite.setText(websiteLabel());

        if (hotel.getPrimaryImageUrl() != null) {
            binding.heroPhotoPending.setVisibility(View.GONE);
            ImageUtils.loadDestinationImage(binding.ivHotelHero, hotel.getPrimaryImageUrl());
        } else {
            binding.heroPhotoPending.setVisibility(View.VISIBLE);
            binding.ivHotelHero.setImageResource(R.drawable.bg_photo_placeholder);
        }

        String imageCredit = hotel.getPrimaryImageCredit();
        if (TextUtils.isEmpty(imageCredit) || hotel.getPrimaryImageUrl() == null) {
            binding.tvHotelImageCredit.setVisibility(View.GONE);
        } else {
            binding.tvHotelImageCredit.setVisibility(View.VISIBLE);
            binding.tvHotelImageCredit.setText(
                    getString(R.string.details_photo_credit, imageCredit));
        }

        bindStatus();
        bindFacilities();

        binding.tvHotelSource.setText(TextUtils.isEmpty(hotel.getSourceLabel())
                ? getString(R.string.hotel_source_unknown)
                : getString(R.string.hotel_source_label, hotel.getSourceLabel()));

        if (hotel.getLastUpdated() > 0) {
            String date = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault())
                    .format(new Date(hotel.getLastUpdated()));
            binding.tvHotelUpdated.setText(getString(R.string.hotel_last_updated, date));
            binding.tvHotelUpdated.setVisibility(View.VISIBLE);
        } else {
            binding.tvHotelUpdated.setVisibility(View.GONE);
        }
    }

    private void bindStatus() {
        String status = hotel.getVerificationStatus();
        if (VerificationStatus.VERIFIED.name().equals(status)) {
            binding.tvHotelStatus.setText(R.string.status_verified);
            binding.tvHotelStatus.setBackgroundResource(R.drawable.bg_badge_verified);
            binding.tvHotelStatus.setTextColor(ContextCompat.getColor(this,
                    R.color.primary_emerald_dark));
        } else if (VerificationStatus.TEMPORARILY_UNAVAILABLE.name().equals(status)) {
            binding.tvHotelStatus.setText(R.string.status_unavailable);
            binding.tvHotelStatus.setBackgroundResource(R.drawable.bg_badge_warning);
            binding.tvHotelStatus.setTextColor(ContextCompat.getColor(this,
                    R.color.status_safety_warning));
        } else {
            binding.tvHotelStatus.setText(R.string.status_needs_review);
            binding.tvHotelStatus.setBackgroundResource(R.drawable.bg_badge_sand);
            binding.tvHotelStatus.setTextColor(ContextCompat.getColor(this,
                    R.color.accent_gold_dark));
        }
    }

    private void bindFacilities() {
        ChipGroup group = binding.chipGroupFacilities;
        group.removeAllViews();
        List<String> facilities = hotel.getFacilitiesOrEmpty();
        if (facilities.isEmpty()) {
            group.addView(createChip(getString(R.string.hotel_facilities_not_listed)));
            return;
        }
        for (String facility : facilities) {
            group.addView(createChip(facility));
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

    private void setUpActions() {
        binding.btnBack.setOnClickListener(v -> finish());

        boolean hasPhone = !TextUtils.isEmpty(hotel.getPhone());
        binding.rowPhone.setVisibility(hasPhone ? View.VISIBLE : View.GONE);
        binding.rowPhone.setOnClickListener(v -> dial());

        boolean hasEmail = !TextUtils.isEmpty(hotel.getEmail());
        binding.rowEmail.setVisibility(hasEmail ? View.VISIBLE : View.GONE);
        binding.rowEmail.setOnClickListener(v -> sendEmail());

        boolean hasWebsite = !TextUtils.isEmpty(hotel.getWebsite());
        binding.rowWebsite.setVisibility(hasWebsite ? View.VISIBLE : View.GONE);
        binding.rowWebsite.setOnClickListener(v -> openWebsite());

        if (!TextUtils.isEmpty(hotel.getSourceUrl())) {
            binding.tvHotelSource.setOnClickListener(v -> openSource());
        }

        if (hotel.hasCoordinates()) {
            binding.btnOpenMap.setVisibility(View.VISIBLE);
            binding.btnOpenMap.setOnClickListener(v -> openInMaps());
        } else {
            binding.btnOpenMap.setVisibility(View.GONE);
        }

        if (hasPhone) {
            binding.btnCallHotel.setText(R.string.hotel_call);
            binding.btnCallHotel.setIconResource(R.drawable.ic_phone);
            binding.btnCallHotel.setOnClickListener(v -> dial());
        } else if (hasWebsite) {
            binding.btnCallHotel.setText(R.string.hotel_website);
            binding.btnCallHotel.setIconResource(R.drawable.ic_globe);
            binding.btnCallHotel.setOnClickListener(v -> openWebsite());
        } else {
            binding.btnCallHotel.setVisibility(View.GONE);
        }
    }

    private String phoneLine() {
        if (TextUtils.isEmpty(hotel.getPhone())) return "";
        if (TextUtils.isEmpty(hotel.getPhoneAlt())) return hotel.getPhone();
        return hotel.getPhone() + " · " + hotel.getPhoneAlt();
    }

    private String websiteLabel() {
        String website = hotel.getWebsite();
        if (TextUtils.isEmpty(website)) return "";
        return website.replaceFirst("^https?://", "").replaceFirst("/$", "");
    }

    private void dial() {
        if (TextUtils.isEmpty(hotel.getPhone())) return;
        launch(new Intent(Intent.ACTION_DIAL,
                Uri.parse("tel:" + Uri.encode(hotel.getPhone()))));
    }

    private void sendEmail() {
        if (TextUtils.isEmpty(hotel.getEmail())) return;
        Intent intent = new Intent(Intent.ACTION_SENDTO,
                Uri.parse("mailto:" + Uri.encode(hotel.getEmail())));
        launch(intent);
    }

    private void openWebsite() {
        openUrl(hotel.getWebsite());
    }

    private void openSource() {
        openUrl(hotel.getSourceUrl());
    }

    private void openUrl(String url) {
        if (TextUtils.isEmpty(url)) return;
        launch(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    private void openInMaps() {
        String coordinates = hotel.getLatitude() + "," + hotel.getLongitude();
        Uri geoUri = Uri.parse("geo:" + coordinates + "?q=" + coordinates
                + "(" + Uri.encode(hotel.getNameEn()) + ")");
        Intent intent = new Intent(Intent.ACTION_VIEW, geoUri);
        try {
            launch(intent);
        } catch (ActivityNotFoundException ex) {
            launch(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://maps.google.com/?q=" + coordinates)));
        }
    }

    private void launch(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            Snackbar.make(binding.getRoot(), R.string.error_no_app,
                    Snackbar.LENGTH_SHORT).show();
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
