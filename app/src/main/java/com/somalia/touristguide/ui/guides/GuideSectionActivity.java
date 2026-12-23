package com.somalia.touristguide.ui.guides;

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
import com.somalia.touristguide.data.models.GuideEntry;
import com.somalia.touristguide.data.repositories.FavoritesRepository;
import com.somalia.touristguide.data.repositories.GuideDirectoryRepository;
import com.somalia.touristguide.databinding.ActivityGuideSectionBinding;
import com.somalia.touristguide.ui.BaseActivity;

import java.util.Collections;
import java.util.List;
import java.util.Set;

public class GuideSectionActivity extends BaseActivity {

    public static final String EXTRA_SECTION = "guide_section";

    private ActivityGuideSectionBinding binding;
    private GuideEntryAdapter adapter;
    private GuideDirectoryRepository repository;
    private FavoritesRepository favoritesRepository;
    private Set<String> favorites = Collections.emptySet();
    private String section;
    private String selectedCategory;

    public static Intent createIntent(Context context, String section) {
        return new Intent(context, GuideSectionActivity.class)
                .putExtra(EXTRA_SECTION, section);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGuideSectionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        section = getIntent().getStringExtra(EXTRA_SECTION);
        if (TextUtils.isEmpty(section)) section = GuideEntry.SECTION_CULTURE;

        repository = GuideDirectoryRepository.getInstance();
        favoritesRepository = FavoritesRepository.getInstance(this);

        binding.tvGuideSectionTitle.setText(GuideUiUtils.sectionTitleRes(section));
        binding.tvGuideSectionSubtitle.setText(GuideUiUtils.sectionSubtitleRes(section));
        binding.ivGuideSectionIcon.setImageResource(GuideUiUtils.sectionIconRes(section));
        binding.ivGuideEmptyIcon.setImageResource(GuideUiUtils.sectionIconRes(section));
        binding.cardGuideWarning.setVisibility(GuideEntry.SECTION_EMERGENCY.equals(section)
                ? View.VISIBLE : View.GONE);

        adapter = new GuideEntryAdapter(new GuideEntryAdapter.Listener() {
            @Override
            public void onGuideEntryClick(@NonNull GuideEntry entry) {
                startActivity(GuideEntryDetailsActivity.createIntent(
                        GuideSectionActivity.this, entry.getId()));
            }

            @Override
            public void onFavoriteClick(@NonNull GuideEntry entry) {
                boolean saved = favoritesRepository.toggle(
                        FavoritesRepository.TYPE_GUIDE, entry.getId());
                Snackbar.make(binding.getRoot(), saved
                                ? R.string.details_added_favorite
                                : R.string.details_removed_favorite,
                        Snackbar.LENGTH_SHORT).show();
            }
        });

        binding.rvGuideEntries.setLayoutManager(new LinearLayoutManager(this));
        binding.rvGuideEntries.setAdapter(adapter);
        binding.btnGuideBack.setOnClickListener(v -> finish());
        binding.btnGuideClearSearch.setOnClickListener(v -> binding.etGuideSearch.setText(""));

        binding.etGuideSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.btnGuideClearSearch.setVisibility(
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
        binding.chipGroupGuide.removeAllViews();
        binding.chipGroupGuide.setOnCheckedChangeListener(null);

        addChip(null, getString(R.string.guide_filter_all));
        for (String category : repository.getCategories(section)) {
            addChip(category, getString(GuideUiUtils.categoryLabelRes(category)));
        }

        binding.chipGroupGuide.setOnCheckedChangeListener((group, checkedId) -> {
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
        binding.chipGroupGuide.addView(chip);
    }

    private void applyFilter() {
        if (binding == null || adapter == null) return;
        String query = binding.etGuideSearch.getText() == null
                ? "" : binding.etGuideSearch.getText().toString();
        List<GuideEntry> entries = repository.filter(section, selectedCategory, query);
        adapter.submitList(entries, favorites);

        binding.tvGuideCount.setText(getString(R.string.guide_results_count, entries.size()));
        boolean empty = entries.isEmpty();
        binding.guideEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.rvGuideEntries.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
