package com.jobread.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.jobread.app.*;
import com.jobread.app.database.AppDatabase;
import com.jobread.app.utils.*;
import javax.inject.Inject;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1500L;
    @Inject PreferenceManager mPreferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ((JobReadApplication) getApplication()).getAppComponent().inject(this);
        setContentView(R.layout.activity_splash);
        new Handler(Looper.getMainLooper()).postDelayed(this::checkAuthAndNavigate, SPLASH_DELAY_MS);
    }

    private void checkAuthAndNavigate() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String savedUserId = mPreferenceManager.getUserId();
        if (currentUser != null && savedUserId != null) {
            // Ensure mock data is seeded
            MockDataSeeder.seedIfEmpty(AppDatabase.getInstance(this), savedUserId);
            navigateToMain();
        } else {
            navigateToAuth();
        }
    }

    private void navigateToMain() { startActivity(new Intent(this, MainActivity.class)); finish(); }
    private void navigateToAuth() { startActivity(new Intent(this, AuthActivity.class)); finish(); }
}
