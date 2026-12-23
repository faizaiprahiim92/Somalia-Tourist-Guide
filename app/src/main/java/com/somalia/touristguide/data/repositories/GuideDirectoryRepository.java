package com.somalia.touristguide.data.repositories;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.somalia.touristguide.data.models.GuideEntry;
import com.somalia.touristguide.data.models.VerificationStatus;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class GuideDirectoryRepository {

    private static final String TAG = "GuideDirectoryRepo";
    private static final String ASSET_PATH = "data/guide_directory.json";

    private static GuideDirectoryRepository instance;
    private final List<GuideEntry> entries = new ArrayList<>();
    private boolean loaded;

    private GuideDirectoryRepository() {
    }

    public static synchronized GuideDirectoryRepository getInstance() {
        if (instance == null) {
            instance = new GuideDirectoryRepository();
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
            Log.e(TAG, "Unable to load bundled guide directory", exception);
        }
    }

    public synchronized void loadFromJson(String json) {
        if (json == null || json.trim().isEmpty()) return;
        GuideDataset dataset = new Gson().fromJson(json, GuideDataset.class);
        if (dataset == null || dataset.entries == null) return;
        entries.clear();
        for (GuideEntry entry : dataset.entries) {
            if (entry == null || entry.getId() == null
                    || entry.getSection() == null) continue;
            if (entry.getVerificationStatus() == null) {
                entry.setVerificationStatus(VerificationStatus.NEEDS_REVIEW.name());
            }
            entries.add(entry);
        }
    }

    public List<GuideEntry> getAll() {
        return new ArrayList<>(entries);
    }

    public List<GuideEntry> getBySection(String section) {
        List<GuideEntry> results = new ArrayList<>();
        if (section == null) return results;
        for (GuideEntry entry : entries) {
            if (section.equals(entry.getSection())) results.add(entry);
        }
        return results;
    }

    public GuideEntry findById(String id) {
        if (id == null) return null;
        for (GuideEntry entry : entries) {
            if (id.equals(entry.getId())) return entry;
        }
        return null;
    }

    public List<GuideEntry> filter(String section, String category, String query) {
        String term = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<GuideEntry> results = new ArrayList<>();
        for (GuideEntry entry : entries) {
            if (section != null && !section.equals(entry.getSection())) continue;
            if (notEmpty(category) && !category.equalsIgnoreCase(entry.getCategory())) {
                continue;
            }
            if (!term.isEmpty()) {
                StringBuilder haystack = new StringBuilder();
                haystack.append(safe(entry.getNameEn())).append(' ')
                        .append(safe(entry.getNameSo())).append(' ')
                        .append(safe(entry.getNameAr())).append(' ')
                        .append(safe(entry.getSummaryEn())).append(' ')
                        .append(safe(entry.getSummarySo())).append(' ')
                        .append(safe(entry.getSummaryAr())).append(' ')
                        .append(safe(entry.getCityEn())).append(' ')
                        .append(safe(entry.getCitySo())).append(' ')
                        .append(safe(entry.getCityAr())).append(' ')
                        .append(safe(entry.getRegion())).append(' ')
                        .append(safe(entry.getAddress()));
                for (String tag : entry.getTagsOrEmpty()) {
                    haystack.append(' ').append(safe(tag));
                }
                if (!haystack.toString().toLowerCase(Locale.ROOT).contains(term)) continue;
            }
            results.add(entry);
        }
        return results;
    }

    public List<String> getCategories(String section) {
        Set<String> categories = new LinkedHashSet<>();
        for (GuideEntry entry : getBySection(section)) {
            if (notEmpty(entry.getCategory())) categories.add(entry.getCategory());
        }
        return new ArrayList<>(categories);
    }

    public List<String> getAllCredits() {
        Set<String> credits = new LinkedHashSet<>();
        for (GuideEntry entry : entries) {
            if (notEmpty(entry.getImageCredit())) credits.add(entry.getImageCredit());
        }
        return new ArrayList<>(credits);
    }

    public boolean isEmpty() {
        return entries.isEmpty();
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

    private static class GuideDataset {
        String version;
        String source;
        List<GuideEntry> entries;
    }
}
