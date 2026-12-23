# Somalia Tourist Guide — Project Audit Report

**Audit date:** 14 November 2026
**Auditor role:** Senior Android Architect / Lead Java Developer / UI-UX Engineer
**Scope:** Full static inspection, Gradle build verification, lint, localization and integration audit.
**Rule followed:** No source file, configuration, or resource was modified or deleted. The only file created is this report.

---

## 0. Executive Verdict

The project is a **labelled Phase 1 + partial Phase 2 foundation**, not a functional travel application. It is a clean, Java-only, XML-only Android skeleton that **compiles and packages successfully**, but the majority of the advertised product (Firestore data, MVVM layer, maps, places, search, details, hotels/restaurants, favorites, safety, planner, carousel, photography) **does not exist yet**.

| Area | Reality |
|---|---|
| Build | ✅ `assembleDebug` and `assembleRelease` both succeed |
| Tests | ⚠️ Zero tests. `testDebugUnitTest` = `NO-SOURCE` |
| Lint | ⚠️ 0 errors, 113 warnings |
| Java-only / XML-only | ✅ 19 Java files, 0 Kotlin app files, 11 layouts |
| MVVM | ❌ Claimed, **not implemented** (no ViewModel/LiveData/Repository beyond auth) |
| Firebase Auth | ⚠️ Code exists, **not runnable** (no `google-services.json`, no Google Services plugin) |
| Firestore | ❌ Dependency only. **Zero code usage** |
| Google Maps / Places | ❌ Dependencies only. **Zero code usage**, no API key |
| Glide / Retrofit | ❌ Dependencies only. **Zero usage** |
| Localization | ✅ en / so / ar string sets exist and are key-parallel |
| RTL | ⚠️ Mechanism present, **not verified**, no RTL-specific audit |
| Design system | ⚠️ Tokens defined well; **not applied at scale**; dark mode visually broken |
| Screens | 5 activities + 5 fragments; **only 2–3 are meaningfully functional** |

**Bottom line:** this is approximately **15–20% of a commercial product**. Phase 1 is genuinely complete. Phase 2 is roughly half complete. Phases 3–8 are essentially unstarted (only Settings and auth forms exist as later-phase outliers).

---

## 1. Inspection Method & Evidence

### Files actually read / inspected
- All 4 design/architecture documents:
  - `PROJECT_ARCHITECTURE.md`
  - `UI_UX_DESIGN_SYSTEM.md`
  - `DATABASE_SCHEMA.md`
  - `DEVELOPMENT_ROADMAP.md`
- All **19** Java source files under `app/src/main/java`.
- All **11** XML layouts, **13** XML drawables, **1** menu, **20** mipmap webp launcher assets.
- All values resources: `colors.xml`, `dimens.xml`, `styles.xml`, `themes.xml`, `values-night/themes.xml`, `strings.xml`, `values-so/strings.xml`, `values-ar/strings.xml`, `backup_rules.xml`, `data_extraction_rules.xml`.
- `AndroidManifest.xml` (source + merged manifest).
- `build.gradle.kts` (root + app), `settings.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties`, `local.properties`, `.gitignore`, `app/src/main/keepRules/rules.keep`.
- Confirmed absence of: `google-services.json`, `firestore.rules`, `proguard-rules.pro`, test source files, assets/photography.

### Commands executed (safe, non-destructive)
```
# Default shell Java was JDK 8, which Gradle 9.6 cannot use.
# Android Studio JBR (OpenJDK 25) was used via JAVA_HOME.
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest :app:assembleRelease
.\gradlew.bat :app:lintDebug
```
No clean was run; no file was edited; no dependency was changed.

---

## 2. Current (Actual) Architecture

### 2.1 Documented vs actual package structure

`PROJECT_ARCHITECTURE.md` describes a full Clean-MVVM package tree with `adapters`, `viewmodels`, `data/remote`, `services`, and 8 repositories. **Only a fraction exists.**

