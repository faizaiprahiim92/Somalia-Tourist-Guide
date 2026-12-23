package com.somalia.touristguide.data.repositories;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.somalia.touristguide.data.models.City;
import com.somalia.touristguide.data.models.District;
import com.somalia.touristguide.data.models.Region;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class GeographyRepository {

    private static final String TAG = "GeographyRepository";
    private static final String ASSET_PATH = "data/geography.json";

    private static GeographyRepository instance;
    private final List<Region> regions = new ArrayList<>();
    private boolean loaded;
    private String datasetVersion = "";
    private String datasetSource = "";

    private GeographyRepository() {
    }

    public static synchronized GeographyRepository getInstance() {
        if (instance == null) {
            instance = new GeographyRepository();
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
            Log.e(TAG, "Unable to load bundled geography dataset", exception);
        }
    }

    public synchronized void loadFromJson(String json) {
        if (json == null || json.trim().isEmpty()) return;
        GeographyDataset dataset = new Gson().fromJson(json, GeographyDataset.class);
        if (dataset == null || dataset.regions == null) return;

        regions.clear();
        for (Region region : dataset.regions) {
            if (region == null || region.getId() == null) continue;
            for (City city : region.getCities()) {
                city.setRegionId(region.getId());
                city.setRegionNameEn(region.getNameEn());
                city.setRegionNameSo(region.getNameSo());
                city.setRegionNameAr(region.getNameAr());
                for (District district : city.getDistricts()) {
                    district.setCityId(city.getId());
                    district.setRegionId(region.getId());
                }
            }
            regions.add(region);
        }
        datasetVersion = dataset.version == null ? "" : dataset.version;
        datasetSource = dataset.source == null ? "" : dataset.source;
    }

    public List<Region> getRegions() {
        return new ArrayList<>(regions);
    }

    public List<City> getCities() {
        List<City> cities = new ArrayList<>();
        for (Region region : regions) {
            cities.addAll(region.getCities());
        }
        return cities;
    }

    public List<City> getCitiesForRegion(String regionId) {
        Region region = findRegion(regionId);
        return region == null ? new ArrayList<>() : new ArrayList<>(region.getCities());
    }

    public List<District> getDistricts(String regionId, String cityId) {
        City city = findCity(cityId);
        if (city == null) return new ArrayList<>();
        if (regionId != null && !regionId.isEmpty()
                && !regionId.equals(city.getRegionId())) {
            return new ArrayList<>();
        }
        return new ArrayList<>(city.getDistricts());
    }

    public Region findRegion(String regionId) {
        if (regionId == null) return null;
        for (Region region : regions) {
            if (regionId.equals(region.getId())) return region;
        }
        return null;
    }

    public City findCity(String cityId) {
        if (cityId == null) return null;
        for (Region region : regions) {
            for (City city : region.getCities()) {
                if (cityId.equals(city.getId())) return city;
            }
        }
        return null;
    }

    public District findDistrict(String districtId) {
        if (districtId == null) return null;
        for (Region region : regions) {
            for (City city : region.getCities()) {
                for (District district : city.getDistricts()) {
                    if (districtId.equals(district.getId())) return district;
                }
            }
        }
        return null;
    }

    public Region findRegionForCity(String cityId) {
        City city = findCity(cityId);
        return city == null ? null : findRegion(city.getRegionId());
    }

    public City findCityByName(String name) {
        if (name == null) return null;
        String needle = name.trim();
        for (City city : getCities()) {
            if (needle.equalsIgnoreCase(safe(city.getNameEn()))
                    || needle.equalsIgnoreCase(safe(city.getNameSo()))
                    || needle.equalsIgnoreCase(safe(city.getNameAr()))) {
                return city;
            }
        }
        return null;
    }

    public Region findRegionByName(String name) {
        if (name == null) return null;
        String needle = name.trim();
        for (Region region : regions) {
            if (needle.equalsIgnoreCase(safe(region.getNameEn()))
                    || needle.equalsIgnoreCase(safe(region.getNameSo()))
                    || needle.equalsIgnoreCase(safe(region.getNameAr()))) {
                return region;
            }
        }
        return null;
    }

    public List<City> searchCities(String query) {
        String term = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (term.isEmpty()) return getCities();
        List<City> results = new ArrayList<>();
        for (City city : getCities()) {
            String haystack = (safe(city.getNameEn()) + " " + safe(city.getNameSo())
                    + " " + safe(city.getNameAr()) + " " + safe(city.getRegionNameEn())
                    + " " + safe(city.getRegionNameSo()) + " " + safe(city.getRegionNameAr()))
                    .toLowerCase(Locale.ROOT);
            if (haystack.contains(term)) results.add(city);
        }
        return results;
    }

    public List<City> getCoastalCities() {
        List<City> cities = new ArrayList<>();
        for (City city : getCities()) {
            if (City.TYPE_COASTAL.equals(city.getType())
                    || City.TYPE_CAPITAL.equals(city.getType())) {
                cities.add(city);
            }
        }
        return cities;
    }

    public Set<String> getTypes() {
        Set<String> types = new LinkedHashSet<>();
        for (City city : getCities()) {
            types.add(city.getType());
        }
        return Collections.unmodifiableSet(types);
    }

    public String getDatasetVersion() {
        return datasetVersion;
    }

    public String getDatasetSource() {
        return datasetSource;
    }

    public int getRegionCount() {
        return regions.size();
    }

    public int getCityCount() {
        return getCities().size();
    }

    public int getDistrictCount() {
        int count = 0;
        for (Region region : regions) {
            for (City city : region.getCities()) {
                count += city.getDistricts().size();
            }
        }
        return count;
    }

    private String readAll(InputStream stream) throws IOException {
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }
        return builder.toString();
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private static class GeographyDataset {
        String version;
        String source;
        List<Region> regions;
    }
}
