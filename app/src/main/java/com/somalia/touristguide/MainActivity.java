package com.somalia.touristguide;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.somalia.touristguide.databinding.ActivityMainBinding;
import com.somalia.touristguide.data.models.Destination;
import com.somalia.touristguide.ui.BaseActivity;
import com.somalia.touristguide.ui.details.DestinationDetailsActivity;
import com.somalia.touristguide.ui.explore.ExploreFragment;
import com.somalia.touristguide.ui.guides.GuideSectionActivity;
import com.somalia.touristguide.ui.home.HomeFragment;
import com.somalia.touristguide.ui.maps.InteractiveMapFragment;
import com.somalia.touristguide.ui.places.FoodDiningActivity;
import com.somalia.touristguide.ui.places.PlacesStaysFragment;
import com.somalia.touristguide.ui.settings.SettingsFragment;

public class MainActivity extends BaseActivity implements HomeFragment.Navigator {

    private static final String KEY_SELECTED_TAB = "selected_tab";

    private ActivityMainBinding binding;
    private int selectedTabId = -1;
    private OnBackPressedCallback backCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (savedInstanceState == null) {
            switchTo(R.id.nav_home);
        } else {
            selectedTabId = savedInstanceState.getInt(KEY_SELECTED_TAB, R.id.nav_home);
        }

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == selectedTabId
                    && getSupportFragmentManager().findFragmentById(R.id.fragmentContainer) != null) {
                return true;
            }
            switchTo(itemId);
            return true;
        });

        backCallback = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                if (selectedTabId != R.id.nav_home) {
                    binding.bottomNavigation.setSelectedItemId(R.id.nav_home);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        };
        getOnBackPressedDispatcher().addCallback(this, backCallback);
    }

    private void switchTo(int itemId) {
        Fragment fragment;
        String tag;
        if (itemId == R.id.nav_home) {
            fragment = new HomeFragment();
            tag = "HOME_FRAGMENT";
        } else if (itemId == R.id.nav_explore) {
            fragment = new ExploreFragment();
            tag = "EXPLORE_FRAGMENT";
        } else if (itemId == R.id.nav_map) {
            fragment = new InteractiveMapFragment();
            tag = "MAP_FRAGMENT";
        } else if (itemId == R.id.nav_places) {
            fragment = new PlacesStaysFragment();
            tag = "PLACES_FRAGMENT";
        } else if (itemId == R.id.nav_settings) {
            fragment = new SettingsFragment();
            tag = "SETTINGS_FRAGMENT";
        } else {
            return;
        }

        selectedTabId = itemId;
        if (backCallback != null) {
            backCallback.setEnabled(itemId != R.id.nav_home);
        }
        loadFragment(fragment, tag);
    }

    private void loadFragment(Fragment fragment, String tag) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragmentContainer, fragment, tag)
                .commit();
    }

    @Override
    public void openSearch() {
        selectExploreTab();
    }

    @Override
    public void openAllDestinations() {
        selectExploreTab();
    }

    @Override
    public void openCategory(String categoryId, String categoryName) {
        selectedTabId = R.id.nav_explore;
        binding.bottomNavigation.getMenu().findItem(R.id.nav_explore).setChecked(true);
        if (backCallback != null) {
            backCallback.setEnabled(true);
        }
        loadFragment(ExploreFragment.newInstance(categoryId, categoryName), "EXPLORE_FRAGMENT");
    }

    @Override
    public void openDestination(@NonNull Destination destination) {
        Intent intent = new Intent(this, DestinationDetailsActivity.class);
        intent.putExtra(DestinationDetailsActivity.EXTRA_DESTINATION_ID, destination.getId());
        startActivity(intent);
        overridePendingTransition(R.anim.fade_scale_in, R.anim.fade_scale_out);
    }

    @Override
    public void openPlacesStays() {
        binding.bottomNavigation.setSelectedItemId(R.id.nav_places);
    }

    @Override
    public void openHotel(@NonNull com.somalia.touristguide.data.models.Hotel hotel) {
        Intent intent = new Intent(this,
                com.somalia.touristguide.ui.places.HotelDetailsActivity.class);
        intent.putExtra(com.somalia.touristguide.ui.places.HotelDetailsActivity.EXTRA_HOTEL_ID,
                hotel.getId());
        startActivity(intent);
        overridePendingTransition(R.anim.fade_scale_in, R.anim.fade_scale_out);
    }

    @Override
    public void openGuide(@NonNull String section) {
        startActivity(GuideSectionActivity.createIntent(this, section));
        overridePendingTransition(R.anim.fade_scale_in, R.anim.fade_scale_out);
    }

    @Override
    public void openFoodDining() {
        startActivity(FoodDiningActivity.createIntent(this));
        overridePendingTransition(R.anim.fade_scale_in, R.anim.fade_scale_out);
    }

    private void selectExploreTab() {
        if (selectedTabId == R.id.nav_explore) {
            Fragment current = getSupportFragmentManager()
                    .findFragmentById(R.id.fragmentContainer);
            if (current instanceof ExploreFragment) return;
        }
        binding.bottomNavigation.setSelectedItemId(R.id.nav_explore);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SELECTED_TAB, selectedTabId);
    }
}