**Actual source tree:**
```
com.somalia.touristguide
├── MainActivity.java
├── data
│   ├── models
│   │   ├── Category.java
│   │   ├── Destination.java
│   │   └── VerificationStatus.java
│   └── repositories
│       └── AuthRepository.java          <-- only repository present
├── ui
│   ├── BaseActivity.java
│   ├── splash/SplashActivity.java
│   ├── welcome/WelcomeActivity.java
│   ├── language/LanguageSelectionDialog.java
│   ├── auth/LoginActivity.java
│   ├── auth/RegisterActivity.java
│   ├── home/HomeFragment.java
│   ├── explore/ExploreFragment.java
│   ├── maps/InteractiveMapFragment.java
│   ├── planner/TravelPlannerFragment.java
│   └── settings/SettingsFragment.java
└── utils
    ├── Constants.java
    ├── LocaleHelper.java
    └── ThemeManager.java
```

**Missing packages promised by the architecture doc:** `data/remote`, `adapters`, `viewmodels`, `services`, and the `destinations/details/search/hotels/restaurants/favorites/safety` UI packages. There is **no `FirebaseFirestoreSource`, no `PlacesApiService`, no `Resource<T>`, no `SingleLiveEvent`, no `GlideImageLoader`, no `LocationService`.**

### 2.2 UI technology
- XML layouts + **ViewBinding** (`buildFeatures { viewBinding = true }`).
- Material 3 components.
- **No Jetpack Compose. No Kotlin app source.**
- **No Navigation Component / nav graph** — navigation is manual `FragmentTransaction.replace(...)` in `MainActivity.java:52-57`.

### 2.3 “MVVM” claim
Not implemented. There are:
- 0 `ViewModel` classes,
- 0 `LiveData` usages,
- 1 repository (`AuthRepository`),
- 0 model-to-UI state wrappers.

`HomeFragment`, `ExploreFragment`, `InteractiveMapFragment`, and `TravelPlannerFragment` are **empty view shells** (each is ~30 lines and only inflates a binding). They contain no data, no adapters, no listeners.

---

## 3. Screens & Feature Inventory

### 3.1 Activities declared in `AndroidManifest.xml` (5)
`SplashActivity` (launcher), `WelcomeActivity`, `LoginActivity`, `RegisterActivity`, `MainActivity`.

### 3.2 Screen-by-screen status

| Screen | Files | Status | Notes |
|---|---|---|---|
| Splash | `activity_splash.xml`, `SplashActivity.java` | ✅ Functional (basic) | Fade/scale logo animation; 2.2 s delay; routes to Welcome on first launch else Main. No auth/session check. Custom splash instead of SplashScreen API (lint `CustomSplashScreen`). |
| Welcome | `activity_welcome.xml`, `WelcomeActivity.java` | ✅ Functional (UI) | Language chip + 2 CTAs. Both CTAs go directly to `MainActivity`; **Get Started does not go to Login**. “Hero image” is actually the `bg_card_luxury` shape drawable, not a photo (`activity_welcome.xml:17`). |
| Language selector | `dialog_language_selection.xml`, `LanguageSelectionDialog.java` | ✅ Functional | Radio group, persists language via `LocaleHelper`, calls `activity.recreate()`. |
| Main shell | `activity_main.xml`, `MainActivity.java` | ✅ Functional (shell only) | Static emerald toolbar + 5-item bottom nav. Replaces fragments. No back stack, no state preservation, no per-screen titles. |
| Home | `fragment_home.xml`, `HomeFragment.java` | 🟡 Static placeholder | Greeting, fake search bar, and **one hard-coded** “Liido Beach” card. No ViewPager2 carousel, no category grid, no RecyclerView, no data. |
| Explore | `fragment_explore.xml`, `ExploreFragment.java` | 🔴 Placeholder | Title + subtitle only. No chips, filters, list, search. |
| Map | `fragment_map.xml`, `InteractiveMapFragment.java` | 🔴 Placeholder | Centered “Map” text only. No `SupportMapFragment`, no `GoogleMap`, no markers, no permissions request. |
| Planner | `fragment_planner.xml`, `TravelPlannerFragment.java` | 🔴 Placeholder | Title only. No itinerary UI or logic. `TravelPlannerFragment` has an unused `Intent` import. |
| Settings | `fragment_settings.xml`, `SettingsFragment.java` | ✅ Functional (partly) | Language switch, 3-state theme cycle, auth action (sign in / sign out). Several hard-coded strings. Overlap risk with localized text. |
| Login | `activity_login.xml`, `LoginActivity.java` | 🟡 Form works, auth does not | Validates non-empty fields, calls `AuthRepository`. Without Firebase config, always returns “Firebase Auth is not configured yet…”. Hard-coded strings; no email format check; no forgot-password. |
| Register | `activity_register.xml`, `RegisterActivity.java` | 🟡 Form works, auth does not | Name/email/password validation, calls `AuthRepository`. Does not persist display name to Firestore. Hard-coded strings. |

