package com.jobread.app.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.google.firebase.auth.FirebaseAuth;
import com.jobread.app.*;
import com.jobread.app.database.AppDatabase;
import com.jobread.app.databinding.ActivityMainBinding;
import com.jobread.app.fragments.*;
import com.jobread.app.utils.*;
import javax.inject.Inject;

public class MainActivity extends AppCompatActivity {

    private static final int NOTIFICATION_PERMISSION_CODE = 1001;
    private ActivityMainBinding mBinding;
    @Inject PreferenceManager mPreferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ((JobReadApplication) getApplication()).getAppComponent().inject(this);
        mBinding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(mBinding.getRoot());

        setSupportActionBar(mBinding.toolbar);
        setupBottomNavigation();
        requestNotificationPermission();
        scheduleNotifications();

        // Seed mock data after login
        String userId = mPreferenceManager.getUserId();
        if (userId != null) {
            MockDataSeeder.seedIfEmpty(AppDatabase.getInstance(this), userId);
        }

        if (savedInstanceState == null) showFragment(new DashboardFragment());
    }

    private void setupBottomNavigation() {
        mBinding.bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) { showFragment(new DashboardFragment()); return true; }
            if (id == R.id.nav_jobs) { showFragment(new JobListFragment()); return true; }
            return false;
        });
    }

    private void showFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_CODE);
        }
    }

    private void scheduleNotifications() {
        if (mPreferenceManager.areNotificationsEnabled()) {
            WorkManagerUtils.scheduleFollowUpNotification(this,
                mPreferenceManager.getNotificationHour(), mPreferenceManager.getNotificationMinute());
        }
    }

    @Override public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_kanban) { startActivity(new Intent(this, KanbanActivity.class)); return true; }
        if (id == R.id.action_analytics) { startActivity(new Intent(this, AnalyticsActivity.class)); return true; }
        if (id == R.id.action_offers) { startActivity(new Intent(this, OfferCompareActivity.class)); return true; }
        if (id == R.id.action_achievements) { startActivity(new Intent(this, GamificationActivity.class)); return true; }
        if (id == R.id.action_settings) { startActivity(new Intent(this, SettingsActivity.class)); return true; }
        if (id == R.id.action_logout) { logout(); return true; }
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        FirebaseAuth.getInstance().signOut();
        mPreferenceManager.clearUser();
        WorkManagerUtils.cancelFollowUpNotification(this);
        Intent intent = new Intent(this, AuthActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onRequestPermissionsResult(int code, @NonNull String[] perms, @NonNull int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code == NOTIFICATION_PERMISSION_CODE)
            mPreferenceManager.setNotificationsEnabled(results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED);
    }
}
