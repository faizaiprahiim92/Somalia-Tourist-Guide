# Project Architecture: Somalia Tourist Guide

## 1. System Overview & Architectural Design

**Somalia Tourist Guide** is built as a commercial-grade, scalable Android application showcasing Somalia's top destinations, cultural heritage, luxury hotels, authentic restaurants, and natural wonders.

### Key Technical Mandates
- **Language**: Java 11 (Strictly NO Kotlin application code).
- **UI Framework**: XML Layouts & Android Views with Material Components (Material 3) & ConstraintLayout (Strictly NO Jetpack Compose).
- **Architecture Pattern**: MVVM (Model-View-ViewModel) with Clean Architecture principles.
- **Database**: Firebase Firestore.
- **Authentication**: Firebase Authentication.
- **Location & Mapping**: Google Maps SDK & Google Places API.
- **Image Pipeline**: Glide (Online imagery, multi-stage caching, placeholder/error management).
- **Networking**: Retrofit 2 + Gson Converter (for auxiliary tourism APIs).
- **Min SDK**: API 24 (Android 7.0 Nougat).
- **Target/Compile SDK**: API 35.

```
┌────────────────────────────────────────────────────────────────────────┐
│                                 VIEW                                  │
│   Activities / Fragments (XML Views, ViewBinding, Material Components)  │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ Observes LiveData
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│                              VIEWMODEL                                 │
│      ViewModel, LiveData<Resource<T>>, State Management               │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ Requests Data
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│                             REPOSITORY                                 │
│        DestinationRepository, CategoryRepository, AuthRepository       │
└─────────────────────────┬──────────────────────┬───────────────────────┘
                          │                      │
                          ▼                      ▼
┌──────────────────────────────────┐   ┌─────────────────────────────────┐
│     REMOTE DATA SOURCE           │   │      LOCAL CACHE / PREFS        │
│   Firebase Firestore SDK         │   │   SharedPreferences (Language, │
│   Retrofit / Google Places API   │   │   User Settings, Local Favorites)│
└──────────────────────────────────┘   └─────────────────────────────────┘
```

---

## 2. Package Architecture Strategy

The application follows a modular, feature-based package structure inside `com.somalia.touristguide`:

```
com.somalia.touristguide
├── data
│   ├── models
│   │   ├── Category.java
│   │   ├── Destination.java
│   │   ├── Hotel.java
│   │   ├── Restaurant.java
│   │   ├── Review.java
│   │   ├── SafetyAlert.java
│   │   ├── User.java
│   │   └── VerificationStatus.java
│   ├── remote
│   │   ├── FirebaseFirestoreSource.java
│   │   └── PlacesApiService.java
│   └── repositories
│       ├── AuthRepository.java
│       ├── CategoryRepository.java
│       ├── DestinationRepository.java
│       ├── FavoritesRepository.java
│       └── SafetyRepository.java
├── ui
│   ├── splash
│   │   └── SplashActivity.java
│   ├── welcome
│   │   └── WelcomeActivity.java
│   ├── language
│   │   └── LanguageSelectionDialog.java
│   ├── home
│   │   ├── HomeFragment.java
│   │   └── FeaturedPagerAdapter.java
│   ├── explore
│   │   └── ExploreFragment.java
│   ├── destinations
│   │   └── DestinationsListActivity.java
│   ├── details
│   │   └── DestinationDetailsActivity.java
│   ├── search
│   │   └── SearchActivity.java
│   ├── maps
│   │   └── InteractiveMapFragment.java
│   ├── hotels
│   │   └── HotelsFragment.java
│   ├── restaurants
│   │   └── RestaurantsFragment.java
│   ├── planner
│   │   └── TravelPlannerFragment.java
│   ├── favorites
│   │   └── FavoritesFragment.java
│   ├── safety
│   │   └── SafetyEmergencyActivity.java
│   ├── settings
│   │   └── SettingsFragment.java
│   └── main
│       └── MainActivity.java
├── adapters
│   ├── CategoryAdapter.java
│   ├── DestinationAdapter.java
│   ├── ImageSliderAdapter.java
│   ├── ReviewAdapter.java
│   └── SafetyAlertAdapter.java
├── viewmodels
│   ├── CategoryViewModel.java
│   ├── DestinationDetailsViewModel.java
│   ├── DestinationsViewModel.java
│   ├── HomeViewModel.java
│   ├── MapViewModel.java
│   └── SearchViewModel.java
├── utils
│   ├── Constants.java
│   ├── GlideImageLoader.java
│   ├── LocaleHelper.java
│   ├── Resource.java
│   └── SingleLiveEvent.java
└── services
    └── LocationService.java
```