**Not present at all (promised by architecture/roadmap):** SearchActivity, CategoriesActivity, DestinationsListActivity, DestinationDetailsActivity, HotelsFragment/Activity, RestaurantsActivity, CoffeeDessertsActivity, FavoritesFragment, SafetyEmergencyActivity, About Somalia, FeaturedPagerAdapter, CategoryAdapter, DestinationAdapter, ImageSliderAdapter, ReviewAdapter, SafetyAlertAdapter, all ViewModels, all repositories except Auth.

---

## 4. What Actually Works

These are verified from code + successful compilation (runtime not executed on a device/emulator):

1. **App launches and reaches the main shell** (Splash → Welcome first run → Main).
2. **First-launch flag persistence** via `SharedPreferences` (`SplashActivity`, `WelcomeActivity`).
3. **Splash logo animation** (`ObjectAnimator` alpha + scale).
4. **Bottom navigation switches among 5 fragments.**
5. **Language selection persists and recreates the activity**; en/so/ar resources are bundled.
6. **Theme mode cycling** (System → Light → Dark) via `AppCompatDelegate`, persisted.
7. **Login/Register input validation and Firebase Auth call wiring** (Auth layer compiles and is structurally correct, but runtime is blocked by missing config).
8. **Sign-in / sign-out state reflected in Settings** (once Firebase is configured).
9. **Design tokens exist** for emerald, gold, ivory, sand, spacing, radius, elevation, typography.
10. **Debug and release APKs build successfully.**
11. **Day and Night theme resource sets exist.**

---

## 5. What Is Partially Complete

| Item | What exists | What is missing |
|---|---|---|
| Authentication | Email/password login + register + sign out, callback interface, graceful “not configured” fallback | Firebase project config, Google Services plugin, user profile document, display-name persistence, forgot password, email verification, localized errors, session-aware routing |
| Localization | 3 complete string catalogs | Hard-coded strings in login/register/home/settings; no localized errors; no locale-specific formatting; no RTL verification |
| Theme system | Day/Night theme files + theme cycle | Component/text styles hard-code light colors → dark mode is visually broken |
| Navigation | Manual bottom-nav fragment replacement | State restoration, back stack, per-tab titles, deep links, Navigation Component |
| Design system | Tokens + 13 vector/background drawables | No photography, no carousel, no cards list, no chips, no shimmer, no motion system |
| Data layer | `Destination`, `Category`, `VerificationStatus` | Missing `Hotel`, `Restaurant`, `Review`, `SafetyAlert`, `User`; no repositories; no Firestore usage |

---

## 6. What Is Missing Entirely

