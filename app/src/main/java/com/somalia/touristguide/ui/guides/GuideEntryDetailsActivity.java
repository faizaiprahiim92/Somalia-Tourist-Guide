package com.somalia.touristguide.ui.guides;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.snackbar.Snackbar;
import com.somalia.touristguide.R;
import com.somalia.touristguide.data.models.GuideEntry;
import com.somalia.touristguide.data.models.VerificationStatus;
import com.somalia.touristguide.data.repositories.FavoritesRepository;
import com.somalia.touristguide.data.repositories.GuideDirectoryRepository;
import com.somalia.touristguide.databinding.ActivityGuideDetailsBinding;
import com.somalia.touristguide.ui.BaseActivity;
import com.somalia.touristguide.ui.details.DestinationDetailsActivity;
import com.somalia.touristguide.utils.ImageUtils;
import com.somalia.touristguide.utils.LocaleHelper;

public class GuideEntryDetailsActivity extends BaseActivity {

    public static final String EXTRA_ENTRY_ID = "guide_entry_id";

    private ActivityGuideDetailsBinding binding;
    private GuideEntry entry;
    private FavoritesRepository favoritesRepository;

    public static Intent createIntent(Context context, String entryId) {
        return new Intent(context, GuideEntryDetailsActivity.class)
                .putExtra(EXTRA_ENTRY_ID, entryId);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGuideDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        entry = GuideDirectoryRepository.getInstance().findById(
                getIntent().getStringExtra(EXTRA_ENTRY_ID));
        if (entry == null) {
            finish();
            return;
        }

        favoritesRepository = FavoritesRepository.getInstance(this);
        bindContent();
        setUpActions();
        observeFavorite();
    }

    private void bindContent() {
        String language = LocaleHelper.getLanguage(this);

        binding.tvGuideName.setText(entry.getNameForLanguage(language));
        binding.tvGuideCategory.setText(GuideUiUtils.categoryLabelRes(entry.getCategory()));
        binding.tvGuideLocation.setText(entry.getLocationLine(language));
        binding.tvGuideDescription.setText(entry.getDescriptionForLanguage(language));
        binding.btnGuidePrimary.setText(R.string.guide_detail_call);
        binding.cardGuideWarning.setVisibility(entry.isEmergency()
                ? View.VISIBLE : View.GONE);

        String address = entry.getAddress();
        binding.tvGuideAddress.setText(address);
        binding.tvGuideAddress.setVisibility(TextUtils.isEmpty(address)
                ? View.GONE : View.VISIBLE);

        if (TextUtils.isEmpty(entry.getImageUrl())) {
            binding.heroGuidePending.setVisibility(View.VISIBLE);
            binding.ivGuideHero.setImageResource(R.drawable.bg_photo_placeholder);
            binding.ivGuideHeroIcon.setImageResource(
                    GuideUiUtils.categoryIconRes(entry.getCategory()));
        } else {
            binding.heroGuidePending.setVisibility(View.GONE);
            ImageUtils.loadDestinationImage(binding.ivGuideHero, entry.getImageUrl());
        }

        String imageCredit = entry.getImageCredit();
        if (TextUtils.isEmpty(imageCredit) || TextUtils.isEmpty(entry.getImageUrl())) {
            binding.tvGuideImageCredit.setVisibility(View.GONE);
        } else {
            binding.tvGuideImageCredit.setVisibility(View.VISIBLE);
            binding.tvGuideImageCredit.setText(
                    getString(R.string.details_photo_credit, imageCredit));
        }

        bindStatus();
        bindSource();
    }

    private void bindStatus() {
        String status = entry.getVerificationStatus();
        if (VerificationStatus.VERIFIED.name().equals(status)) {
            binding.tvGuideStatus.setText(R.string.status_verified);
            binding.tvGuideStatus.setBackgroundResource(R.drawable.bg_badge_verified);
            binding.tvGuideStatus.setTextColor(ContextCompat.getColor(this,
                    R.color.primary_emerald_dark));
        } else if (VerificationStatus.TEMPORARILY_UNAVAILABLE.name().equals(status)) {
            binding.tvGuideStatus.setText(R.string.status_unavailable);
            binding.tvGuideStatus.setBackgroundResource(R.drawable.bg_badge_warning);
            binding.tvGuideStatus.setTextColor(ContextCompat.getColor(this,
                    R.color.status_safety_warning));
        } else if (VerificationStatus.SAFETY_WARNING.name().equals(status)) {
            binding.tvGuideStatus.setText(R.string.status_safety_warning);
            binding.tvGuideStatus.setBackgroundResource(R.drawable.bg_badge_warning);
            binding.tvGuideStatus.setTextColor(ContextCompat.getColor(this,
                    R.color.status_safety_warning));
        } else {
            binding.tvGuideStatus.setText(R.string.status_needs_review);
            binding.tvGuideStatus.setBackgroundResource(R.drawable.bg_badge_sand);
            binding.tvGuideStatus.setTextColor(ContextCompat.getColor(this,
                    R.color.accent_gold_dark));
        }
    }

