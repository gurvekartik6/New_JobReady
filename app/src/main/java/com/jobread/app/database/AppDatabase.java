package com.jobread.app.database;

import android.content.Context;
import androidx.room.*;
import com.jobread.app.database.converters.Converters;
import com.jobread.app.database.dao.*;
import com.jobread.app.database.entities.*;

@Database(
    entities = {
        JobEntity.class,
        InterviewNoteEntity.class,
        OfferEntity.class,
        AchievementEntity.class,
        UserStatsEntity.class
    },
    version = 2,
    exportSchema = false
)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {
    private static final String DB_NAME = "jobread_database";
    private static volatile AppDatabase sInstance;

    public abstract JobDao jobDao();
    public abstract InterviewNoteDao interviewNoteDao();
    public abstract OfferDao offerDao();
    public abstract AchievementDao achievementDao();
    public abstract UserStatsDao userStatsDao();

    public static AppDatabase getInstance(Context context) {
        if (sInstance == null) {
            synchronized (AppDatabase.class) {
                if (sInstance == null) {
                    sInstance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            DB_NAME)
                        .fallbackToDestructiveMigration()
                        .build();
                }
            }
        }
        return sInstance;
    }

    public static AppDatabase getInMemoryInstance(Context context) {
        return Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .allowMainThreadQueries().build();
    }

    public static void destroyInstance() { sInstance = null; }
}
