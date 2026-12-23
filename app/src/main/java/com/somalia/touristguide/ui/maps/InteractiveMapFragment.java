package com.somalia.touristguide.ui.maps;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.somalia.touristguide.R;
import com.somalia.touristguide.data.models.Destination;
import com.somalia.touristguide.data.models.Hotel;
import com.somalia.touristguide.data.repositories.DestinationRepository;
import com.somalia.touristguide.data.repositories.HotelRepository;
import com.somalia.touristguide.databinding.FragmentMapBinding;
import com.somalia.touristguide.ui.details.DestinationDetailsActivity;
import com.somalia.touristguide.ui.places.HotelDetailsActivity;
import com.somalia.touristguide.utils.LocaleHelper;

import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;

import java.util.ArrayList;
import java.util.List;

public class InteractiveMapFragment extends Fragment {

    private static final int FILTER_ALL = 0;
    private static final int FILTER_PLACES = 1;
    private static final int FILTER_STAYS = 2;
    private static final String MAP_TAG = "SUPPORT_MAP";

    private FragmentMapBinding binding;
    private MapEntryAdapter adapter;
    private GoogleMap googleMap;
    private MapView osmMapView;
    private int filterMode = FILTER_ALL;
    private String query = "";
    private boolean cameraPositioned;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMapBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new MapEntryAdapter(this::openEntry);
        binding.recyclerMap.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerMap.setAdapter(adapter);

