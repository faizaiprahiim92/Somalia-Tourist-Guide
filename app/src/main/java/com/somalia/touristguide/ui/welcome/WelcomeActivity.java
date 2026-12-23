package com.somalia.touristguide.ui.welcome;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import com.somalia.touristguide.MainActivity;
import com.somalia.touristguide.databinding.ActivityWelcomeBinding;
import com.somalia.touristguide.ui.BaseActivity;
import com.somalia.touristguide.ui.language.LanguageSelectionDialog;
import com.somalia.touristguide.utils.LocaleHelper;

public class WelcomeActivity extends BaseActivity {

    private static final String PREFS_NAME = "somalia_tourist_settings";
    private static final String PREF_FIRST_LAUNCH = "is_first_launch";

    private ActivityWelcomeBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWelcomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        updateLanguageChipLabel();

        binding.chipSelectLanguage.setOnClickListener(v -> showLanguageDialog());

        binding.btnGetStarted.setOnClickListener(v -> {
            markFirstLaunchCompleted();
            Intent intent = new Intent(WelcomeActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        binding.btnExploreAsGuest.setOnClickListener(v -> {
            markFirstLaunchCompleted();
            Intent intent = new Intent(WelcomeActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void updateLanguageChipLabel() {
        String lang = LocaleHelper.getLanguage(this);
        String label = "EN";
        if ("so".equalsIgnoreCase(lang)) label = "SO";
        else if ("ar".equalsIgnoreCase(lang)) label = "AR";

        binding.chipSelectLanguage.setText(label);
    }

    private void showLanguageDialog() {
        LanguageSelectionDialog dialog = LanguageSelectionDialog.newInstance();
        dialog.setOnLanguageSelectedListener(langCode -> updateLanguageChipLabel());
        dialog.show(getSupportFragmentManager(), "LanguageSelectionDialog");
    }

    private void markFirstLaunchCompleted() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putBoolean(PREF_FIRST_LAUNCH, false).apply();
    }
}
