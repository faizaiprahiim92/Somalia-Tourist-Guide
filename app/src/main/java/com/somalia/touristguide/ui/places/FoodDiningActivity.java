package com.somalia.touristguide.ui.places;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.somalia.touristguide.R;
import com.somalia.touristguide.data.models.Venue;
import com.somalia.touristguide.data.repositories.FavoritesRepository;
import com.somalia.touristguide.data.repositories.VenueRepository;
import com.somalia.touristguide.databinding.ActivityFoodDiningBinding;
import com.somalia.touristguide.ui.BaseActivity;

import java.util.Collections;
import java.util.List;
import java.util.Set;

public class FoodDiningActivity extends BaseActivity {

    public static final String EXTRA_CATEGORY = "food_category";

    private ActivityFoodDiningBinding binding;
    private VenueAdapter adapter;
    private VenueRepository venueRepository;
    private FavoritesRepository favoritesRepository;
    private Set<String> favorites = Collections.emptySet();
    private String selectedCategory;

    public static Intent createIntent(Context context) {
        return new Intent(context, FoodDiningActivity.class);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFoodDiningBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        venueRepository = VenueRepository.getInstance();
        favoritesRepository = FavoritesRepository.getInstance(this);
        selectedCategory = getIntent().getStringExtra(EXTRA_CATEGORY);

        adapter = new VenueAdapter(new VenueAdapter.Listener() {
            @Override
            public void onVenueClick(@NonNull Venue venue) {
                startActivity(VenueDetailsActivity.createIntent(
                        FoodDiningActivity.this, venue.getId()));
            }

            @Override
            public void onFavoriteClick(@NonNull Venue venue) {
                boolean saved = favoritesRepository.toggle(
                        FavoritesRepository.TYPE_VENUE, venue.getId());
                showFavoriteMessage(saved);
            }
        });
        adapter.setFillWidth(true);

        binding.rvFood.setLayoutManager(new LinearLayoutManager(this));
        binding.rvFood.setAdapter(adapter);
        binding.btnFoodBack.setOnClickListener(v -> finish());
        binding.btnFoodClearSearch.setOnClickListener(v -> binding.etFoodSearch.setText(""));

        binding.etFoodSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.btnFoodClearSearch.setVisibility(
                        TextUtils.isEmpty(s) ? View.GONE : View.VISIBLE);
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        rebuildCategoryChips();
        favoritesRepository.getFavorites().observe(this, keys -> {
            favorites = keys == null ? Collections.emptySet() : keys;
            applyFilter();
        });
    }

    private void rebuildCategoryChips() {
        binding.chipGroupFood.removeAllViews();
        binding.chipGroupFood.setOnCheckedChangeListener(null);

        addChip(null, getString(R.string.food_filter_all));
        addChip(Venue.CATEGORY_RESTAURANT, getString(R.string.venue_category_restaurant));
        addChip(Venue.CATEGORY_CAFE, getString(R.string.venue_category_cafe));
        addChip(Venue.CATEGORY_BAKERY, getString(R.string.venue_category_bakery));
        addChip(Venue.CATEGORY_DESSERT, getString(R.string.venue_category_dessert));
        addChip(Venue.CATEGORY_ICE_CREAM, getString(R.string.venue_category_ice_cream));
        addChip(Venue.CATEGORY_TRADITIONAL, getString(R.string.venue_category_traditional));
        addChip(Venue.CATEGORY_FINE_DINING, getString(R.string.venue_category_fine_dining));

        binding.chipGroupFood.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == View.NO_ID) return;
            View chip = group.findViewById(checkedId);
            if (chip == null) return;
            Object tag = chip.getTag();
            selectedCategory = tag == null || tag.toString().isEmpty()
                    ? null : tag.toString();
            applyFilter();
        });
    }

    private void addChip(@Nullable String value, String label) {
        Chip chip = new Chip(this);
        chip.setId(View.generateViewId());
        chip.setTag(value == null ? "" : value);
        chip.setText(label);
        chip.setCheckable(true);
        chip.setClickable(true);
        chip.setCheckedIconVisible(false);
        chip.setEnsureMinTouchTargetSize(false);
        chip.setTextSize(13);
        chip.setMinHeight(dp(38));
        chip.setChipBackgroundColor(
                ContextCompat.getColorStateList(this, R.color.chip_filter_bg));
        chip.setTextColor(ContextCompat.getColorStateList(this, R.color.chip_filter_text));
        chip.setChipStrokeColor(
                ContextCompat.getColorStateList(this, R.color.chip_filter_stroke));
        chip.setChipStrokeWidth(dp(1));
        chip.setChipCornerRadius(dp(19));
        chip.setChecked(value == null ? selectedCategory == null
                : value.equals(selectedCategory));
        binding.chipGroupFood.addView(chip);
    }

    private void applyFilter() {
        if (binding == null || adapter == null) return;
        String query = binding.etFoodSearch.getText() == null
                ? "" : binding.etFoodSearch.getText().toString();
        List<Venue> venues = venueRepository.filter(
                null, null, null, selectedCategory, query);
        adapter.submitList(venues, favorites);

        binding.tvFoodCount.setText(getString(R.string.food_results_count, venues.size()));
        boolean empty = venues.isEmpty();
        binding.foodEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.rvFood.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void showFavoriteMessage(boolean saved) {
        Snackbar.make(binding.getRoot(), saved
                        ? R.string.details_added_favorite
                        : R.string.details_removed_favorite,
                Snackbar.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