- Firebase project wiring (`google-services.json`, Gradle plugin) and Firestore read/write.
- Firestore security rules file in the repository (rules exist only as documentation text).
- Seed/sample data loader for destinations/categories.
- MVVM layer: ViewModels, LiveData, `Resource<T>`, repository abstraction.
- RecyclerView adapters (none at all).
- Image loading pipeline (Glide is a dependency only).
- Google Maps integration + API key + runtime location permission flow.
- Google Places autocomplete/details/photos.
- Retrofit service layer and network models.
- Search, filtering, sorting, recent searches.
- Destination list/grid and destination details (gallery, tabs, reviews, favorites).
- Hotels, restaurants, cafés/desserts modules.
- Favorites persistence (Firestore subcollection and/or local cache).
- Safety & emergency alerts module.
- Travel planner logic and itinerary persistence.
- Offline caching / network state handling.
- Shimmer/skeleton loading and error/retry states.
- Unit, instrumentation, and UI tests.
- Accessibility audit (only 1 missing `contentDescription` is flagged, but contrast/talkback not tested).
- Analytics event tracking (Firebase Analytics dependency is unused).
- Release signing config, shrinking, R8 rules.

---

## 7. UI/UX Assessment — Luxury Travel Design System

### 7.1 What is good
The **token foundation is strong and faithful** to the brief:
- Deep emerald `#0A3B2C`, gold `#D4AF37`, ivory `#FDFBF7`, soft sand, plus full verification/safety palettes.
- Spacing/radius/elevation scales and six typography styles are defined.
- Material 3 DayNight parent theme, RTL flag enabled, custom vector splash star logo.
- Splash and Welcome screens do convey a premium first impression in structure (dark emerald + gold + centered brand mark).

### 7.2 What prevents “professional commercial quality”
1. **No premium photography anywhere.** There are **zero** destination photographs in the project. Both “hero” visuals reuse a flat shape/gradient drawable (`activity_welcome.xml:17`, `fragment_home.xml:94-103`). The defining element of a luxury travel app is absent.
2. **Most screens are empty placeholders.** Explore, Map, and Planner are title-only. Home is a single fake card. This is a wireframe, not a product.
3. **Home is static/mocked**, including hard-coded “Liido Beach & Coastal Resort” and an emoji location/star line (`fragment_home.xml:125,133`). No carousel, categories, lists, or recommended experiences.
4. **Dark mode is effectively broken** because custom `TextAppearance.Somalia.*` and `Widget.Somalia.*` styles hard-code `*_light` colors (`styles.xml:6,13,19,24,30,41-74`). In dark mode, light-colored text remains dark on dark surfaces and white cards remain white.
5. **Bottom navigation has no selected/unselected distinction** — both `itemIconTint` and `itemTextColor` are `@color/accent_gold` (`activity_main.xml:45-47`). The design spec explicitly requires gold selected + muted unselected + indicator pill.
6. **No motion/feedback system**: spec calls for ripples, 0.98× card press, shimmer, slide/fade transitions. None implemented beyond the splash animator.
7. **Typography hierarchy is applied inconsistently** and often overridden inline (e.g., Display style forced to 24sp on Home/Explore; multiple hard-coded 16sp/20sp labels).
8. **Accessibility gaps**: missing content description on the featured image (`fragment_home.xml:94`); localized text can overlap in Settings (`RelativeOverlap` at `fragment_settings.xml:41,75`).
9. **Search affordance is a non-interactive card** on Home (`fragment_home.xml:35-70`), not a real search entry point.
10. **Localized copy is incomplete** for forms and settings: 18 hard-coded layout strings + 3 `setText` literals (`SettingsFragment.java:78,80,81`), so Arabic/Somali users see English on key screens.
11. **Toolbar is static** and always shows the app name; no contextual titles or actions for tabs.
12. **Settings theme control uses a tap-to-cycle row**, not the premium selector the design system implies; no cache clear/about section yet.

**UI/UX score (commercial readiness): 3/10.** Strong palette and structure, but the experience is skeletal and dark-mode/accessibility/localization polish is not production-grade.

---

## 8. Firebase Status