    private void bindSource() {
        if (TextUtils.isEmpty(entry.getSourceUrl())) {
            binding.tvGuideSource.setText(TextUtils.isEmpty(entry.getSourceLabel())
                    ? getString(R.string.guide_detail_no_source)
                    : getString(R.string.guide_source_label, entry.getSourceLabel()));
            binding.tvGuideSource.setOnClickListener(null);
            binding.tvGuideSource.setClickable(false);
        } else {
            String label = TextUtils.isEmpty(entry.getSourceLabel())
                    ? entry.getSourceUrl() : entry.getSourceLabel();
            binding.tvGuideSource.setText(getString(R.string.guide_source_label, label));
            binding.tvGuideSource.setTextColor(ContextCompat.getColor(this,
                    R.color.accent_ocean_dark));
            binding.tvGuideSource.setOnClickListener(v -> openUrl(entry.getSourceUrl()));
        }
    }

    private void setUpActions() {
        binding.btnGuideDetailsBack.setOnClickListener(v -> finish());

        boolean hasPhone = !TextUtils.isEmpty(entry.getPhone());
        boolean hasEmail = !TextUtils.isEmpty(entry.getEmail());
        boolean hasWebsite = !TextUtils.isEmpty(entry.getWebsite());
        boolean hasAddress = !TextUtils.isEmpty(entry.getAddress());

        binding.rowGuidePhone.setVisibility(hasPhone ? View.VISIBLE : View.GONE);
        binding.tvGuidePhone.setText(entry.getPhone());
        binding.rowGuidePhone.setOnClickListener(v -> dial());

        binding.rowGuideEmail.setVisibility(hasEmail ? View.VISIBLE : View.GONE);
        binding.tvGuideEmail.setText(entry.getEmail());
        binding.rowGuideEmail.setOnClickListener(v -> sendEmail());

        binding.rowGuideWebsite.setVisibility(hasWebsite ? View.VISIBLE : View.GONE);
        binding.tvGuideWebsite.setText(websiteLabel());
        binding.rowGuideWebsite.setOnClickListener(v -> openWebsite());

        binding.rowGuideAddress.setVisibility(hasAddress ? View.VISIBLE : View.GONE);
        binding.tvGuideContactAddress.setText(entry.getAddress());
        binding.dividerGuideAddress.setVisibility(hasAddress ? View.VISIBLE : View.GONE);

        binding.dividerGuidePhone.setVisibility(hasPhone
                && (hasEmail || hasWebsite || hasAddress) ? View.VISIBLE : View.GONE);
        binding.dividerGuideEmail.setVisibility(hasEmail
                && (hasWebsite || hasAddress) ? View.VISIBLE : View.GONE);

        boolean hasContact = hasPhone || hasEmail || hasWebsite || hasAddress;
        binding.cardGuideContact.setVisibility(hasContact ? View.VISIBLE : View.GONE);
        binding.tvGuideNoContact.setVisibility(hasContact ? View.GONE : View.VISIBLE);

        if (hasPhone) {
            binding.btnGuidePrimary.setText(R.string.guide_detail_call);
            binding.btnGuidePrimary.setIconResource(R.drawable.ic_phone);
            binding.btnGuidePrimary.setOnClickListener(v -> dial());
            binding.tvGuideCallNote.setVisibility(View.VISIBLE);
        } else if (hasWebsite) {
            binding.btnGuidePrimary.setText(R.string.guide_detail_open_website);
            binding.btnGuidePrimary.setIconResource(R.drawable.ic_globe);
            binding.btnGuidePrimary.setOnClickListener(v -> openWebsite());
            binding.tvGuideCallNote.setVisibility(View.GONE);
        } else if (hasEmail) {
            binding.btnGuidePrimary.setText(R.string.guide_detail_email);
            binding.btnGuidePrimary.setIconResource(R.drawable.ic_mail);
            binding.btnGuidePrimary.setOnClickListener(v -> sendEmail());
            binding.tvGuideCallNote.setVisibility(View.GONE);
        } else {
            binding.btnGuidePrimary.setVisibility(View.GONE);
            binding.tvGuideCallNote.setVisibility(View.GONE);
        }

        if (entry.hasCoordinates()) {
            binding.btnGuideOpenMap.setVisibility(View.VISIBLE);
            binding.btnGuideOpenMap.setOnClickListener(v -> openInMaps());
        } else {
            binding.btnGuideOpenMap.setVisibility(View.GONE);
        }

        binding.btnGuideShare.setOnClickListener(v -> shareEntry());

        if (TextUtils.isEmpty(entry.getLinkedDestinationId())) {
            binding.btnGuideLinkedDestination.setVisibility(View.GONE);
        } else {
            binding.btnGuideLinkedDestination.setVisibility(View.VISIBLE);
            binding.btnGuideLinkedDestination.setOnClickListener(v -> openDestination());
        }
    }

