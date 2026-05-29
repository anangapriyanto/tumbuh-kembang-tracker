package com.tumbuhkembang.presentation.ui.auth;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.tumbuhkembang.MainActivity;
import com.tumbuhkembang.R;
import com.tumbuhkembang.data.local.dao.UserDao;
import com.tumbuhkembang.data.local.dao.MilestoneMasterDao;
import com.tumbuhkembang.data.local.dao.VaccineMasterDao;
import com.tumbuhkembang.data.local.entity.UserEntity;
import com.tumbuhkembang.databinding.ActivityAuthBinding;
import com.tumbuhkembang.util.DatabaseSeeder;
import dagger.hilt.android.AndroidEntryPoint;
import java.util.HashMap;
import java.util.Map;
import javax.inject.Inject;

@AndroidEntryPoint
public class AuthActivity extends AppCompatActivity {

    private static final int RC_SIGN_IN = 9001;

    private ActivityAuthBinding binding;
    private boolean isLoginMode = false;
    private FirebaseAuth mAuth;
    private GoogleSignInClient mGoogleSignInClient;

    @Inject
    public UserDao userDao;

    @Inject
    public MilestoneMasterDao milestoneMasterDao;

    @Inject
    public VaccineMasterDao vaccineMasterDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Seed database milestones & vaccines standard guidelines
        DatabaseSeeder.seedIfNeeded(milestoneMasterDao, vaccineMasterDao);

