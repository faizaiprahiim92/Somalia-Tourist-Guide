package com.somalia.touristguide.utils;

public class Constants {

    // Language Codes
    public static final String LANG_ENGLISH = "en";
    public static final String LANG_SOMALI = "so";
    public static final String LANG_ARABIC = "ar";
    public static final String PREF_SELECTED_LANGUAGE = "selected_language";

    // Firestore Collection Names
    public static final String COLLECTION_DESTINATIONS = "destinations";
    public static final String COLLECTION_CITIES = "cities";
    public static final String COLLECTION_REGIONS = "regions";
    public static final String COLLECTION_DISTRICTS = "districts";
    public static final String COLLECTION_IMAGE_METADATA = "image_metadata";
    public static final String COLLECTION_VENUES = "venues";
    public static final String COLLECTION_RESTAURANTS = "restaurants";
    public static final String COLLECTION_HOTELS = "hotels";
    public static final String COLLECTION_CAFES = "cafes";
    public static final String COLLECTION_DESSERTS = "desserts";
    public static final String COLLECTION_CATEGORIES = "categories";
    public static final String COLLECTION_REVIEWS = "reviews";
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_FAVORITES = "favorites";
    public static final String COLLECTION_SAFETY_ALERTS = "safety_alerts";

    // Map Defaults (Somalia Coordinates)
    public static final double DEFAULT_LATITUDE = 2.046934; // Mogadishu
    public static final double DEFAULT_LONGITUDE = 45.318161;
    public static final float DEFAULT_ZOOM_LEVEL = 6.5f;

    private Constants() {
        // Private constructor to prevent instantiation
    }
}
