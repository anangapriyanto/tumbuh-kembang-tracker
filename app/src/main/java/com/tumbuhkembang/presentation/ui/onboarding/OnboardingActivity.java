package com.tumbuhkembang.presentation.ui.onboarding;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import androidx.appcompat.app.AppCompatActivity;
import com.tumbuhkembang.R;
import com.tumbuhkembang.databinding.ActivityOnboardingBinding;
import com.tumbuhkembang.presentation.ui.auth.AuthActivity;

public class OnboardingActivity extends AppCompatActivity {

    private ActivityOnboardingBinding binding;
    private int currentSlide = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Play initial entrance animation
        animateCard();

        // Setup Slide content
        updateSlideContent();

        // Next Button click listener
        binding.btnOnboardingNext.setOnClickListener(v -> {
            if (currentSlide < 2) {
                currentSlide++;
                animateCard();
                updateSlideContent();
            } else {
                navigateToAuth();
            }
        });

        // Skip Button click listener
        binding.tvSkipOnboarding.setOnClickListener(v -> navigateToAuth());
    }

    private void animateCard() {
        Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up_fade);
        binding.cardOnboarding.startAnimation(slideUp);
    }

    private void updateSlideContent() {
        if (currentSlide == 0) {
            binding.tvOnboardingTitle.setText("KMS Digital Interaktif");
            binding.tvOnboardingDesc.setText("Pantau kurva pertumbuhan anak Anda secara digital dan presisi sesuai standar WHO dengan mudah di genggaman Anda.");
            binding.btnOnboardingNext.setText("Lanjut");
            
            // Dot Indicators
            binding.dot1.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
            binding.dot2.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#A9DFBF")));
            binding.dot3.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#A9DFBF")));
            
        } else if (currentSlide == 1) {
            binding.tvOnboardingTitle.setText("SDIDTK Milestone");
            binding.tvOnboardingDesc.setText("Pantau tahapan perkembangan kognitif, bahasa, motorik kasar, dan halus buah hati secara terstruktur berdasarkan panduan Kemenkes RI.");
            binding.btnOnboardingNext.setText("Lanjut");
            
            // Dot Indicators
            binding.dot1.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#A9DFBF")));
            binding.dot2.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
            binding.dot3.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#A9DFBF")));
            
        } else if (currentSlide == 2) {
            binding.tvOnboardingTitle.setText("Imunisasi & Laporan PDF");
            binding.tvOnboardingDesc.setText("Jangan pernah lupa jadwal imunisasi penting anak, serta cetak laporan tumbuh kembang berformat PDF lokal secara instan kapan saja.");
            binding.btnOnboardingNext.setText("Mulai Sekarang");
            
            // Dot Indicators
            binding.dot1.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#A9DFBF")));
            binding.dot2.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#A9DFBF")));
            binding.dot3.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        }
    }

    private void navigateToAuth() {
        // Mark onboarding as completed so it won't show again
        SharedPreferences sharedPref = getSharedPreferences("TumbuhKembangPref", Context.MODE_PRIVATE);
        sharedPref.edit().putBoolean("FIRST_RUN", false).apply();

        Intent intent = new Intent(OnboardingActivity.this, AuthActivity.class);
        startActivity(intent);
        finish();
    }
}