---

## 3. Screen & Navigation Architecture (18 Screens)

```
                       ┌──────────────────────┐
                       │    Splash Screen     │
                       └──────────┬───────────┘
                                  │
                       ┌──────────▼───────────┐
                       │    Welcome Screen    │
                       └──────────┬───────────┘
                                  │
                       ┌──────────▼───────────┐
                       │  Language Selection  │
                       └──────────┬───────────┘
                                  │
                       ┌──────────▼───────────┐
                       │     MainActivity     │
                       │  (BottomNavigation)  │
                       └──────────┬───────────┘
                                  │
 ┌──────────────┬─────────────────┼─────────────────┬──────────────┐
 │              │                 │                 │              │
 ▼              ▼                 ▼                 ▼              ▼
Home         Explore         Interactive         Travel         Settings
Fragment     Fragment         Map Fragment       Planner        Fragment
 │              │                 │                 │              │
 ├─ Search ──────┼─────────────────┼─────────────────┼──────────────┤
 │  Activity    │                 │                 │              │
 │              ▼                 │                 │              │
 ├────────> Categories ───────────┤                 │              │
 │          Activity              │                 │              │
 │              │                 │                 │              │
 │              ▼                 ▼                 │              │
 ├────────> Destinations List ────┤                 │              │
 │          Activity              │                 │              │
 │              │                 │                 │              │
 │              ▼                 │                 │              │
 ├────────> Place Details ────────┘                 │              │
 │          Activity                                │              │
 │              │                                   │              │
 ├─ Hotels ─────┼─ Restaurants ─── Coffee/Desserts ─┼─ Favorites ──┤
 │  Activity    │  Activity       Activity          │  Fragment    │
 │              │                                   │              │
 └──────────────┴─ Safety & Emergency ──────────────┴─ About ──────┘
                   Activity                            Somalia
```

---

## 4. Localization & RTL Architecture

The app supports 3 distinct languages natively:
1. **English (`en`)** - Default locale
2. **Somali (`so`)** - Primary local audience
3. **Arabic (`ar`)** - Full Right-to-Left (RTL) layout rendering

### Dynamic Language Switcher Pattern (`LocaleHelper.java`):
- Wraps context with custom locale configuration on activity initialization (`attachBaseContext`).
- Manages app layout direction using `ViewCompat.setLayoutDirection()` to automatically mirror ConstraintLayouts, Toolbars, and Cards for Arabic (`ar`).
- Persists selected language code in `SharedPreferences`.

---

## 5. LiveData & State Management Architecture

To keep Java MVVM robust and clean without reactive boilerplate, state is managed via a generic `Resource<T>` wrapper class:

```java
public class Resource<T> {
    public enum Status { SUCCESS, ERROR, LOADING }
    public final Status status;
    public final T data;
    public final String message;

    private Resource(Status status, T data, String message) {
        this.status = status;
        this.data = data;
        this.message = message;
    }

    public static <T> Resource<T> success(T data) {
        return new Resource<>(Status.SUCCESS, data, null);
    }

    public static <T> Resource<T> error(String msg, T data) {
        return new Resource<>(Status.ERROR, data, msg);
    }

    public static <T> Resource<T> loading() {
        return new Resource<>(Status.LOADING, null, null);
    }
}
```

Views observe `LiveData<Resource<List<Destination>>>` to seamlessly toggle between:
- **LOADING**: Shimmer placeholders / ProgressBar
- **SUCCESS**: RecyclerView adapter bind
- **ERROR**: Luxury error state view with retry button

---

## 6. Dependency & API Map

| Dependency / API | Version | Purpose |
|---|---|---|
| Material Components | `1.14.0` | Material 3 themes, Cards, SearchBar, BottomNav, Chips |
| ConstraintLayout | `2.2.2` | Flat XML layout rendering without deep nesting |
| Lifecycle ViewModel & LiveData | `2.8.7` | MVVM architecture lifecycle awareness |
| Firebase BoM / Firestore | `33.7.0` | Cloud database for real-time destinations, categories & user data |
| Firebase Auth | `33.7.0` | User authentication & persistent favorites |
| Glide | `4.16.0` | Online image loading, disk/memory caching & rounded image transformation |
| Google Maps SDK | `19.0.0` | Interactive map markers, camera animations, tile overlays |
| Google Places API | `3.5.0` | Search autocompletion, place details & photo fetching |
| Retrofit + Gson | `2.11.0` | Network requests for external weather & location APIs |
