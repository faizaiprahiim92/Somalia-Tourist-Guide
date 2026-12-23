package com.somalia.touristguide.data.repositories;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class FavoritesRepository {

    public static final String TYPE_DESTINATION = "destination";
    public static final String TYPE_HOTEL = "hotel";
    public static final String TYPE_VENUE = "venue";
    public static final String TYPE_GUIDE = "guide";

    private static final String PREF_NAME = "somalia_tourist_settings";
    private static final String KEY_FAVORITES = "favorite_destinations";

    private static FavoritesRepository instance;

    private final SharedPreferences preferences;
    private final MutableLiveData<Set<String>> favorites = new MutableLiveData<>();

    private FavoritesRepository(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        favorites.setValue(new HashSet<>(
                preferences.getStringSet(KEY_FAVORITES, Collections.emptySet())));
    }

    public static synchronized FavoritesRepository getInstance(Context context) {
        if (instance == null) {
            instance = new FavoritesRepository(context);
        }
        return instance;
    }

    public LiveData<Set<String>> getFavorites() {
        return favorites;
    }

    public boolean isFavorite(String destinationId) {
        return isFavorite(TYPE_DESTINATION, destinationId);
    }

    public boolean isFavorite(String type, String id) {
        Set<String> current = favorites.getValue();
        return current != null && current.contains(favoriteKey(type, id));
    }

    public boolean toggle(String destinationId) {
        return toggle(TYPE_DESTINATION, destinationId);
    }

    public boolean toggle(String type, String id) {
        String key = favoriteKey(type, id);
        if (key == null) return false;
        Set<String> current = favorites.getValue();
        Set<String> updated = current == null ? new HashSet<>() : new HashSet<>(current);
        boolean nowFavorite;
        if (updated.contains(key)) {
            updated.remove(key);
            nowFavorite = false;
        } else {
            updated.add(key);
            nowFavorite = true;
        }
        preferences.edit().putStringSet(KEY_FAVORITES, updated).apply();
        favorites.setValue(updated);
        return nowFavorite;
    }

    public static String favoriteKey(String type, String id) {
        if (id == null || id.trim().isEmpty()) return null;
        String safeType = type == null ? TYPE_DESTINATION : type.trim();
        if (TYPE_DESTINATION.equals(safeType)) return id;
        return safeType + ":" + id;
    }

    public int count() {
        Set<String> current = favorites.getValue();
        return current == null ? 0 : current.size();
    }
}