| Item | Status |
|---|---|
| Firebase BoM `33.7.0` | ✅ Declared |
| `firebase-auth` | ✅ Declared and imported |
| `firebase-firestore` | ✅ Declared, ❌ never imported/used |
| `firebase-analytics` | ✅ Declared, ❌ never used |
| `google-services` Gradle plugin | ❌ **Not applied** (`app/build.gradle.kts:1-3`) |
| `app/google-services.json` | ❌ **Missing** |
| Firebase initialization | ⚠️ Provider exists via dependency, but no default options; `AuthRepository` swallows the resulting exception (`AuthRepository.java:17-22`) |
| Firestore collections/seeding | ❌ None |
| Firestore security rules file | ❌ Not in repo (documented only) |
| User profile creation | ❌ Register does not write a `users/{uid}` document |
| Favorites subcollection | ❌ Not implemented |

**Consequence:** any login/registration attempt returns *“Firebase Auth is not configured yet. Please add google-services.json to app module.”* This is handled gracefully (no crash) but means authentication is **non-functional at runtime**.

---

## 9. API Integration Status

| Integration | Dependency | API key | Code usage | Status |
|---|---|---|---|---|
| Google Maps SDK | ✅ `play-services-maps 19.0.0` | ❌ No `com.google.android.geo.API_KEY` meta-data | ❌ No `GoogleMap`/`SupportMapFragment` | Not integrated |
| Google Places | ✅ `places 3.5.0` | ❌ None | ❌ No `PlacesClient` | Not integrated |
| Runtime location | Manifest permissions declared | — | ❌ No permission-request code | Not integrated |
| Retrofit 2 | ✅ `2.11.0` + Gson | ❌ No base URL/keys | ❌ No service interface | Not integrated |
| Glide | ✅ `4.16.0` + compiler | — | ❌ No `Glide.with(...)`, no `AppGlideModule` | Not integrated |
| Firestore | ✅ | ❌ | ❌ | Not integrated |

`INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` are declared in the manifest, which is correct groundwork.

---

## 10. Localization & RTL Status

**Strengths**
- `values/strings.xml`, `values-so/strings.xml`, `values-ar/strings.xml` are all present with **matching key sets** (62 entries each).
- `supportsRtl="true"` in the manifest.
- `LocaleHelper` persists language and issues `createConfigurationContext` for API 24+ (minSdk = 24, so the path is always active).
- `Values-night` theme exists.

**Gaps**
- **18 hard-coded UI strings** in layouts + **3 hard-coded `setText` strings** are not localized (login, register, home, settings). Arabic/Somali UX is therefore partly English.
- **RTL is structural only.** `LocaleHelper.isRtl()` and `applyLayoutDirection()` exist but are **never called**. There are no `layout-ldrtl`/`layout-ar` overrides, no bidi-safe icons, and no visual RTL test. `RelativeLayout` `alignParentEnd` helps, but mixed `paddingStart/End` and hard-coded positions need verification.
- Minor typography issues: three `...` should be `…` (lint `TypographyEllipsis`).
- No localized date/number/rating formatting.
- No plural resources.

**Localization readiness: ~65%.** Catalogs are good; screen coverage and RTL QA are not.

---

## 11. Build, Test & Lint Results (Actual)

**Environment note:** the machine’s default `java` is **JDK 1.8**, which Gradle 9.6 rejects. Builds were run with `JAVA_HOME=C:\Program Files\Android\Android Studio\jbr` (**OpenJDK 25**). This is an environment/IDE concern, not a project defect.

### 11.1 Debug build — ✅ SUCCESS
```
.\gradlew.bat :app:assembleDebug
BUILD SUCCESSFUL
```
Output: `app/build/outputs/apk/debug/app-debug.apk` — **13.34 MiB**.

### 11.2 Release build — ✅ SUCCESS (unsigned)
```
.\gradlew.bat :app:assembleRelease
BUILD SUCCESSFUL
```
Output: `app/build/outputs/apk/release/app-release-unsigned.apk` — **10.84 MiB**.
- `isMinifyEnabled = false`, so R8/shrinking is **not** exercised.
- `proguardFiles(... "proguard-rules.pro")` references a file that **does not exist** (`app/build.gradle.kts:27-30`). It only works because minification is off.
- AGP 9’s new `src/main/keepRules/rules.keep` is present and effectively empty (comments only).

