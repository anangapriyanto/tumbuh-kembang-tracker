package com.tumbuhkembang.presentation.ui.splash;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import androidx.appcompat.app.AppCompatActivity;
import com.tumbuhkembang.MainActivity;
import com.tumbuhkembang.R;
import com.tumbuhkembang.databinding.ActivitySplashBinding;
import com.tumbuhkembang.presentation.ui.auth.AuthActivity;
import com.tumbuhkembang.presentation.ui.onboarding.OnboardingActivity;

public class SplashActivity extends AppCompatActivity {

    private ActivitySplashBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Bind layout
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Play premium scale-up & fade-in animation
        Animation scaleAnimation = AnimationUtils.loadAnimation(this, R.anim.fade_in_scale);
        binding.layoutSplashCenter.startAnimation(scaleAnimation);

        // Hold for 2000ms then route
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SharedPreferences sharedPref = getSharedPreferences("TumbuhKembangPref", Context.MODE_PRIVATE);
            boolean isFirstRun = sharedPref.getBoolean("FIRST_RUN", true);

            if (isFirstRun) {
                // Route to onboarding tour
                Intent intent = new Intent(SplashActivity.this, OnboardingActivity.class);
                startActivity(intent);
            } else {
                // Check if user has an active Firebase session
                if (com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser() != null) {
                    // Automatically redirect to MainActivity (Beranda)
                    Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                    startActivity(intent);
                } else {
                    // Direct to Auth screen
                    Intent intent = new Intent(SplashActivity.this, AuthActivity.class);
                    startActivity(intent);
                }
            }
            finish();
        }, 2000);
    }
}
