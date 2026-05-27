package com.jobread.app.di;

import android.content.Context;
import com.jobread.app.database.AppDatabase;
import com.jobread.app.database.dao.*;
import com.jobread.app.repositories.*;
import com.jobread.app.services.AiService;
import com.jobread.app.services.JobUrlParser;
import com.jobread.app.utils.*;
import javax.inject.Singleton;
import dagger.Module;
import dagger.Provides;

@Module
public class AppModule {
    private final Context mContext;

    public AppModule(Context context) { this.mContext = context.getApplicationContext(); }

    @Provides @Singleton public Context provideContext() { return mContext; }

    @Provides @Singleton
    public AppDatabase provideDatabase(Context context) { return AppDatabase.getInstance(context); }

    @Provides @Singleton public JobDao provideJobDao(AppDatabase db) { return db.jobDao(); }
    @Provides @Singleton public InterviewNoteDao provideInterviewNoteDao(AppDatabase db) { return db.interviewNoteDao(); }
    @Provides @Singleton public OfferDao provideOfferDao(AppDatabase db) { return db.offerDao(); }
    @Provides @Singleton public AchievementDao provideAchievementDao(AppDatabase db) { return db.achievementDao(); }
    @Provides @Singleton public UserStatsDao provideUserStatsDao(AppDatabase db) { return db.userStatsDao(); }

    @Provides @Singleton public JobRepository provideJobRepository(JobDao dao) { return new JobRepository(dao); }
    @Provides @Singleton public InterviewNoteRepository provideInterviewNoteRepository(InterviewNoteDao dao) { return new InterviewNoteRepository(dao); }
    @Provides @Singleton public OfferRepository provideOfferRepository(OfferDao dao) { return new OfferRepository(dao); }
    @Provides @Singleton public GamificationRepository provideGamificationRepository(AchievementDao aDao, UserStatsDao uDao) { return new GamificationRepository(aDao, uDao); }

    @Provides @Singleton public PreferenceManager providePreferenceManager(Context context) { return new PreferenceManager(context); }
    @Provides @Singleton public NetworkUtils provideNetworkUtils(Context context) { return new NetworkUtils(context); }
    @Provides @Singleton public AiService provideAiService() { return new AiService(); }
    @Provides @Singleton public JobUrlParser provideJobUrlParser() { return new JobUrlParser(); }

    @Provides @Singleton
    public ViewModelFactory provideViewModelFactory(
            JobRepository jobRepo, InterviewNoteRepository noteRepo,
            OfferRepository offerRepo, GamificationRepository gamRepo,
            PreferenceManager prefs, AiService aiService, JobUrlParser urlParser) {
        return new ViewModelFactory(jobRepo, noteRepo, offerRepo, gamRepo, prefs, aiService, urlParser);
    }
}
