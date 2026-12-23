package com.somalia.touristguide.ui.cities;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.snackbar.Snackbar;
import com.somalia.touristguide.R;
import com.somalia.touristguide.data.models.City;
import com.somalia.touristguide.data.models.Destination;
import com.somalia.touristguide.data.models.District;
import com.somalia.touristguide.data.models.Hotel;
import com.somalia.touristguide.data.models.Region;
import com.somalia.touristguide.data.models.SafetyAlert;
import com.somalia.touristguide.data.models.Venue;
import com.somalia.touristguide.data.repositories.DestinationRepository;
import com.somalia.touristguide.data.repositories.FavoritesRepository;
import com.somalia.touristguide.data.repositories.GeographyRepository;
import com.somalia.touristguide.data.repositories.HotelRepository;
import com.somalia.touristguide.data.repositories.SafetyAlertRepository;
import com.somalia.touristguide.data.repositories.VenueRepository;
import com.somalia.touristguide.databinding.ActivityCityDetailsBinding;
import com.somalia.touristguide.ui.BaseActivity;
import com.somalia.touristguide.ui.details.DestinationDetailsActivity;
import com.somalia.touristguide.ui.home.DestinationCardAdapter;
import com.somalia.touristguide.ui.places.HotelAdapter;
import com.somalia.touristguide.ui.places.HotelDetailsActivity;
import com.somalia.touristguide.ui.places.VenueAdapter;
import com.somalia.touristguide.ui.places.VenueDetailsActivity;
import com.somalia.touristguide.utils.ImageUtils;
import com.somalia.touristguide.utils.LocaleHelper;

