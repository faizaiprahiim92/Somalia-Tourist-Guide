package com.somalia.touristguide.ui.places;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.somalia.touristguide.R;
import com.somalia.touristguide.data.models.City;
import com.somalia.touristguide.data.models.District;
import com.somalia.touristguide.data.models.Hotel;
import com.somalia.touristguide.data.models.Region;
import com.somalia.touristguide.data.repositories.FavoritesRepository;
import com.somalia.touristguide.data.repositories.GeographyRepository;
import com.somalia.touristguide.data.repositories.HotelRepository;
import com.somalia.touristguide.databinding.FragmentPlacesStaysBinding;
import com.somalia.touristguide.ui.cities.CityDetailsActivity;
import com.somalia.touristguide.utils.LocaleHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class PlacesStaysFragment extends Fragment {

    private static final String TYPE_STAYS = "stays";

    private FragmentPlacesStaysBinding binding;
    private HotelAdapter hotelAdapter;
    private final HotelRepository hotelRepository = HotelRepository.getInstance();
    private final GeographyRepository geography = GeographyRepository.getInstance();
    private FavoritesRepository favoritesRepository;
    private Set<String> favorites = Collections.emptySet();

    private String selectedType;
    private String selectedRegion;
    private String selectedCity;
    private String selectedDistrict;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPlacesStaysBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        favoritesRepository = FavoritesRepository.getInstance(requireContext());
        hotelAdapter = new HotelAdapter(new HotelAdapter.Listener() {
            @Override
            public void onHotelClick(@NonNull Hotel hotel) {
                if (getContext() == null) return;
                startActivity(new Intent(getContext(), HotelDetailsActivity.class)
                        .putExtra(HotelDetailsActivity.EXTRA_HOTEL_ID, hotel.getId()));
            }

            @Override
            public void onFavoriteClick(@NonNull Hotel hotel) {
                boolean saved = favoritesRepository.toggle(
                        FavoritesRepository.TYPE_HOTEL, hotel.getId());
                Snackbar.make(binding.getRoot(), saved
                                ? R.string.details_added_favorite
                                : R.string.details_removed_favorite,
                        Snackbar.LENGTH_SHORT).show();
            }
        });
        hotelAdapter.setFillWidth(true);

        binding.rvHotels.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvHotels.setAdapter(hotelAdapter);

        binding.btnClearSearch.setOnClickListener(v -> binding.etSearch.setText(""));
        binding.btnOpenFood.setOnClickListener(v -> {
            if (getContext() == null) return;
            startActivity(FoodDiningActivity.createIntent(getContext()));
        });
        binding.btnOpenCityGuide.setOnClickListener(v -> {
            City city = findSelectedCity();
            if (city == null || getContext() == null) return;
            startActivity(CityDetailsActivity.createIntent(getContext(), city.getId()));
        });
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.btnClearSearch.setVisibility(
                        TextUtils.isEmpty(s) ? View.GONE : View.VISIBLE);
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        rebuildTypeChips();
        rebuildRegionChips();
        favoritesRepository.getFavorites().observe(getViewLifecycleOwner(), keys -> {
            favorites = keys == null ? Collections.emptySet() : keys;
            applyFilter();
        });
    }

    private void rebuildTypeChips() {
        binding.chipGroupType.removeAllViews();
        binding.chipGroupType.setOnCheckedChangeListener(null);
        addTypeChip(null, getString(R.string.places_filter_all));
        addTypeChip(TYPE_STAYS, getString(R.string.places_filter_stays));

        binding.chipGroupType.setOnCheckedChangeListener((chipGroup, checkedId) -> {
            if (checkedId == View.NO_ID) return;
            View chip = chipGroup.findViewById(checkedId);
            if (chip == null) return;
            Object tag = chip.getTag();
            String value = tag == null ? "" : tag.toString();
            selectedType = value.isEmpty() ? null : value;
            applyFilter();
        });
    }

    private void addTypeChip(@Nullable String value, String label) {
        Chip chip = createChip(label);
        chip.setId(View.generateViewId());
        chip.setTag(value == null ? "" : value);
        chip.setChecked(value == null ? selectedType == null : value.equals(selectedType));
        binding.chipGroupType.addView(chip);
    }

    private void rebuildRegionChips() {
        List<String> regions = new ArrayList<>();
        for (Region region : geography.getRegions()) {
            regions.add(region.getNameEn());
        }
        buildChips(binding.chipGroupRegions, regions, selectedRegion,
                getString(R.string.places_all_regions), value -> {
                    selectedRegion = value;
                    selectedCity = null;
                    selectedDistrict = null;
                    rebuildCityChips();
                    applyFilter();
                });
        rebuildCityChips();
    }

    private void rebuildCityChips() {
        List<String> cities = new ArrayList<>();
        Region region = findSelectedRegion();
        if (region == null) {
            for (City city : geography.getCities()) cities.add(city.getNameEn());
        } else {
            for (City city : geography.getCitiesForRegion(region.getId())) {
                cities.add(city.getNameEn());
            }
        }
        buildChips(binding.chipGroupCities, cities, selectedCity,
                getString(R.string.places_all_cities), value -> {
                    selectedCity = value;
                    selectedDistrict = null;
                    rebuildDistrictChips();
                    applyFilter();
                });
        rebuildDistrictChips();
    }

    private void rebuildDistrictChips() {
        List<String> districts = new ArrayList<>();
        City city = findSelectedCity();
        if (city != null) {
            for (District district : city.getDistricts()) {
                districts.add(district.getNameEn());
            }
        }
        binding.chipGroupDistricts.setVisibility(districts.isEmpty() ? View.GONE : View.VISIBLE);
        buildChips(binding.chipGroupDistricts, districts, selectedDistrict,
                getString(R.string.places_all_districts), value -> {
                    selectedDistrict = value;
                    applyFilter();
                });
    }

    @Nullable
    private Region findSelectedRegion() {
        return selectedRegion == null ? null : geography.findRegionByName(selectedRegion);
    }

    @Nullable
    private City findSelectedCity() {
        if (selectedCity != null) {
            City city = geography.findCityByName(selectedCity);
            if (city != null) return city;
        }
        return null;
    }

    @Nullable
    private District findSelectedDistrict(@Nullable City city) {
        if (city == null || selectedDistrict == null) return null;
        for (District district : city.getDistricts()) {
            if (selectedDistrict.equals(district.getNameEn())) return district;
        }
        return null;
    }

    private void updateCityGuide() {
        City city = findSelectedCity();
        binding.cardCityGuide.setVisibility(city == null ? View.GONE : View.VISIBLE);
        if (city == null) return;
        binding.tvCityGuideName.setText(city.getNameForLanguage(
                LocaleHelper.getLanguage(requireContext())));
    }

    private void buildChips(ChipGroup group, List<String> values, String selected,
                            String allLabel, @NonNull SelectionListener listener) {
        group.removeAllViews();
        group.setOnCheckedChangeListener(null);

        List<String> options = new ArrayList<>();
        options.add(null);
        options.addAll(values);

        for (String option : options) {
            String label = option == null ? allLabel : option;
            Chip chip = createChip(label);
            chip.setId(View.generateViewId());
            chip.setTag(option == null ? "" : option);
            chip.setChecked(option == null ? selected == null : option.equals(selected));
            group.addView(chip);
        }

        group.setOnCheckedChangeListener((chipGroup, checkedId) -> {
            if (checkedId == View.NO_ID) return;
            View chip = chipGroup.findViewById(checkedId);
            if (chip == null) return;
            Object tag = chip.getTag();
            String value = tag == null ? "" : tag.toString();
            listener.onSelected(value.isEmpty() ? null : value);
        });
    }

    private Chip createChip(String text) {
        Chip chip = new Chip(requireContext());
        chip.setText(text);
        chip.setCheckable(true);
        chip.setClickable(true);
        chip.setCheckedIconVisible(false);
        chip.setEnsureMinTouchTargetSize(false);
        chip.setTextSize(13);
        chip.setMinHeight(dp(38));
        chip.setChipBackgroundColor(
                ContextCompat.getColorStateList(requireContext(), R.color.chip_filter_bg));
        chip.setTextColor(
                ContextCompat.getColorStateList(requireContext(), R.color.chip_filter_text));
        chip.setChipStrokeColor(
                ContextCompat.getColorStateList(requireContext(), R.color.chip_filter_stroke));
        chip.setChipStrokeWidth(dp(1));
        chip.setChipCornerRadius(dp(19));
        return chip;
    }

    private void applyFilter() {
        if (binding == null || hotelAdapter == null) return;

        String query = binding.etSearch.getText() == null
                ? "" : binding.etSearch.getText().toString();

        List<Hotel> hotels = hotelRepository.filter(
                selectedRegion, selectedCity, selectedDistrict, query);
        hotelAdapter.submitList(hotels, favorites);

        int count = hotels.size();
        binding.tvPlacesCount.setText(getResources().getQuantityString(
                R.plurals.places_count, count, count));
        binding.tvPlacesEmpty.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
        binding.rvHotels.setVisibility(count == 0 ? View.GONE : View.VISIBLE);
        updateCityGuide();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private interface SelectionListener {
        void onSelected(@Nullable String value);
    }
}