### 11.3 Unit tests — ⚠️ NO TESTS
```
.\gradlew.bat :app:testDebugUnitTest
> Task :app:testDebugUnitTest NO-SOURCE
```
- `app/src/test` and `app/src/androidTest` directories exist but contain **no files**.
- No instrumentation or Espresso tests.
- JUnit/Espresso dependencies are declared but unused.

### 11.4 Lint — ⚠️ 0 errors, 113 warnings
```
.\gradlew.bat :app:lintDebug
BUILD SUCCESSFUL
```
Report: `app/build/reports/lint-results-debug.html`.

| Lint rule | Count | Meaning |
|---|---|---|
| `UnusedResources` | 55 | Most category strings, status colors, dimens, styles, and 2 drawables are unused — features not built |
| `HardcodedText` | 18 | Screens not localized |
| `Overdraw` | 11 | Redundant root backgrounds on every screen |
| `GradleDependency` | 9 | Dependencies behind latest |
| `NewerVersionAvailable` | 5 | Glide/Retrofit/Gson upgrades available |
| `TypographyEllipsis` | 3 | `...` vs `…` |
| `SetTextI18n` | 3 | Hard-coded strings in `SettingsFragment` |
| `RelativeOverlap` | 2 | Localized Settings labels can collide |
| `ContentDescription` | 1 | Missing image description on Home |
| `OldTargetApi` | 1 | targetSdk 35 while 37 exists |
| `CustomSplashScreen` | 1 | Own splash activity instead of SplashScreen API |
| `AppBundleLocaleChanges` | 1 | Dynamic locale without Play Core language splits |
| `AndroidGradlePluginVersion` | 1 | AGP 9.4.1 → 9.5.1 |
| `UseCompoundDrawables` | 1 | Home search row could be a single TextView |
| `ObsoleteSdkInt` | 1 | `LocaleHelper` checks SDK < 24 although minSdk = 24 |

---

## 12. Technical Problems (Prioritized)

### High severity
1. **Firebase is not configured** → auth cannot work. Missing `google-services.json` + Google Services plugin.
2. **No Maps API key** → map is impossible even after coding. Missing `com.google.android.geo.API_KEY` meta-data.
3. **No data layer** → the app cannot display any real destination.
4. **No MVVM implementation** despite the architecture contract → future screens will be unstructured if built on this base.
5. **Dark mode is visually broken** by hard-coded light colors in `styles.xml`.
6. **Most screens are placeholders** → the product is not demonstrable as a travel guide.

### Medium severity
7. **Bottom navigation state/back-stack**: each tab creates a new fragment; no state restore; selected item not restored on rotation (`MainActivity.java:30-57`).
8. **Splash is not session-aware**: logged-in users are not routed differently; auth is optional and disconnected from onboarding (`SplashActivity.java:51-65`).
9. **Hard-coded UI strings** break the three-language promise (login/register/home/settings).
10. **Custom splash + 2.2 s fixed delay** and un-removed `Handler` callback (`SplashActivity.java:33`) — minor jank/leak risk.
11. **Settings label overlap** under longer translations (`RelativeOverlap`).
12. **`Destination.verificationStatus` is a `String`** while a `VerificationStatus` enum exists but is unused — inconsistent typing.
13. **No email format validation / forgot password / email verification** in auth.
14. **Register discards the user’s name** (never saved to Firestore).
15. **Release hardening incomplete**: minify off, missing ProGuard file, no signing config.

### Low severity / hygiene
16. Deprecated `Resources.updateConfiguration` path in `LocaleHelper` (`LocaleHelper.java:56`) and dead SDK check (`:48`).
17. Duplicated `PREFS_NAME` / preference names across `SplashActivity`, `WelcomeActivity`, `LocaleHelper`, `ThemeManager` — should be centralized in `Constants`.
18. `TravelPlannerFragment` imports `Intent` but never uses it.
19. Unused dependencies (below).
20. No analytics events despite analytics dependency.
21. Configuration Cache enabled; fine, but combined with AGP 9 it means version upgrades must be tested together.

