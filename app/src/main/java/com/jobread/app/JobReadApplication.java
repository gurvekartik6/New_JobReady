package com.jobread.app;

import android.app.Application;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.multidex.MultiDex;
import com.jobread.app.di.*;
import com.jobread.app.utils.*;

public class JobReadApplication extends Application {

    private AppComponent mAppComponent;
    private static JobReadApplication sInstance;

    @Override
    public void onCreate() {
        super.onCreate();
        sInstance = this;
        MultiDex.install(this);

        mAppComponent = DaggerAppComponent.builder()
                .appModule(new AppModule(this))
                .networkModule(new NetworkModule())
                .build();

        NotificationUtils.createNotificationChannels(this);

        PreferenceManager prefs = new PreferenceManager(this);
        AppCompatDelegate.setDefaultNightMode(prefs.getThemeMode());

        // Seed mock data for demo purposes when user is already logged in
        String userId = prefs.getUserId();
        if (userId != null && !userId.isEmpty()) {
            com.jobread.app.database.AppDatabase db =
                com.jobread.app.database.AppDatabase.getInstance(this);
            MockDataSeeder.seedIfEmpty(db, userId);
        }
    }

    public AppComponent getAppComponent() { return mAppComponent; }
    public static JobReadApplication getInstance() { return sInstance; }
}
