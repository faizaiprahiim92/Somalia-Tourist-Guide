package com.somalia.touristguide.data.repositories;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.somalia.touristguide.data.models.Venue;
import com.somalia.touristguide.data.models.VerificationStatus;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VenueRepository {

    private static final String TAG = "VenueRepository";
    private static final String ASSET_PATH = "data/venues.json";

    private static VenueRepository instance;
    private final List<Venue> venues = new ArrayList<>();
    private boolean loaded;

    private VenueRepository() {
    }

    public static synchronized VenueRepository getInstance() {
        if (instance == null) {
            instance = new VenueRepository();
        }
        return instance;
    }

    public synchronized void initialize(Context context) {
        if (loaded || context == null) return;
        loaded = true;
        try (InputStream stream = context.getApplicationContext().getAssets()
                .open(ASSET_PATH)) {
            loadFromJson(readAll(stream));
        } catch (IOException exception) {
            Log.e(TAG, "Unable to load bundled venue directory", exception);
        }
    }

    public synchronized void loadFromJson(String json) {
        if (json == null || json.trim().isEmpty()) return;
        VenueDataset dataset = new Gson().fromJson(json, VenueDataset.class);
        if (dataset == null || dataset.venues == null) return;
        venues.clear();
        for (Venue venue : dataset.venues) {
            if (venue == null || venue.getId() == null) continue;
            if (venue.getVerificationStatus() == null) {
                venue.setVerificationStatus(VerificationStatus.NEEDS_REVIEW.name());
            }
            venues.add(venue);
        }
    }

    public List<Venue> getAll() {
        return new ArrayList<>(venues);
    }

    public List<Venue> getRestaurants() {
        List<Venue> results = new ArrayList<>();
        for (Venue venue : venues) {
            if (!venue.isCafe()) results.add(venue);
        }
        return results;
    }

    public List<Venue> getCafes() {
        List<Venue> results = new ArrayList<>();
        for (Venue venue : venues) {
            if (venue.isCafe()) results.add(venue);
        }
        return results;
    }

    public Venue findById(String id) {
        if (id == null) return null;
        for (Venue venue : venues) {
            if (id.equals(venue.getId())) return venue;
        }
        return null;
    }

    public List<Venue> forCity(String cityId, String category) {
        List<Venue> results = new ArrayList<>();
        for (Venue venue : venues) {
            if (cityId != null && !cityId.isEmpty()
                    && !cityId.equals(venue.getCityId())) continue;
            if (category != null && !category.isEmpty()
                    && !category.equalsIgnoreCase(venue.getCategory())) continue;
            results.add(venue);
        }
        return results;
    }

    public List<Venue> filter(String regionId, String cityId, String districtId,
                              String category, String query) {
        String term = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Venue> results = new ArrayList<>();
        for (Venue venue : venues) {
            if (notEmpty(regionId) && !regionId.equals(venue.getRegionId())) continue;
            if (notEmpty(cityId) && !cityId.equals(venue.getCityId())) continue;
            if (notEmpty(districtId) && !districtId.equals(venue.getDistrictId())) continue;
            if (notEmpty(category) && !venue.matchesFoodCategory(category)) continue;
            if (!term.isEmpty()) {
                String haystack = (safe(venue.getNameEn()) + " " + safe(venue.getNameSo())
                        + " " + safe(venue.getNameAr()) + " " + safe(venue.getCuisine())
                        + " " + safe(venue.getCity()) + " " + safe(venue.getRegion())
                        + " " + safe(venue.getDistrict()) + " " + safe(venue.getAddress()))
                        .toLowerCase(Locale.ROOT);
                if (!haystack.contains(term)) continue;
            }
            results.add(venue);
        }
        return results;
    }

    public List<String> getAllCredits() {
        List<String> credits = new ArrayList<>();
        for (Venue venue : venues) {
            credits.addAll(venue.getImageCreditsOrEmpty());
        }
        return credits;
    }

    public boolean isEmpty() {
        return venues.isEmpty();
    }

    private boolean notEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String readAll(InputStream stream) throws IOException {
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) builder.append(line);
        }
        return builder.toString();
    }

    private static class VenueDataset {
        String version;
        String source;
        List<Venue> venues;
    }
}
