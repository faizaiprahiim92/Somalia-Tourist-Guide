package com.somalia.touristguide.ui.splash;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import com.somalia.touristguide.MainActivity;
import com.somalia.touristguide.databinding.ActivitySplashBinding;
import com.somalia.touristguide.ui.BaseActivity;
import com.somalia.touristguide.ui.welcome.WelcomeActivity;

public class SplashActivity extends BaseActivity {

    private static final int SPLASH_DELAY_MS = 2200;
    private static final String PREFS_NAME = "somalia_tourist_settings";
    private static final String PREF_FIRST_LAUNCH = "is_first_launch";

    private ActivitySplashBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        startLogoAnimation();

        new Handler(Looper.getMainLooper()).postDelayed(this::checkNavigation, SPLASH_DELAY_MS);
    }

    private void startLogoAnimation() {
        binding.brandContainer.setAlpha(0f);
        binding.brandContainer.setScaleX(0.8f);
        binding.brandContainer.setScaleY(0.8f);

        ObjectAnimator alphaAnim = ObjectAnimator.ofFloat(binding.brandContainer, View.ALPHA, 0f, 1f);
        ObjectAnimator scaleXAnim = ObjectAnimator.ofFloat(binding.brandContainer, View.SCALE_X, 0.8f, 1f);
        ObjectAnimator scaleYAnim = ObjectAnimator.ofFloat(binding.brandContainer, View.SCALE_Y, 0.8f, 1f);

        AnimatorSet set = new AnimatorSet();
        set.playTogether(alphaAnim, scaleXAnim, scaleYAnim);
        set.setDuration(1200);
        set.start();
    }

    private void checkNavigation() {
        if (isFinishing()) return;

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean isFirstLaunch = prefs.getBoolean(PREF_FIRST_LAUNCH, true);

        Intent intent;
        if (isFirstLaunch) {
            intent = new Intent(SplashActivity.this, WelcomeActivity.class);
        } else {
            intent = new Intent(SplashActivity.this, MainActivity.class);
        }

        startActivity(intent);
        finish();
    }
}
