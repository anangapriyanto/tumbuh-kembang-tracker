package com.tumbuhkembang;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
import com.tumbuhkembang.databinding.ActivityMainBinding;
import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check active user session via Firebase Auth
        if (com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser() == null) {
            android.content.Intent intent = new android.content.Intent(this, com.tumbuhkembang.presentation.ui.auth.AuthActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        // Inflate view using ViewBinding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Set up NavHostFragment and NavController
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_activity_main);
        if (navHostFragment != null) {
            NavController navController = navHostFragment.getNavController();
            // Bind BottomNavigationView with Navigation Controller
            NavigationUI.setupWithNavController(binding.navView, navController);
        }
    }
}
