# Eight-Phase Development Roadmap: Somalia Tourist Guide

This roadmap establishes the step-by-step production plan for **Somalia Tourist Guide**, ensuring a commercial-grade, multi-language Java MVVM Android application.

---

## ─── PHASE 1: Architecture, Design System & Setup (CURRENT PHASE) ───
**Goal**: Establish core architecture, build scripts, design tokens, multi-language support structures, and project design blueprints.

### Key Deliverables:
- [x] Fix Gradle build issues (`settings.gradle.kts` project name formatting).
- [x] Add Java-compatible dependencies (`Firestore`, `Auth`, `Glide`, `Retrofit`, `Google Maps SDK`, `Places API`, `Material 3`).
- [x] Establish package structure under `com.somalia.touristguide`.
- [x] Define Luxury Travel UI design system in `colors.xml`, `dimens.xml`, `styles.xml`, `themes.xml`.
- [x] Setup 3-language localized string resources (`values/strings.xml`, `values-so/strings.xml`, `values-ar/strings.xml`).
- [x] Create core Java data models (`Destination`, `Category`, `VerificationStatus`).
- [x] Create foundational utility classes (`Constants`, `LocaleHelper`).
- [x] Author core documentation files:
  - `PROJECT_ARCHITECTURE.md`
  - `UI_UX_DESIGN_SYSTEM.md`
  - `DATABASE_SCHEMA.md`
  - `DEVELOPMENT_ROADMAP.md`

---

## ─── PHASE 2: Navigation, Localization Engine & Auth Setup ───
**Goal**: Build app navigation framework, splash activity, welcome activity, dynamic language switcher dialog, and Firebase Authentication setup.

### Tasks:
1. Implement `SplashActivity` with smooth fade-in logo animation and session check.
2. Build `WelcomeActivity` with immersive full-screen hero image slider and luxury onboarding card.
3. Build `LanguageSelectionDialog` supporting real-time language switching (`en`, `so`, `ar`) and RTL layout mirroring.
4. Implement `MainActivity` shell with `BottomNavigationView` (Home, Explore, Map, Planner, Settings) and fragment manager transitions.
5. Setup `AuthRepository` and user session handling via Firebase Auth.

---

## ─── PHASE 3: Core Home & Categories Experience ───
**Goal**: Deliver the primary Home screen with hero photography carousel, category listings, and featured destinations.

### Tasks:
1. Create `HomeFragment` XML layout using ConstraintLayout, ViewPager2, and NestedScrollView.
2. Implement `FeaturedPagerAdapter` for auto-scrolling hero destination banner with gradient overlays.
3. Build `CategoryAdapter` and bind the 15 tourism categories.
4. Implement `HomeViewModel` connected to `DestinationRepository` and `CategoryRepository`.
5. Add shimmer loading placeholders for async Firestore data fetches.

---

## ─── PHASE 4: Explore Somalia & Search Engine ───
**Goal**: Build full-featured destination searching, category filtering, region-based browsing, and search history.

### Tasks:
1. Create `ExploreFragment` with interactive category chips, region filters, and sorting options.
2. Implement `SearchActivity` with instant search filtering on local and remote Firestore indexes.
3. Implement `DestinationsListActivity` with grid/linear toggle views and verification badge indicators.
4. Integrate `SearchViewModel` with LiveData query filtering.

---

## ─── PHASE 5: Place Details & High-Definition Image Gallery ───
**Goal**: Create an immersive place details experience featuring multi-photo galleries, safety callouts, location previews, and reviews.

### Tasks:
1. Implement `DestinationDetailsActivity` with collapsing toolbar layout (`CollapsingToolbarLayout`).
2. Build `ImageSliderAdapter` for full-screen photo viewing with Glide caching.
3. Add multi-language tabbed descriptions (About, Travel Info, Safety Notice).
4. Implement review submission and review list view with star ratings.
5. Implement favorite bookmarking toggle backed by Firestore subcollection.

---

## ─── PHASE 6: Interactive Maps & Google Places SDK ───
**Goal**: Enable map-based discovery with custom markers, location tracking, and autocompletion.

### Tasks:
1. Implement `InteractiveMapFragment` integrating `com.google.android.gms.maps.SupportMapFragment`.
2. Design custom luxury map markers for beaches, hotels, historical sites, and parks.
3. Implement bottom horizontal card preview overlay for tapped map markers.
4. Integrate Google Places API for location search autocompletion and place details lookup.
5. Request runtime location permissions (`ACCESS_FINE_LOCATION`) and center map on user coordinates.

---

## ─── PHASE 7: Specialized Tourism Modules ───
**Goal**: Build dedicated fragments/activities for Hotels, Restaurants, Cafes & Desserts, Travel Planner, and Safety Alerts.

### Tasks:
1. Implement `HotelsFragment` with star filter, price range badges, and direct contact buttons.
2. Implement `RestaurantsFragment` & `CoffeeDessertsActivity` showcasing authentic Somali cuisine, tea/coffee culture, and desserts.
3. Implement `TravelPlannerFragment` allowing users to construct custom day-by-day travel itineraries.
4. Implement `SafetyEmergencyActivity` with real-time safety alerts feed, emergency hotlines, and travel advisory notices.
5. Implement `FavoritesFragment` displaying offline-cached bookmarked places.

---

## ─── PHASE 8: Settings, Polish, RTL Audit & Production Release ───
**Goal**: Finalize settings, conduct thorough UI/UX quality control, test multi-language layouts, perform production builds, and prepare launch artifacts.

### Tasks:
1. Implement `SettingsFragment` with language toggle, theme selector (Light/Dark), cache clearing, and about section.
2. Comprehensive UI audit across all 18 screens:
   - Verify font scaling, button contrast, and touch target sizes (≥48dp).
   - Verify Arabic RTL layout alignment and text truncation.
   - Verify Glide error handling with offline fallback drawables.
3. Perform performance audit (R8 optimization, shrinkResources, memory leaks check).
4. Run `gradle_build("assembleRelease")` and produce clean release APK/AAB bundle.