        buildFilterChips();
        setUpSearch();
        setUpMap();
        refresh();
    }

    private void buildFilterChips() {
        addFilterChip(R.string.map_filter_all, FILTER_ALL, true);
        addFilterChip(R.string.map_filter_places, FILTER_PLACES, false);
        addFilterChip(R.string.map_filter_stays, FILTER_STAYS, false);
    }

    private void addFilterChip(int labelRes, int mode, boolean checked) {
        Chip chip = createChip(getString(labelRes));
        chip.setTag(mode);
        chip.setChecked(checked);
        chip.setOnClickListener(v -> {
            chip.setChecked(true);
            filterMode = (Integer) chip.getTag();
            refresh();
        });
        binding.chipGroupMapFilters.addView(chip);
    }

    private Chip createChip(String text) {
        Chip chip = new Chip(requireContext());
        chip.setText(text);
        chip.setId(View.generateViewId());
        chip.setCheckable(true);
        chip.setEnsureMinTouchTargetSize(false);
        chip.setTextSize(13);
        chip.setChipMinHeight(dp(36));
        chip.setChipBackgroundColor(ContextCompat.getColorStateList(requireContext(),
                R.color.chip_filter_bg));
        chip.setTextColor(ContextCompat.getColorStateList(requireContext(),
                R.color.chip_filter_text));
        chip.setChipStrokeColor(ContextCompat.getColorStateList(requireContext(),
                R.color.chip_filter_stroke));
        chip.setChipStrokeWidth(dp(1));
        chip.setCheckedIconVisible(false);
        return chip;
    }

    private void setUpSearch() {
        binding.etMapSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s == null ? "" : s.toString();
                refresh();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setUpMap() {
        binding.mapFallback.setVisibility(View.GONE);
        binding.mapContainer.setVisibility(View.VISIBLE);
        binding.tvMapAttribution.setVisibility(View.GONE);

        if (TextUtils.isEmpty(readApiKey())) {
            setUpOsmMap();
            return;
        }

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentByTag(MAP_TAG);
        if (mapFragment == null) {
            mapFragment = SupportMapFragment.newInstance();
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.mapContainer, mapFragment, MAP_TAG)
                    .commitNow();
        }
        mapFragment.getMapAsync(map -> {
            googleMap = map;
            googleMap.getUiSettings().setMapToolbarEnabled(false);
            updateMarkers(lastEntries);
            positionCamera(lastEntries);
        });
    }

    private void setUpOsmMap() {
        if (osmMapView != null) return;
        osmMapView = new MapView(requireContext());
        osmMapView.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        osmMapView.setMultiTouchControls(true);
        osmMapView.setTilesScaledToDpi(true);
        osmMapView.getController().setZoom(5.5);
        osmMapView.getController().setCenter(new GeoPoint(5.1521, 46.1996));

        binding.mapContainer.addView(osmMapView);
        binding.tvMapAttribution.setVisibility(View.VISIBLE);
        binding.tvMapAttribution.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    android.net.Uri.parse("https://www.openstreetmap.org/copyright"));
            startActivity(intent);
        });

        updateMarkers(lastEntries);
        positionCamera(lastEntries);
    }

    private String readApiKey() {
        try {
            ApplicationInfo info = requireContext().getPackageManager()
                    .getApplicationInfo(requireContext().getPackageName(),
                            PackageManager.GET_META_DATA);
            if (info.metaData == null) return "";
            String key = info.metaData.getString("com.google.android.geo.API_KEY");
            return key == null ? "" : key.trim();
        } catch (PackageManager.NameNotFoundException exception) {
            return "";
        }
    }

    private List<MapEntry> lastEntries = new ArrayList<>();

    private void refresh() {
        if (binding == null || adapter == null) return;

        List<MapEntry> entries = new ArrayList<>();
        if (filterMode == FILTER_ALL || filterMode == FILTER_PLACES) {
            for (Destination destination : DestinationRepository.getInstance().search(query)) {
                entries.add(MapEntry.of(destination));
            }
        }
        if (filterMode == FILTER_ALL || filterMode == FILTER_STAYS) {
            for (Hotel hotel : HotelRepository.getInstance().search(query)) {
                entries.add(MapEntry.of(hotel));
            }
        }

        lastEntries = entries;
        adapter.submitList(entries);
        binding.tvMapCount.setText(getString(R.string.map_count, entries.size()));
        updateMarkers(entries);
        if ((googleMap != null || osmMapView != null) && !cameraPositioned) {
            positionCamera(entries);
        }
    }

    private void updateMarkers(List<MapEntry> entries) {
        if (googleMap != null) {
            updateGoogleMarkers(entries);
        } else if (osmMapView != null) {
            updateOsmMarkers(entries);
        }
    }

    private void updateOsmMarkers(List<MapEntry> entries) {
        osmMapView.getOverlays().clear();
        String language = LocaleHelper.getLanguage(requireContext());
        for (MapEntry entry : entries) {
            if (!entry.hasCoordinates()) continue;
            org.osmdroid.views.overlay.Marker marker =
                    new org.osmdroid.views.overlay.Marker(osmMapView);
            marker.setPosition(new GeoPoint(entry.getLatitude(), entry.getLongitude()));
            marker.setAnchor(org.osmdroid.views.overlay.Marker.ANCHOR_CENTER,
                    org.osmdroid.views.overlay.Marker.ANCHOR_BOTTOM);
            if (entry.isHotel()) {
                marker.setTitle(entry.getHotel().getNameForLanguage(language));
                marker.setSnippet(entry.getHotel().getLocationLine());
            } else {
                marker.setTitle(entry.getDestination().getNameForLanguage(language));
                marker.setSnippet(entry.getDestination().getCity());
            }
            marker.setOnMarkerClickListener((clicked, mapView) -> {
                showMarkerDialog(entry);
                return true;
            });
            osmMapView.getOverlays().add(marker);
        }
        osmMapView.invalidate();
    }

    private void updateGoogleMarkers(List<MapEntry> entries) {
        googleMap.clear();
        for (MapEntry entry : entries) {
            if (!entry.hasCoordinates()) continue;
            LatLng position = new LatLng(entry.getLatitude(), entry.getLongitude());
            MarkerOptions options = new MarkerOptions()
                    .position(position)
                    .icon(BitmapDescriptorFactory.defaultMarker(entry.isHotel()
                            ? BitmapDescriptorFactory.HUE_AZURE
                            : BitmapDescriptorFactory.HUE_ORANGE));
            if (entry.isHotel()) {
                options.title(entry.getHotel().getNameForLanguage(
                        LocaleHelper.getLanguage(requireContext())));
                options.snippet(entry.getHotel().getLocationLine());
            } else {
                options.title(entry.getDestination().getNameForLanguage(
                        LocaleHelper.getLanguage(requireContext())));
                options.snippet(entry.getDestination().getCity());
            }
            Marker marker = googleMap.addMarker(options);
            if (marker != null) marker.setTag(entry);
        }
        googleMap.setOnMarkerClickListener(marker -> {
            Object tag = marker.getTag();
            if (!(tag instanceof MapEntry)) return false;
            marker.showInfoWindow();
            showMarkerDialog((MapEntry) tag);
            return true;
        });
    }

    private void positionCamera(List<MapEntry> entries) {
        if (osmMapView != null) {
            boolean hasPoints = false;
            for (MapEntry entry : entries) {
                if (entry.hasCoordinates()) {
                    hasPoints = true;
                    break;
                }
            }
            if (hasPoints) {
                cameraPositioned = true;
                osmMapView.post(() -> positionOsmCameraNow(entries));
            } else {
                osmMapView.getController().setCenter(new GeoPoint(5.1521, 46.1996));
                osmMapView.getController().setZoom(5.5);
            }
            return;
        }
        if (googleMap == null) return;
        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        int points = 0;
        for (MapEntry entry : entries) {
            if (!entry.hasCoordinates()) continue;
            builder.include(new LatLng(entry.getLatitude(), entry.getLongitude()));
            points++;
        }
        if (points > 0) {
            LatLngBounds bounds = builder.build();
            googleMap.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, dp(72)));
            if (points == 1) {
                googleMap.moveCamera(CameraUpdateFactory.zoomTo(13f));
            }
            cameraPositioned = true;
        } else {
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(
                    new LatLng(5.1521, 46.1996), 5.5f));
        }
    }

    private void positionOsmCameraNow(List<MapEntry> entries) {
        if (osmMapView == null) return;
        double north = -90d;
        double south = 90d;
        double east = -180d;
        double west = 180d;
        double lastLat = 0d;
        double lastLon = 0d;
        int points = 0;
        for (MapEntry entry : entries) {
            if (!entry.hasCoordinates()) continue;
            double lat = entry.getLatitude();
            double lon = entry.getLongitude();
            if (lat > north) north = lat;
            if (lat < south) south = lat;
            if (lon > east) east = lon;
            if (lon < west) west = lon;
            lastLat = lat;
            lastLon = lon;
            points++;
        }
        if (points == 0) return;
        if (points == 1) {
            osmMapView.getController().setCenter(new GeoPoint(lastLat, lastLon));
            osmMapView.getController().setZoom(13.0);
        } else {
            osmMapView.zoomToBoundingBox(
                    new BoundingBox(north, east, south, west), false, dp(48));
        }
    }

    private void showMarkerDialog(@NonNull MapEntry entry) {
        String title;
        String subtitle;
        if (entry.isHotel()) {
            title = entry.getHotel().getNameForLanguage(LocaleHelper.getLanguage(requireContext()));
            subtitle = entry.getHotel().getAddress();
        } else {
            title = entry.getDestination().getNameForLanguage(
                    LocaleHelper.getLanguage(requireContext()));
            subtitle = entry.getDestination().getCity() + ", "
                    + entry.getDestination().getRegion();
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(title)
                .setMessage(subtitle)
                .setPositiveButton(R.string.map_marker_open, (dialog, which) -> openEntry(entry))
                .setNegativeButton(R.string.action_close, null)
                .show();
    }

    private void openEntry(@NonNull MapEntry entry) {
        if (entry.isHotel()) {
            Intent intent = new Intent(requireContext(), HotelDetailsActivity.class);
            intent.putExtra(HotelDetailsActivity.EXTRA_HOTEL_ID, entry.getHotel().getId());
            startActivity(intent);
        } else {
            Intent intent = new Intent(requireContext(), DestinationDetailsActivity.class);
            intent.putExtra(DestinationDetailsActivity.EXTRA_DESTINATION_ID,
                    entry.getDestination().getId());
            startActivity(intent);
        }
        requireActivity().overridePendingTransition(R.anim.fade_scale_in, R.anim.fade_scale_out);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (osmMapView != null) osmMapView.onResume();
    }

    @Override
    public void onPause() {
        if (osmMapView != null) osmMapView.onPause();
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        if (osmMapView != null) {
            osmMapView.onDetach();
            osmMapView = null;
        }
        googleMap = null;
        super.onDestroyView();
        binding = null;
    }
}
