package com.somalia.touristguide.ui.home;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.somalia.touristguide.R;
import com.somalia.touristguide.data.models.Category;
import com.somalia.touristguide.data.models.Destination;
import com.somalia.touristguide.data.models.GuideEntry;
import com.somalia.touristguide.data.repositories.FavoritesRepository;
import com.somalia.touristguide.data.repositories.HotelRepository;
import com.somalia.touristguide.databinding.FragmentHomeBinding;
import com.somalia.touristguide.ui.language.LanguageSelectionDialog;
import com.somalia.touristguide.ui.places.HotelAdapter;
import com.somalia.touristguide.utils.ImageUtils;
import com.somalia.touristguide.utils.LocaleHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HomeFragment extends Fragment {

    public interface Navigator {
        void openSearch();
        void openAllDestinations();
        void openCategory(String categoryId, String categoryName);
        void openDestination(@NonNull Destination destination);
        void openPlacesStays();
        void openHotel(@NonNull com.somalia.touristguide.data.models.Hotel hotel);
        void openGuide(@NonNull String section);
        void openFoodDining();
    }

    private static final long AUTO_SCROLL_DELAY_MS = 5000L;

    private FragmentHomeBinding binding;
    private HomeViewModel viewModel;

    private FeaturedDestinationAdapter featuredAdapter;
    private DestinationCardAdapter popularAdapter;
    private CompactDestinationAdapter nearbyAdapter;
    private CategoryAdapter categoryAdapter;
    private HotelAdapter staysAdapter;

    private final Handler autoScrollHandler = new Handler(Looper.getMainLooper());
    private final List<View> dots = new ArrayList<>();
    private List<Destination> featuredItems = new ArrayList<>();
    private List<Destination> popularItems = new ArrayList<>();
    private List<Destination> nearbyItems = new ArrayList<>();
    private Set<String> favoriteIds = new HashSet<>();
    private Set<String> hotelFavoriteIds = new HashSet<>();
    private FavoritesRepository favoritesRepository;
    private Navigator navigator;

    private final Runnable autoScrollRunnable = new Runnable() {
        @Override
        public void run() {
            if (binding != null && featuredAdapter.getItemCount() > 1) {
                int next = (binding.viewPagerFeatured.getCurrentItem() + 1)
                        % featuredAdapter.getItemCount();
                binding.viewPagerFeatured.setCurrentItem(next, true);
            }
            autoScrollHandler.postDelayed(this, AUTO_SCROLL_DELAY_MS);
        }
    };

    private final ViewPager2.OnPageChangeCallback pageChangeCallback =
            new ViewPager2.OnPageChangeCallback() {
                @Override
                public void onPageSelected(int position) {
                    updateDots(position);
                }
            };

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof Navigator) {
            navigator = (Navigator) context;
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        navigator = null;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        favoritesRepository = FavoritesRepository.getInstance(requireContext());
        setUpLists();
        setUpFeaturedCarousel();
        setUpActions();
        bindEditorialImages();
        observeData();
        updateLanguageChip();
    }

    private void setUpLists() {
        featuredAdapter = new FeaturedDestinationAdapter(new FeaturedDestinationAdapter.Listener() {
            @Override
            public void onDestinationClick(@NonNull Destination destination) {
                openDestination(destination);
            }

            @Override
            public void onFavoriteClick(@NonNull Destination destination) {
                toggleFavorite(destination);
            }
        });

        popularAdapter = new DestinationCardAdapter(new DestinationCardAdapter.Listener() {
            @Override
            public void onDestinationClick(@NonNull Destination destination) {
                openDestination(destination);
            }

            @Override
            public void onFavoriteClick(@NonNull Destination destination) {
                toggleFavorite(destination);
            }
        });

        nearbyAdapter = new CompactDestinationAdapter(new CompactDestinationAdapter.Listener() {
            @Override
            public void onDestinationClick(@NonNull Destination destination) {
                openDestination(destination);
            }

            @Override
            public void onFavoriteClick(@NonNull Destination destination) {
                toggleFavorite(destination);
            }
        });

        categoryAdapter = new CategoryAdapter(this::openCategory);

        staysAdapter = new HotelAdapter(new HotelAdapter.Listener() {
            @Override
            public void onHotelClick(@NonNull com.somalia.touristguide.data.models.Hotel hotel) {
                if (navigator != null) navigator.openHotel(hotel);
            }

            @Override
            public void onFavoriteClick(
                    @NonNull com.somalia.touristguide.data.models.Hotel hotel) {
                boolean saved = favoritesRepository.toggle(
                        FavoritesRepository.TYPE_HOTEL, hotel.getId());
                Snackbar.make(binding.homeScroll, saved
                                ? R.string.details_added_favorite
                                : R.string.details_removed_favorite,
                        Snackbar.LENGTH_SHORT).show();
            }
        });
        binding.recyclerStays.setLayoutManager(new LinearLayoutManager(
                requireContext(), RecyclerView.HORIZONTAL, false));
        binding.recyclerStays.setAdapter(staysAdapter);
        staysAdapter.submitList(HotelRepository.getInstance().getAll(), hotelFavoriteIds);

        binding.recyclerPopular.setLayoutManager(new LinearLayoutManager(
                requireContext(), RecyclerView.HORIZONTAL, false));
        binding.recyclerPopular.setAdapter(popularAdapter);
        binding.recyclerNearby.setLayoutManager(new LinearLayoutManager(
                requireContext(), RecyclerView.HORIZONTAL, false));
        binding.recyclerNearby.setAdapter(nearbyAdapter);
        binding.recyclerCategories.setLayoutManager(new LinearLayoutManager(
                requireContext(), RecyclerView.HORIZONTAL, false));
        binding.recyclerCategories.setAdapter(categoryAdapter);
    }

    private void setUpFeaturedCarousel() {
        binding.viewPagerFeatured.setAdapter(featuredAdapter);
        binding.viewPagerFeatured.setOffscreenPageLimit(3);
        binding.viewPagerFeatured.registerOnPageChangeCallback(pageChangeCallback);
    }

    private void setUpActions() {
        binding.btnLanguageChip.setOnClickListener(v -> showLanguageDialog());
        binding.cardSearchBar.setOnClickListener(v -> {
            if (navigator != null) navigator.openSearch();
        });
        binding.btnFeaturedViewAll.setOnClickListener(v -> openAllDestinations());
        binding.btnPopularViewAll.setOnClickListener(v -> openAllDestinations());
        binding.btnStaysViewAll.setOnClickListener(v -> {
            if (navigator != null) navigator.openPlacesStays();
        });
        binding.btnNotifications.setOnClickListener(v -> showAdvisoryDialog());
        binding.btnDismissAdvisory.setOnClickListener(v -> viewModel.dismissAdvisory());
        binding.tvCredits.setOnClickListener(v -> showCreditsDialog());
        binding.tvCuratedNote.setOnClickListener(v -> showCreditsDialog());
    }

    private void observeData() {
        viewModel.getFeatured().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null || resource.data == null) return;
            featuredItems = resource.data;
            featuredAdapter.submitList(featuredItems, favoriteIds);
            setupDots(featuredItems.size());
            updateDots(binding.viewPagerFeatured.getCurrentItem());
        });

        viewModel.getPopular().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null || resource.data == null) return;
            popularItems = resource.data;
            popularAdapter.submitList(popularItems, favoriteIds);
        });

        viewModel.getNearby().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null || resource.data == null) return;
            nearbyItems = resource.data;
            nearbyAdapter.submitList(nearbyItems, favoriteIds);
            binding.tvNearbyCount.setText(
                    getString(R.string.home_places_count, nearbyItems.size()));
        });

        viewModel.getCategories().observe(getViewLifecycleOwner(), categories -> {
            if (categories == null) return;
            categoryAdapter.submitList(categories, null);
        });

        viewModel.getFavoriteIds().observe(getViewLifecycleOwner(), ids -> {
            favoriteIds = ids == null ? new HashSet<>() : new HashSet<>(ids);
            featuredAdapter.submitList(featuredItems, favoriteIds);
            popularAdapter.submitList(popularItems, favoriteIds);
            nearbyAdapter.submitList(nearbyItems, favoriteIds);
        });

        viewModel.getAdvisoryVisible().observe(getViewLifecycleOwner(), visible -> {
            binding.cardAdvisory.setVisibility(Boolean.FALSE.equals(visible)
                    ? View.GONE
                    : View.VISIBLE);
        });

        favoritesRepository.getFavorites().observe(getViewLifecycleOwner(), keys -> {
            Set<String> hotelKeys = new HashSet<>();
            if (keys != null) {
                for (String key : keys) {
                    if (key != null && key.startsWith(FavoritesRepository.TYPE_HOTEL + ":")) {
                        hotelKeys.add(key);
                    }
                }
            }
            hotelFavoriteIds = hotelKeys;
            staysAdapter.submitList(HotelRepository.getInstance().getAll(), hotelFavoriteIds);
        });
    }

    private void bindEditorialImages() {
        binding.ivStaysImage.setImageResource(R.drawable.bg_photo_placeholder);
        binding.cardStays.setOnClickListener(v -> {
            if (navigator != null) navigator.openPlacesStays();
        });

        binding.ivDiningImage.setImageResource(R.drawable.bg_photo_placeholder);
        binding.cardDining.setOnClickListener(v -> {
            if (navigator != null) navigator.openFoodDining();
        });

        Destination culture = viewModel.findDestination("laas-geel");
        if (culture != null) {
            String image = culture.getImageUrls() != null && culture.getImageUrls().size() > 1
                    ? culture.getImageUrls().get(1)
                    : culture.getPrimaryImageUrl();
            loadImage(binding.ivCultureImage, image);
        }
        binding.cardCulture.setOnClickListener(v -> {
            if (navigator != null) navigator.openGuide(GuideEntry.SECTION_CULTURE);
        });
        binding.cardGuideShopping.setOnClickListener(v -> {
            if (navigator != null) navigator.openGuide(GuideEntry.SECTION_SHOPPING);
        });
        binding.cardGuideTravel.setOnClickListener(v -> {
            if (navigator != null) navigator.openGuide(GuideEntry.SECTION_TRAVEL);
        });
        binding.cardGuideEmergency.setOnClickListener(v -> {
            if (navigator != null) navigator.openGuide(GuideEntry.SECTION_EMERGENCY);
        });
    }

    private void loadImage(android.widget.ImageView imageView, String url) {
        ImageUtils.loadEditorialImage(imageView, url);
    }

    private void setupDots(int count) {
        binding.dotsContainer.removeAllViews();
        dots.clear();
        for (int i = 0; i < count; i++) {
            View dot = new View(requireContext());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    dp(i == 0 ? 20 : 8), dp(8));
            params.setMarginEnd(dp(6));
            dot.setLayoutParams(params);
            dot.setBackgroundResource(i == 0
                    ? R.drawable.bg_dot_active
                    : R.drawable.bg_dot_inactive);
            binding.dotsContainer.addView(dot);
            dots.add(dot);
        }
    }

    private void updateDots(int selectedPosition) {
        for (int i = 0; i < dots.size(); i++) {
            View dot = dots.get(i);
            LinearLayout.LayoutParams params =
                    (LinearLayout.LayoutParams) dot.getLayoutParams();
            params.width = dp(i == selectedPosition ? 20 : 8);
            dot.setLayoutParams(params);
            dot.setBackgroundResource(i == selectedPosition
                    ? R.drawable.bg_dot_active
                    : R.drawable.bg_dot_inactive);
        }
    }

    private void updateLanguageChip() {
        String language = LocaleHelper.getLanguage(requireContext());
        String label = "EN";
        if ("so".equalsIgnoreCase(language)) label = "SO";
        else if ("ar".equalsIgnoreCase(language)) label = "AR";
        binding.btnLanguageChip.setText(label);
    }

    private void showLanguageDialog() {
        LanguageSelectionDialog dialog = LanguageSelectionDialog.newInstance();
        dialog.setOnLanguageSelectedListener(langCode -> updateLanguageChip());
        dialog.show(getChildFragmentManager(), "LanguageSelectionDialog");
    }

    private void showAdvisoryDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.home_notice_title)
                .setMessage(R.string.home_notice_body)
                .setPositiveButton(R.string.home_notice_dismiss, null)
                .show();
    }

    private void showCreditsDialog() {
        List<String> credits = viewModel.getPhotoCredits();
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.home_photo_credits)
                .setMessage(TextUtils.join("\n", credits))
                .setPositiveButton(R.string.action_close, null)
                .show();
    }

    private void openAllDestinations() {
        if (navigator != null) navigator.openAllDestinations();
    }

    private void openCategory(Category category) {
        if (navigator != null) {
            navigator.openCategory(category.getId(),
                    category.getDisplayName(requireContext()));
        }
    }

    private void openDestination(Destination destination) {
        if (navigator != null) navigator.openDestination(destination);
    }

    private void toggleFavorite(Destination destination) {
        boolean wasFavorite = favoriteIds.contains(destination.getId());
        viewModel.toggleFavorite(destination.getId());
        Snackbar.make(binding.homeScroll,
                wasFavorite ? R.string.details_removed_favorite : R.string.details_added_favorite,
                Snackbar.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onStart() {
        super.onStart();
        autoScrollHandler.removeCallbacks(autoScrollRunnable);
        autoScrollHandler.postDelayed(autoScrollRunnable, AUTO_SCROLL_DELAY_MS);
    }

    @Override
    public void onStop() {
        super.onStop();
        autoScrollHandler.removeCallbacks(autoScrollRunnable);
    }

    @Override
    public void onDestroyView() {
        autoScrollHandler.removeCallbacks(autoScrollRunnable);
        binding.viewPagerFeatured.unregisterOnPageChangeCallback(pageChangeCallback);
        binding.viewPagerFeatured.setAdapter(null);
        binding.recyclerPopular.setAdapter(null);
        binding.recyclerNearby.setAdapter(null);
        binding.recyclerCategories.setAdapter(null);
        binding.recyclerStays.setAdapter(null);
        super.onDestroyView();
        binding = null;
    }
}