        // Setup ViewBinding
        binding = ActivityAuthBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Configure Google Sign-In options
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        // Play premium entrance slide-up card animation
        android.view.animation.Animation slideUp = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.slide_up_fade);
        binding.cardAuthForm.startAnimation(slideUp);

        // Check if there is already a user registered in the local database to set initial mode
        new Thread(() -> {
            UserEntity existingUser = userDao.getFirstUser();
            if (existingUser != null) {
                runOnUiThread(() -> {
                    isLoginMode = true;
                    applyModeChange();
                });
            } else {
                runOnUiThread(() -> {
                    isLoginMode = false;
                    applyModeChange();
                });
            }
        }).start();

        // Switch Auth Mode click listener
        binding.tvSwitchMode.setOnClickListener(v -> {
            isLoginMode = !isLoginMode;
            applyModeChange();
        });

        // Submit Button Action (Standard Email / Password)
        binding.btnAction.setOnClickListener(v -> handleAuthSubmit());

        // Google Sign-In Button Action
        binding.btnGoogle.setOnClickListener(v -> {
            Toast.makeText(this, "Menghubungkan Google...", Toast.LENGTH_SHORT).show();
            Intent signInIntent = mGoogleSignInClient.getSignInIntent();
            startActivityForResult(signInIntent, RC_SIGN_IN);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                if (account != null) {
                    firebaseAuthWithGoogle(account.getIdToken());
                }
            } catch (ApiException e) {
                Toast.makeText(this, "Google Sign-In Gagal: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {
        binding.btnAction.setEnabled(false);
        binding.btnGoogle.setEnabled(false);
        Toast.makeText(this, "Menghubungkan dengan Firebase...", Toast.LENGTH_SHORT).show();

        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
            .addOnCompleteListener(this, task -> {
                if (task.isSuccessful()) {
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null) {
                        saveUserToFirestoreAndLocal(user.getUid(), user.getDisplayName(), user.getEmail());
                    }
                } else {
                    binding.btnAction.setEnabled(true);
                    binding.btnGoogle.setEnabled(true);
                    Toast.makeText(AuthActivity.this, "Otentikasi Google Gagal: " + 
                            (task.getException() != null ? task.getException().getMessage() : "Koneksi Bermasalah"), 
                            Toast.LENGTH_LONG).show();
                }
            });
    }

    private void applyModeChange() {
        if (isLoginMode) {
            binding.tvFormTitle.setText("Masuk Akun");
            binding.tilName.setVisibility(View.GONE);
            binding.btnAction.setText("Masuk");
            binding.tvSwitchMode.setText("Belum punya akun? Daftar di sini");
        } else {
            binding.tvFormTitle.setText("Daftar Akun Baru");
            binding.tilName.setVisibility(View.VISIBLE);
            binding.btnAction.setText("Daftar Sekarang");
            binding.tvSwitchMode.setText("Sudah punya akun? Masuk di sini");
        }
        binding.etEmail.setText("");
        binding.etName.setText("");
        binding.etPassword.setText("");
    }

    private void handleAuthSubmit() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String name = binding.etName.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            binding.tilEmail.setError("Email wajib diisi");
            return;
        } else {
            binding.tilEmail.setError(null);
        }

        if (TextUtils.isEmpty(password) || password.length() < 8) {
            binding.tilPassword.setError("Sandi minimal 8 karakter");
            return;
        } else {
            binding.tilPassword.setError(null);
        }

        binding.btnAction.setEnabled(false);
        binding.btnGoogle.setEnabled(false);

        if (isLoginMode) {
            // Firebase Login
            mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            saveUserToFirestoreAndLocal(user.getUid(), null, email);
                        }
                    } else {
                        binding.btnAction.setEnabled(true);
                        binding.btnGoogle.setEnabled(true);
                        Toast.makeText(AuthActivity.this, "Gagal Masuk: " + 
                                (task.getException() != null ? task.getException().getMessage() : "Email atau Sandi salah"), 
                                Toast.LENGTH_LONG).show();
                    }
                });
        } else {
            // Firebase Registration
            if (TextUtils.isEmpty(name)) {
                binding.tilName.setError("Nama wajib diisi");
                binding.btnAction.setEnabled(true);
                binding.btnGoogle.setEnabled(true);
                return;
            } else {
                binding.tilName.setError(null);
            }

            // Standard requirement check: at least 1 digit in password (as per FR-AUTH-01)
            boolean hasDigit = false;
            for (char c : password.toCharArray()) {
                if (Character.isDigit(c)) {
                    hasDigit = true;
                    break;
                }
            }
            if (!hasDigit) {
                binding.tilPassword.setError("Kata sandi harus mengandung setidaknya 1 angka");
                binding.btnAction.setEnabled(true);
                binding.btnGoogle.setEnabled(true);
                return;
            } else {
                binding.tilPassword.setError(null);
            }

            mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            saveUserToFirestoreAndLocal(user.getUid(), name, email);
                        }
                    } else {
                        binding.btnAction.setEnabled(true);
                        binding.btnGoogle.setEnabled(true);
                        Toast.makeText(AuthActivity.this, "Gagal Mendaftar: " + 
                                (task.getException() != null ? task.getException().getMessage() : "Email sudah terdaftar"), 
                                Toast.LENGTH_LONG).show();
                    }
                });
        }
    }

    private void saveUserToFirestoreAndLocal(String uid, @Nullable String name, String email) {
        // 1. Sync profile metadata to Cloud Firestore
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("uid", uid);
        if (name != null) userMap.put("name", name);
        userMap.put("email", email);
        userMap.put("updatedAt", System.currentTimeMillis());

        db.collection("users").document(uid)
            .set(userMap, SetOptions.merge())
            .addOnCompleteListener(task -> {
                // Irrespective of firestore completion (online or offline), continue to local Room DB mapper
                syncToLocalDatabase(email, name);
            });
    }

    private void syncToLocalDatabase(String email, @Nullable String name) {
        new Thread(() -> {
            UserEntity localUser = userDao.getByEmail(email);
            long localUserId;
            if (localUser == null) {
                String finalName = name != null ? name : "Pengguna TumbuhKembang";
                UserEntity newUser = new UserEntity(email, finalName, "firebase_auth_synced", System.currentTimeMillis());
                localUserId = userDao.insert(newUser);
            } else {
                localUserId = localUser.id;
            }

            // Save active session keys
            saveUserSession(localUserId);

            runOnUiThread(() -> {
                Toast.makeText(this, "Masuk Berhasil!", Toast.LENGTH_SHORT).show();
                navigateToMain();
            });
        }).start();
    }

    private void saveUserSession(long userId) {
        SharedPreferences sharedPref = getSharedPreferences("TumbuhKembangPref", Context.MODE_PRIVATE);
        sharedPref.edit().putLong("ACTIVE_USER_ID", userId).apply();
    }

    private void navigateToMain() {
        Intent intent = new Intent(AuthActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