---

## 13. Duplicate / Unused / Dependency Findings

### Duplicates
- **No duplicate Java classes or duplicate layouts** in `src`.
- No duplicate resources beyond intentional style layering (`Theme`/`Base.Theme`).
- The `build/` and `app/build/` directories contain generated `*Binding.java` and merged resources — these are build artifacts, **not** source duplicates. The project is not a git repo, so they are simply untracked/stale outputs.

### Unused but declared dependencies
| Dependency | Declared | Used in code/layout |
|---|---|---|
| `androidx.recyclerview` | ✅ | ❌ |
| `androidx.viewpager2` | ✅ | ❌ |
| `androidx.swiperefreshlayout` | ✅ | ❌ |
| `androidx.lifecycle:viewmodel` | ✅ | ❌ |
| `androidx.lifecycle:livedata` | ✅ | ❌ |
| `firebase-firestore` | ✅ | ❌ |
| `firebase-analytics` | ✅ | ❌ |
| `glide` + compiler | ✅ | ❌ |
| `retrofit` + `converter-gson` + `gson` | ✅ | ❌ |
| `play-services-maps` | ✅ | ❌ |
| `places` | ✅ | ❌ |
| `activity` (catalog entry) | ✅ (catalog only) | ❌ not even in app deps |

`material`, `appcompat`, `constraintlayout`, `firebase-auth` are the only meaningful runtime dependencies actually exercised. This explains a large part of the 13.3 MiB debug APK.

### Unused resources (55)
Notably unused: `bg_search_bar.xml`, `bg_badge_warning.xml`, 14 of 15 category strings, most status colors, 11 dimens, 5 styles, `nav_categories`, `nav_favorites`, `search_recent`, `status_*`, `btn_view_all`, `btn_directions`, `btn_save_favorite`. These are **forward-looking placeholders**, not defects, but they confirm features are not built.

---

## 14. Roadmap Reality Check

| Phase | Claimed | Actual |
|---|---|---|
| **Phase 1** — Architecture, design system, setup | ✅ Complete | ✅ **Genuinely complete** (build works, tokens/docs/models/utils exist) |
| **Phase 2** — Navigation, localization, auth | Implied started | 🟡 **~50%**: splash, welcome, language, shell, AuthRepository, login/register exist. Missing session-aware routing, robust auth, nav state. |
| **Phase 3** — Home & categories | — | 🔴 ~5% (static mock card only) |
| **Phase 4** — Explore & search | — | 🔴 0–5% (title placeholder) |
| **Phase 5** — Details & gallery | — | 🔴 0% |
| **Phase 6** — Maps & Places | — | 🔴 0% (dependency only) |
| **Phase 7** — Specialized modules | — | 🔴 0% (planner is a title) |
| **Phase 8** — Settings & polish | — | 🟡 ~20% (settings basics only; no RTL/perf/release audit) |

**Important:** `DEVELOPMENT_ROADMAP.md` marks Phase 1 deliverables complete, which is accurate. It does **not** claim Phases 2–8 are complete. The gap is between the *architecture document’s promised screens* and the *actual implementation*.

---

## 15. Recommended Implementation Order (for approval, not yet executed)

> Do not start any of this until approved. Order is chosen to unblock everything else first.

### Step 0 — Baseline hygiene (small, low risk)
1. Centralize all hard-coded UI strings into `strings.xml` (login, register, home, settings) and add so/ar translations.
2. Fix dark-mode tokens: add night variants for `TextAppearance.Somalia.*` and `Widget.Somalia.*` (or use theme attributes instead of literal colors).
3. Separate bottom-nav selected/unselected color selectors and add an active indicator.
4. Restore bottom-nav state on rotation and avoid recreating fragments; add a simple back stack.
5. Add `proguard-rules.pro` (or migrate fully to `src/main/keepRules`) before ever enabling minify.

