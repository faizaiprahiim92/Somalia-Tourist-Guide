package com.somalia.touristguide.ui.explore;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.somalia.touristguide.R;
import com.somalia.touristguide.data.models.Category;
import com.somalia.touristguide.data.models.City;
import com.somalia.touristguide.data.models.Destination;
import com.somalia.touristguide.data.models.District;
import com.somalia.touristguide.data.models.GuideEntry;
import com.somalia.touristguide.data.repositories.CategoryRepository;
import com.somalia.touristguide.data.repositories.DestinationRepository;
import com.somalia.touristguide.data.repositories.FavoritesRepository;
import com.somalia.touristguide.data.repositories.GeographyRepository;
import com.somalia.touristguide.databinding.FragmentExploreBinding;
import com.somalia.touristguide.ui.cities.CityDetailsActivity;
import com.somalia.touristguide.ui.details.DestinationDetailsActivity;
import com.somalia.touristguide.ui.guides.GuideSectionActivity;
import com.somalia.touristguide.ui.home.DestinationCardAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ExploreFragment extends Fragment {

    public static final String ARG_CATEGORY_ID = "category_id";
    public static final String ARG_CATEGORY_NAME = "category_name";

    private static final String FAVORITES_FILTER = "favorites";
    private static final String CITIES_FILTER = "cities";

    private FragmentExploreBinding binding;
    private DestinationCardAdapter adapter;
    private CityAdapter cityAdapter;
    private DestinationRepository destinationRepository;
    private GeographyRepository geographyRepository;
    private FavoritesRepository favoritesRepository;

    private String selectedCategoryId = "all";
    private String query = "";

    public static ExploreFragment newInstance(String categoryId, String categoryName) {
        ExploreFragment fragment = new ExploreFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CATEGORY_ID, categoryId);
        args.putString(ARG_CATEGORY_NAME, categoryName);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentExploreBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        destinationRepository = DestinationRepository.getInstance();
        geographyRepository = GeographyRepository.getInstance();
        favoritesRepository = FavoritesRepository.getInstance(requireContext());

        Bundle args = getArguments();
        if (args != null && args.getString(ARG_CATEGORY_ID) != null) {
            selectedCategoryId = args.getString(ARG_CATEGORY_ID);
        }

        setUpRecycler();
        buildCategoryChips();
        binding.chipGroupSort.setVisibility(View.GONE);
        setUpSearch();
        setUpGuideShortcuts();
        updateHeader();

        favoritesRepository.getFavorites()
                .observe(getViewLifecycleOwner(), ids -> applyFilters());
        applyFilters();
    }

    private void setUpRecycler() {
        adapter = new DestinationCardAdapter(new DestinationCardAdapter.Listener() {
            @Override
            public void onDestinationClick(@NonNull Destination destination) {
                Intent intent = new Intent(requireContext(), DestinationDetailsActivity.class);
                intent.putExtra(DestinationDetailsActivity.EXTRA_DESTINATION_ID,
                        destination.getId());
                startActivity(intent);
                requireActivity().overridePendingTransition(
                        R.anim.fade_scale_in, R.anim.fade_scale_out);
            }

            @Override
            public void onFavoriteClick(@NonNull Destination destination) {
                favoritesRepository.toggle(destination.getId());
            }
        });
        adapter.setFillWidth(true);
        cityAdapter = new CityAdapter(city -> {
            startActivity(CityDetailsActivity.createIntent(requireContext(), city.getId()));
            requireActivity().overridePendingTransition(
                    R.anim.fade_scale_in, R.anim.fade_scale_out);
        });

        binding.recyclerExplore.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.recyclerExplore.setAdapter(adapter);

        int spacing = Math.round(8 * getResources().getDisplayMetrics().density);
        int halfSpacing = spacing / 2;
        binding.recyclerExplore.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull android.graphics.Rect outRect,
                                       @NonNull View itemView,
                                       @NonNull RecyclerView parent,
                                       @NonNull RecyclerView.State state) {
                int column = 0;
                RecyclerView.LayoutParams params =
                        (RecyclerView.LayoutParams) itemView.getLayoutParams();
                if (params instanceof GridLayoutManager.LayoutParams) {
                    column = ((GridLayoutManager.LayoutParams) params).getSpanIndex();
                }
                outRect.left = column == 0 ? 0 : halfSpacing;
                outRect.right = column == 0 ? halfSpacing : 0;
                outRect.bottom = spacing;
            }
        });
    }

    private void buildCategoryChips() {
        Chip citiesChip = createChip(getString(R.string.cities_filter));
        citiesChip.setTag(CITIES_FILTER);
        citiesChip.setChecked(CITIES_FILTER.equals(selectedCategoryId));
        citiesChip.setOnClickListener(v -> {
            citiesChip.setChecked(true);
            selectedCategoryId = CITIES_FILTER;
            updateHeader();
            applyFilters();
        });
        binding.chipGroupCategories.addView(citiesChip);

        Chip favoritesChip = createChip(getString(R.string.favorites_title));
        favoritesChip.setTag(FAVORITES_FILTER);
        favoritesChip.setChecked(FAVORITES_FILTER.equals(selectedCategoryId));
        favoritesChip.setOnClickListener(v -> {
            favoritesChip.setChecked(true);
            selectedCategoryId = FAVORITES_FILTER;
            updateHeader();
            applyFilters();
        });
        binding.chipGroupCategories.addView(favoritesChip);

        List<Category> categories = CategoryRepository.getInstance().getCategories();
        Chip initialChip = citiesChip.isChecked() ? citiesChip
                : (favoritesChip.isChecked() ? favoritesChip : null);
        for (Category category : categories) {
            Chip chip = createChip(category.getDisplayName(requireContext()));
            chip.setTag(category.getId());
            chip.setChecked(category.getId().equals(selectedCategoryId));
            chip.setOnClickListener(v -> {
                chip.setChecked(true);
                selectedCategoryId = (String) chip.getTag();
                updateHeader();
                applyFilters();
            });
            binding.chipGroupCategories.addView(chip);
            if (chip.isChecked()) initialChip = chip;
        }
        if (initialChip == null) {
            selectedCategoryId = "all";
            for (int i = 0; i < binding.chipGroupCategories.getChildCount(); i++) {
                Chip chip = (Chip) binding.chipGroupCategories.getChildAt(i);
                if ("all".equals(chip.getTag())) {
                    chip.setChecked(true);
                    break;
                }
            }
        }
    }

    private Chip createChip(String text) {
        Chip chip = new Chip(requireContext());
        chip.setText(text);
        chip.setId(View.generateViewId());
        chip.setCheckable(true);
        chip.setEnsureMinTouchTargetSize(false);
        chip.setChipMinHeight(dp(34));
        chip.setChipBackgroundColor(ContextCompat.getColorStateList(requireContext(),
                R.color.chip_filter_bg));
        chip.setTextColor(ContextCompat.getColorStateList(requireContext(),
                R.color.chip_filter_text));
        chip.setChipStrokeColor(ColorStateList.valueOf(ContextCompat.getColor(
                requireContext(), R.color.divider_soft)));
        chip.setChipStrokeWidth(dp(1));
        chip.setCheckedIconVisible(false);
        return chip;
    }

    private void setUpSearch() {
        binding.exploreSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s == null ? "" : s.toString();
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setUpGuideShortcuts() {
        binding.btnExploreCulture.setOnClickListener(
                v -> openGuide(GuideEntry.SECTION_CULTURE));
        binding.btnExploreShopping.setOnClickListener(
                v -> openGuide(GuideEntry.SECTION_SHOPPING));
        binding.btnExploreTravel.setOnClickListener(
                v -> openGuide(GuideEntry.SECTION_TRAVEL));
        binding.btnExploreEmergency.setOnClickListener(
                v -> openGuide(GuideEntry.SECTION_EMERGENCY));
    }

    private void openGuide(String section) {
        startActivity(GuideSectionActivity.createIntent(requireContext(), section));
        requireActivity().overridePendingTransition(
                R.anim.fade_scale_in, R.anim.fade_scale_out);
    }

    private void updateHeader() {
        if (CITIES_FILTER.equals(selectedCategoryId)) {
            binding.tvExploreTitle.setText(R.string.cities_title);
        } else if (FAVORITES_FILTER.equals(selectedCategoryId)) {
            binding.tvExploreTitle.setText(R.string.favorites_title);
        } else if ("all".equals(selectedCategoryId)) {
            binding.tvExploreTitle.setText(R.string.explore_title);
        } else {
            Category category = CategoryRepository.getInstance().findById(selectedCategoryId);
            binding.tvExploreTitle.setText(category != null
                    ? category.getDisplayName(requireContext())
                    : getString(R.string.explore_title));
        }
    }

    private void applyFilters() {
        if (binding == null) return;
        if (CITIES_FILTER.equals(selectedCategoryId)) {
            applyCityFilters();
            return;
        }
        ensureDestinationGrid();

        Set<String> favorites = favoritesRepository.getFavorites().getValue();
        boolean favoritesOnly = FAVORITES_FILTER.equals(selectedCategoryId);
        List<Destination> results = new ArrayList<>();
        for (Destination destination : destinationRepository.search(query)) {
            if (favoritesOnly) {
                if (favorites != null && favorites.contains(destination.getId())) {
                    results.add(destination);
                }
            } else if ("all".equals(selectedCategoryId)
                    || selectedCategoryId.equals(destination.getCategoryId())) {
                results.add(destination);
            }
        }

        binding.tvExploreResults.setText(
                getString(R.string.explore_results_count, results.size()));
        boolean empty = results.isEmpty();
        binding.layoutExploreEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.recyclerExplore.setVisibility(empty ? View.GONE : View.VISIBLE);
        binding.tvExploreEmptyTitle.setText(favoritesOnly
                ? R.string.favorites_empty_title
                : R.string.explore_empty_title);
        binding.tvExploreEmptyBody.setText(favoritesOnly
                ? R.string.favorites_empty_body
                : R.string.explore_empty_body);

        adapter.submitList(results, favorites);
    }

    private void applyCityFilters() {
        List<City> results = filterCities(query);
        binding.recyclerExplore.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerExplore.setAdapter(cityAdapter);

        binding.tvExploreResults.setText(
                getString(R.string.cities_results, results.size()));
        boolean empty = results.isEmpty();
        binding.layoutExploreEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.recyclerExplore.setVisibility(empty ? View.GONE : View.VISIBLE);
        binding.tvExploreEmptyTitle.setText(R.string.cities_empty_title);
        binding.tvExploreEmptyBody.setText(R.string.cities_empty_body);

        cityAdapter.submitList(results);
    }

    private void ensureDestinationGrid() {
        if (!(binding.recyclerExplore.getLayoutManager() instanceof GridLayoutManager)) {
            binding.recyclerExplore.setLayoutManager(
                    new GridLayoutManager(requireContext(), 2));
        }
        if (binding.recyclerExplore.getAdapter() != adapter) {
            binding.recyclerExplore.setAdapter(adapter);
        }
    }

    private List<City> filterCities(String rawQuery) {
        List<City> results = new ArrayList<>();
        String needle = rawQuery == null ? "" : rawQuery.trim().toLowerCase(Locale.ROOT);
        for (City city : geographyRepository.getCities()) {
            if (needle.isEmpty() || cityMatches(city, needle)) results.add(city);
        }
        results.sort((first, second) -> first.getNameEn()
                .compareToIgnoreCase(second.getNameEn()));
        return results;
    }

    private boolean cityMatches(City city, String needle) {
        if (contains(city.getNameEn(), needle) || contains(city.getNameSo(), needle)
                || contains(city.getNameAr(), needle)
                || contains(city.getRegionNameEn(), needle)
                || contains(city.getRegionNameSo(), needle)
                || contains(city.getRegionNameAr(), needle)) {
            return true;
        }
        for (District district : city.getDistricts()) {
            if (contains(district.getNameEn(), needle)
                    || contains(district.getNameSo(), needle)
                    || contains(district.getNameAr(), needle)) {
                return true;
            }
        }
        return false;
    }

    private boolean contains(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