    private void observeFavorite() {
        favoritesRepository.getFavorites().observe(this, keys -> {
            boolean favorite = keys != null && keys.contains(
                    FavoritesRepository.favoriteKey(FavoritesRepository.TYPE_GUIDE,
                            entry.getId()));
            binding.btnGuideFavoriteDetail.setImageResource(favorite
                    ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite);
            binding.btnGuideFavoriteDetail.setColorFilter(ContextCompat.getColor(this,
                    favorite ? R.color.accent_gold_dark : R.color.primary_emerald_dark));
            binding.btnGuideFavoriteDetail.setContentDescription(getString(favorite
                    ? R.string.cd_favorite_remove : R.string.cd_favorite_save));
            binding.btnGuideFavoriteDetail.setOnClickListener(v -> {
                boolean saved = favoritesRepository.toggle(
                        FavoritesRepository.TYPE_GUIDE, entry.getId());
                Snackbar.make(binding.getRoot(), saved
                                ? R.string.details_added_favorite
                                : R.string.details_removed_favorite,
                        Snackbar.LENGTH_SHORT).show();
            });
        });
    }

    private String websiteLabel() {
        String website = entry.getWebsite();
        if (TextUtils.isEmpty(website)) return "";
        return website.replaceFirst("^https?://", "").replaceFirst("/$", "");
    }

    private void dial() {
        if (TextUtils.isEmpty(entry.getPhone())) return;
        launch(new Intent(Intent.ACTION_DIAL,
                Uri.parse("tel:" + Uri.encode(entry.getPhone()))));
    }

    private void sendEmail() {
        if (TextUtils.isEmpty(entry.getEmail())) return;
        launch(new Intent(Intent.ACTION_SENDTO,
                Uri.parse("mailto:" + Uri.encode(entry.getEmail()))));
    }

    private void openWebsite() {
        openUrl(entry.getWebsite());
    }

    private void openUrl(String url) {
        if (TextUtils.isEmpty(url)) return;
        launch(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    private void openDestination() {
        Intent intent = new Intent(this, DestinationDetailsActivity.class);
        intent.putExtra(DestinationDetailsActivity.EXTRA_DESTINATION_ID,
                entry.getLinkedDestinationId());
        launch(intent);
    }

    private void openInMaps() {
        String coordinates = entry.getLatitude() + "," + entry.getLongitude();
        Uri geoUri = Uri.parse("geo:" + coordinates + "?q=" + coordinates
                + "(" + Uri.encode(entry.getNameEn()) + ")");
        try {
            launch(new Intent(Intent.ACTION_VIEW, geoUri));
        } catch (ActivityNotFoundException ex) {
            launch(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://maps.google.com/?q=" + coordinates)));
        }
    }

    private void shareEntry() {
        String text = getString(R.string.guide_detail_share_text,
                entry.getNameForLanguage(LocaleHelper.getLanguage(this)));
        if (!TextUtils.isEmpty(entry.getSourceUrl())) {
            text = text + "\n" + entry.getSourceUrl();
        }
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(intent, getString(R.string.action_share)));
    }

    private void launch(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            Snackbar.make(binding.getRoot(), R.string.error_no_app,
                    Snackbar.LENGTH_SHORT).show();
        }
    }
}
