package com.somalia.touristguide.ui.settings;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.somalia.touristguide.R;
import com.somalia.touristguide.data.repositories.DestinationRepository;
import com.somalia.touristguide.data.repositories.GeographyRepository;
import com.somalia.touristguide.data.repositories.HotelRepository;
import com.somalia.touristguide.data.repositories.VenueRepository;
import com.somalia.touristguide.data.sync.FirestoreSyncService;
import com.somalia.touristguide.databinding.FragmentSettingsBinding;
import com.somalia.touristguide.ui.language.LanguageSelectionDialog;
import com.somalia.touristguide.utils.ImageUtils;
import com.somalia.touristguide.utils.LocaleHelper;
import com.somalia.touristguide.utils.ThemeManager;

import java.util.ArrayList;
import java.util.List;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.tvSettingVersion.setText(
                getString(R.string.settings_version, versionName()));
        updateSettingsUI();

        binding.cardSettingLanguage.setOnClickListener(v -> showLanguageDialog());
        binding.cardSettingTheme.setOnClickListener(v -> cycleThemeMode());
        binding.cardSettingCredits.setOnClickListener(v -> showCreditsDialog());
        binding.cardSettingCache.setOnClickListener(v -> clearImageCache());
    }

    private void updateSettingsUI() {
        if (binding == null) return;

        String lang = LocaleHelper.getLanguage(requireContext());
        int languageRes = R.string.lang_english;
        if ("so".equalsIgnoreCase(lang)) languageRes = R.string.lang_somali;
        else if ("ar".equalsIgnoreCase(lang)) languageRes = R.string.lang_arabic;
        binding.tvSettingCurrentLanguage.setText(languageRes);

        int themeMode = ThemeManager.getSavedThemeMode(requireContext());
        int themeRes = R.string.settings_theme_light;
        if (themeMode == ThemeManager.MODE_SYSTEM) themeRes = R.string.settings_theme_system;
        else if (themeMode == ThemeManager.MODE_DARK) themeRes = R.string.settings_theme_dark;
        binding.tvSettingCurrentTheme.setText(themeRes);

        GeographyRepository geography = GeographyRepository.getInstance();
        binding.tvSettingDataStatus.setText(FirestoreSyncService.isConfigured()
                ? R.string.settings_data_online : R.string.settings_data_offline);
        binding.tvSettingDataCounts.setText(getString(R.string.settings_data_counts,
                geography.getRegionCount(), geography.getCityCount(),
                geography.getDistrictCount()));
    }

    private void showLanguageDialog() {
        LanguageSelectionDialog dialog = LanguageSelectionDialog.newInstance();
        dialog.setOnLanguageSelectedListener(langCode -> updateSettingsUI());
        dialog.show(getChildFragmentManager(), "LanguageSelectionDialog");
    }

    private void showCreditsDialog() {
        List<String> credits = new ArrayList<>(DestinationRepository.getInstance().getAllCredits());
        credits.addAll(HotelRepository.getInstance().getAllCredits());
        credits.addAll(VenueRepository.getInstance().getAllCredits());
        String message = credits.isEmpty()
                ? getString(R.string.home_credits_body)
                : TextUtils.join("\n\n", credits);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.home_photo_credits)
                .setMessage(message)
                .setPositiveButton(R.string.action_close, null)
                .show();
    }

    private String versionName() {
        try {
            String version = requireContext().getPackageManager()
                    .getPackageInfo(requireContext().getPackageName(), 0).versionName;
            return version == null ? "" : version;
        } catch (android.content.pm.PackageManager.NameNotFoundException exception) {
            return "";
        }
    }

    private void clearImageCache() {
        ImageUtils.clearMemoryCache(requireContext());
        ImageUtils.clearDiskCacheAsync(requireContext());
        Snackbar.make(binding.getRoot(), R.string.settings_cache_cleared,
                Snackbar.LENGTH_SHORT).show();
    }

    private void cycleThemeMode() {
        int currentMode = ThemeManager.getSavedThemeMode(requireContext());
        int nextMode;
        if (currentMode == ThemeManager.MODE_LIGHT) nextMode = ThemeManager.MODE_DARK;
        else if (currentMode == ThemeManager.MODE_DARK) nextMode = ThemeManager.MODE_SYSTEM;
        else nextMode = ThemeManager.MODE_LIGHT;

        ThemeManager.setThemeMode(requireContext(), nextMode);
        updateSettingsUI();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateSettingsUI();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