import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class CityDetailsActivity extends BaseActivity {

    public static final String EXTRA_CITY_ID = "city_id";
    private static final String MAP_TAG = "city_map";

    private ActivityCityDetailsBinding binding;
    private City city;
    private String language;
    private GoogleMap googleMap;
    private MapView osmMapView;

    private FavoritesRepository favoritesRepository;
    private Set<String> favorites = Collections.emptySet();
    private DestinationCardAdapter attractionsAdapter;
    private HotelAdapter hotelAdapter;
    private VenueAdapter restaurantAdapter;
    private VenueAdapter cafeAdapter;
    private final ArrayList<String> cityGalleryUrls = new ArrayList<>();
    private final ArrayList<String> cityGalleryCredits = new ArrayList<>();
    private List<Destination> cityPlaces = Collections.emptyList();
    private List<Hotel> cityHotels = Collections.emptyList();
    private List<Venue> cityRestaurants = Collections.emptyList();
    private List<Venue> cityCafes = Collections.emptyList();

    public static Intent createIntent(android.content.Context context, String cityId) {
        return new Intent(context, CityDetailsActivity.class)
                .putExtra(EXTRA_CITY_ID, cityId);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCityDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String cityId = getIntent().getStringExtra(EXTRA_CITY_ID);
        city = GeographyRepository.getInstance().findCity(cityId);
        if (city == null) {
            Toast.makeText(this, R.string.city_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        language = LocaleHelper.getLanguage(this);
        favoritesRepository = FavoritesRepository.getInstance(this);

        bindHeader();
        bindGeography();
        bindPlaces();
        bindVenues();
        bindSafety();
        bindMap();
        binding.btnCityBack.setOnClickListener(v -> finish());

        favoritesRepository.getFavorites().observe(this, keys -> {
            favorites = keys == null ? Collections.emptySet() : keys;
            submitCityLists();
        });
    }

    private void bindHeader() {
        List<Destination> cityPlaces = DestinationRepository.getInstance()
                .getByCityId(city.getId());

        collectCityGallery(cityPlaces);

        Destination hero = null;
        for (Destination place : cityPlaces) {
            if (place.getPrimaryImageUrl() != null) {
                hero = place;
                break;
            }
        }
        if (hero != null) {
            ImageUtils.loadDestinationImage(binding.ivCityHero, hero.getPrimaryImageUrl());
            final Destination heroPlace = hero;
            binding.ivCityHero.setOnClickListener(v -> openCityGallery(heroPlace));
            String credit = hero.getPrimaryImageCredit();
            if (TextUtils.isEmpty(credit)) {
                binding.tvCityImageCredit.setVisibility(View.GONE);
            } else {
                binding.tvCityImageCredit.setVisibility(View.VISIBLE);
                binding.tvCityImageCredit.setText(
                        getString(R.string.details_photo_credit, credit));
            }
        } else {
            binding.tvCityImageCredit.setVisibility(View.GONE);
            binding.ivCityHero.setOnClickListener(null);
        }
        binding.tvCityGalleryHint.setVisibility(
                cityGalleryUrls.size() > 1 ? View.VISIBLE : View.GONE);

        binding.tvCityName.setText(city.getNameForLanguage(language));
        binding.tvCityRegion.setText(getString(R.string.city_region_label,
                city.getRegionForLanguage(language)).toUpperCase(Locale.getDefault()));
    }

    private void collectCityGallery(List<Destination> places) {
        cityGalleryUrls.clear();
        cityGalleryCredits.clear();
        Set<String> seen = new HashSet<>();
        for (Destination place : places) {
            List<String> images = place.getImagesOrEmpty();
            for (int i = 0; i < images.size(); i++) {
                String url = images.get(i);
                if (TextUtils.isEmpty(url) || !seen.add(url)) continue;
                cityGalleryUrls.add(url);
                String credit = place.getImageCreditAt(i);
                cityGalleryCredits.add(credit == null ? "" : credit);
            }
        }
    }

    private void openCityGallery(Destination hero) {
        if (cityGalleryUrls.isEmpty()) return;
        int startIndex = 0;
        String heroUrl = hero.getPrimaryImageUrl();
        if (heroUrl != null) {
            int index = cityGalleryUrls.indexOf(heroUrl);
            if (index >= 0) startIndex = index;
        }
        Intent intent = new Intent(this,
                com.somalia.touristguide.ui.gallery.ImageGalleryActivity.class);
        intent.putStringArrayListExtra(
                com.somalia.touristguide.ui.gallery.ImageGalleryActivity.EXTRA_IMAGE_URLS,
                cityGalleryUrls);
        intent.putStringArrayListExtra(
                com.somalia.touristguide.ui.gallery.ImageGalleryActivity.EXTRA_IMAGE_CREDITS,
                cityGalleryCredits);
        intent.putExtra(
                com.somalia.touristguide.ui.gallery.ImageGalleryActivity.EXTRA_START_INDEX,
                startIndex);
        intent.putExtra(com.somalia.touristguide.ui.gallery.ImageGalleryActivity.EXTRA_TITLE,
                city.getNameEn());
        startActivity(intent);
    }

    private void bindGeography() {
        Region region = GeographyRepository.getInstance().findRegion(city.getRegionId());
        String regionName = region != null
                ? region.getNameForLanguage(language) : city.getRegionForLanguage(language);

        int summaryRes = R.string.city_overview_city;
        if (City.TYPE_CAPITAL.equals(city.getType())) {
            summaryRes = R.string.city_overview_capital;
        } else if (City.TYPE_COASTAL.equals(city.getType())) {
            summaryRes = R.string.city_overview_coastal;
        }
        binding.tvCitySummary.setText(getString(summaryRes,
                city.getNameForLanguage(language), regionName));

        binding.tvCityCoordinates.setText(getString(R.string.label_value_format,
                getString(R.string.city_coordinates),
                String.format(Locale.US, "%.4f, %.4f",
                        city.getLatitude(), city.getLongitude())));

        List<District> districts = city.getDistricts();
        if (!districts.isEmpty()) {
            binding.tvCityDistricts.setVisibility(View.VISIBLE);
            String count = districts.size() == 1
                    ? getString(R.string.city_district_count_one, districts.size())
                    : getString(R.string.city_district_count, districts.size());
            StringBuilder names = new StringBuilder(count).append(": ");
            int limit = Math.min(districts.size(), 6);
            for (int i = 0; i < limit; i++) {
                if (i > 0) names.append(" · ");
                names.append(districts.get(i).getNameForLanguage(language));
            }
            binding.tvCityDistricts.setText(names.toString());
        } else {
            binding.tvCityDistricts.setVisibility(View.GONE);
        }
    }

    private void bindPlaces() {
        cityPlaces = DestinationRepository.getInstance().getByCityId(city.getId());
        attractionsAdapter = new DestinationCardAdapter(
                new DestinationCardAdapter.Listener() {
                    @Override
                    public void onDestinationClick(Destination destination) {
                        startActivity(new Intent(CityDetailsActivity.this,
                                DestinationDetailsActivity.class)
                                .putExtra(DestinationDetailsActivity.EXTRA_DESTINATION_ID,
                                        destination.getId()));
                    }

                    @Override
                    public void onFavoriteClick(Destination destination) {
                        toggleFavorite(FavoritesRepository.TYPE_DESTINATION,
                                destination.getId());
                    }
                });
        binding.rvCityAttractions.setAdapter(attractionsAdapter);
        setSectionState(!cityPlaces.isEmpty(), binding.tvAttractionsEmpty,
                binding.rvCityAttractions, binding.tvAttractionsCount,
                getString(R.string.city_place_count, cityPlaces.size()));

        cityHotels = HotelRepository.getInstance().getByCityId(city.getId());
        hotelAdapter = new HotelAdapter(new HotelAdapter.Listener() {
            @Override
            public void onHotelClick(Hotel hotel) {
                startActivity(new Intent(CityDetailsActivity.this,
                        HotelDetailsActivity.class)
                        .putExtra(HotelDetailsActivity.EXTRA_HOTEL_ID, hotel.getId()));
            }

            @Override
            public void onFavoriteClick(Hotel hotel) {
                toggleFavorite(FavoritesRepository.TYPE_HOTEL, hotel.getId());
            }
        });
        binding.rvCityHotels.setAdapter(hotelAdapter);
        setSectionState(!cityHotels.isEmpty(), binding.tvHotelsEmpty,
                binding.rvCityHotels, binding.tvHotelsCount,
                getString(R.string.city_hotel_count, cityHotels.size()));
        submitCityLists();
    }

    private void bindVenues() {
        VenueRepository repository = VenueRepository.getInstance();
        cityRestaurants = repository.forCity(
                city.getId(), Venue.CATEGORY_RESTAURANT);

        cityCafes = new ArrayList<>();
        for (Venue venue : repository.forCity(city.getId(), null)) {
            if (venue.isCafe()) cityCafes.add(venue);
        }

        VenueAdapter.Listener listener = new VenueAdapter.Listener() {
            @Override
            public void onVenueClick(@NonNull Venue venue) {
                startActivity(VenueDetailsActivity.createIntent(
                        CityDetailsActivity.this, venue.getId()));
            }

            @Override
            public void onFavoriteClick(@NonNull Venue venue) {
                toggleFavorite(FavoritesRepository.TYPE_VENUE, venue.getId());
            }
        };

        restaurantAdapter = new VenueAdapter(listener);
        binding.rvCityRestaurants.setAdapter(restaurantAdapter);
        setSectionState(!cityRestaurants.isEmpty(), binding.tvRestaurantsEmpty,
                binding.rvCityRestaurants, binding.tvRestaurantsCount,
                getString(R.string.city_venue_count, cityRestaurants.size()));

        cafeAdapter = new VenueAdapter(listener);
        binding.rvCityCafes.setAdapter(cafeAdapter);
        setSectionState(!cityCafes.isEmpty(), binding.tvCafesEmpty,
                binding.rvCityCafes, binding.tvCafesCount,
                getString(R.string.city_venue_count, cityCafes.size()));
        submitCityLists();
    }

    private void submitCityLists() {
        if (attractionsAdapter != null) {
            attractionsAdapter.submitList(cityPlaces, favorites);
        }
        if (hotelAdapter != null) {
            hotelAdapter.submitList(cityHotels, favorites);
        }
        if (restaurantAdapter != null) {
            restaurantAdapter.submitList(cityRestaurants, favorites);
        }
        if (cafeAdapter != null) {
            cafeAdapter.submitList(cityCafes, favorites);
        }
    }

    private void toggleFavorite(String type, String id) {
        boolean saved = favoritesRepository.toggle(type, id);
        Snackbar.make(binding.getRoot(), saved
                        ? R.string.details_added_favorite
                        : R.string.details_removed_favorite,
                Snackbar.LENGTH_SHORT).show();
    }

    private void setSectionState(boolean hasItems, View emptyView, View listView,
                                 android.widget.TextView countView, String count) {
        emptyView.setVisibility(hasItems ? View.GONE : View.VISIBLE);
        listView.setVisibility(hasItems ? View.VISIBLE : View.GONE);
        countView.setText(count);
    }

    private void bindSafety() {
        List<SafetyAlert> alerts = SafetyAlertRepository.getInstance()
                .getForCity(city.getId());
        if (alerts.isEmpty()) {
            binding.tvCitySafety.setText(R.string.city_safety_none);
            return;
        }
        StringBuilder body = new StringBuilder();
        for (SafetyAlert alert : alerts) {
            if (body.length() > 0) body.append("\n\n");
            body.append(alert.getTitleForLanguage(language));
            String detail = alert.getBodyForLanguage(language);
            if (!TextUtils.isEmpty(detail)) body.append("\n").append(detail);
        }
        binding.tvCitySafety.setText(body.toString());
    }

    private void bindMap() {
        boolean hasCoordinates = city.getLatitude() != 0d && city.getLongitude() != 0d;
        binding.tvCityMapCoordinates.setText(hasCoordinates
                ? String.format(Locale.US, "%.4f, %.4f",
                city.getLatitude(), city.getLongitude())
                : getString(R.string.city_coordinates));
        binding.btnCityOpenMaps.setEnabled(hasCoordinates);
        binding.btnCityOpenMaps.setOnClickListener(v -> openCoordinates(
                city.getLatitude(), city.getLongitude(),
                city.getNameForLanguage(language)));

        binding.tvCityMapAttribution.setVisibility(View.GONE);
        if (!hasCoordinates) {
            binding.tvCityMapFallback.setVisibility(View.VISIBLE);
            return;
        }
        binding.tvCityMapFallback.setVisibility(View.GONE);

        if (TextUtils.isEmpty(readApiKey())) {
            bindOsmMap();
            return;
        }

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentByTag(MAP_TAG);
        if (mapFragment == null) {
            mapFragment = SupportMapFragment.newInstance();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.cityMapContainer, mapFragment, MAP_TAG)
                    .commitNow();
        }
        mapFragment.getMapAsync(map -> {
            googleMap = map;
            googleMap.getUiSettings().setMapToolbarEnabled(false);
            googleMap.getUiSettings().setZoomControlsEnabled(false);
            LatLng position = new LatLng(city.getLatitude(), city.getLongitude());
            googleMap.addMarker(new MarkerOptions()
                    .position(position)
                    .title(city.getNameForLanguage(language)));
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 12f));
        });
    }

    private void bindOsmMap() {
        if (osmMapView != null) return;
        osmMapView = new MapView(this);
        osmMapView.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        osmMapView.setMultiTouchControls(true);
        osmMapView.setTilesScaledToDpi(true);

        GeoPoint point = new GeoPoint(city.getLatitude(), city.getLongitude());
        osmMapView.getController().setZoom(12.0);
        osmMapView.getController().setCenter(point);

        Marker marker = new Marker(osmMapView);
        marker.setPosition(point);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marker.setTitle(city.getNameForLanguage(language));
        osmMapView.getOverlays().add(marker);
        osmMapView.invalidate();

        binding.cityMapContainer.addView(osmMapView);
        binding.tvCityMapAttribution.setVisibility(View.VISIBLE);
        binding.tvCityMapAttribution.setOnClickListener(v ->
                openUrl("https://www.openstreetmap.org/copyright"));
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (android.content.ActivityNotFoundException exception) {
            Toast.makeText(this, R.string.error_no_app, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (osmMapView != null) osmMapView.onResume();
    }

    @Override
    protected void onPause() {
        if (osmMapView != null) osmMapView.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (osmMapView != null) {
            osmMapView.onDetach();
            osmMapView = null;
        }
        super.onDestroy();
    }

    private void openCoordinates(double latitude, double longitude, String label) {
        String query = latitude + "," + longitude;
        Uri uri = Uri.parse("geo:" + query + "?q=" + query
                + "(" + Uri.encode(label) + ")");
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (android.content.ActivityNotFoundException exception) {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps/search/?api=1&query=" + query)));
        }
    }

    private String readApiKey() {
        try {
            ApplicationInfo info = getPackageManager().getApplicationInfo(
                    getPackageName(), PackageManager.GET_META_DATA);
            if (info.metaData == null) return "";
            String key = info.metaData.getString("com.google.android.geo.API_KEY");
            return key == null ? "" : key.trim();
        } catch (PackageManager.NameNotFoundException exception) {
            return "";
        }
    }
}