### Step 1 — Firebase wiring (unblocks auth/data)
6. Add the Firebase project, download `google-services.json`, apply the `com.google.gms.google-services` plugin.
7. Add `firestore.rules` to the repo and deploy per `DATABASE_SCHEMA.md`.
8. Create the full model set (`User`, `Hotel`, `Restaurant`, `Review`, `SafetyAlert`) and the repository layer (`DestinationRepository`, `CategoryRepository`, `FavoritesRepository`, `SafetyRepository`).
9. Persist `users/{uid}` profile on registration; add email format validation, forgot password, localized auth errors.
10. Make Splash session-aware; connect Welcome “Get Started” to Login and “Explore as Guest” to Main.

### Step 2 — MVVM foundation
11. Add `Resource<T>` (or equivalent sealed state), ViewModels, and a base fragment with loading/error/empty state helpers.
12. Add Glide module + placeholder/error drawables, and the RecyclerView adapters.

### Step 3 — Phase 3 Home
13. ViewPager2 hero carousel (auto-scroll, gold indicators), category grid, featured destinations from Firestore, shimmer placeholders, retry state.

### Step 4 — Phase 4 Explore & Search
14. Category chips, region filters, sorting, `SearchActivity`, results grid/list, recent searches.

### Step 5 — Phase 5 Details
15. Collapsing-toolbar gallery, language-aware descriptions, review list/submission, favorite toggle backed by Firestore.

### Step 6 — Phase 6 Maps & Places
16. SupportMapFragment, custom markers, bottom card preview, Places autocomplete/details, runtime location permission and camera centering. Add `com.google.android.geo.API_KEY`.

### Step 7 — Phase 7 Modules
17. Hotels, restaurants, cafés/desserts, safety & emergency, favorites, functional travel planner with persistence.

### Step 8 — Phase 8 Polish & Release
18. Settings expansion (theme radio selector, language, cache clear, about), RTL visual audit, accessibility (content descriptions, contrast, 48dp targets), image fallbacks, performance (R8, shrinkResources), release signing (APK/AAB).

**Dependency note:** Steps 0 and 1 can partially overlap, but Step 2 must land before Home/Explore/Details so the same MVVM pattern is reused rather than re-invented per screen.

---

## 16. Required Configuration Before Runtime Features Can Work

1. `app/google-services.json` (Firebase project → Android app `com.somalia.touristguide`).
2. Google Services plugin in root + app Gradle.
3. Google Maps API key (`com.google.android.geo.API_KEY`) in the manifest, restricted to the app’s SHA-1.
4. Google Places API enabled in the same Google Cloud project and `Places.initialize(...)` called.
5. Firestore database created (test/native mode) + deployed security rules + seed data.
6. If Retrofit is actually used later: base URL(s) and any API keys moved to `local.properties`/`BuildConfig` (never committed).
7. Firebase Auth providers enabled (Email/Password at minimum).
8. Release keystore + signing config.

---

## 17. Things That Must NOT Be Assumed

- A class existing does **not** mean its feature works (e.g., `InteractiveMapFragment` exists but shows only a TextView).
- The `MVVM` label in the docs is **aspirational**, not current.
- Firebase authentication is **not** live in this repository.
- Maps/Places/Glide/Retrofit are **not** integrated despite being dependencies.
- Dark mode is **not** usable even though night resources exist.
- The three-language promise is **not** met on auth/home/settings screens.
- The app was **compiled**, not **run on a device** during this audit. Runtime statements above are derived from code inspection.

---

## 18. Audit Sign-off

- **No existing code, resource, or configuration was modified or deleted.**
- **No feature was implemented or migrated.**
- **No Kotlin or Compose was introduced.**
- **This report is based on direct file inspection, Gradle builds, and Android Lint — not on assumptions.**

**Status: Audit complete. Awaiting approval before any changes.**
