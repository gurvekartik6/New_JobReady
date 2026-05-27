package com.jobread.app.di;

import com.jobread.app.activities.*;
import com.jobread.app.fragments.*;
import com.jobread.app.workers.FollowUpNotificationWorker;
import javax.inject.Singleton;
import dagger.Component;

@Singleton
@Component(modules = {AppModule.class, NetworkModule.class})
public interface AppComponent {
    void inject(SplashActivity a);
    void inject(AuthActivity a);
    void inject(MainActivity a);
    void inject(AddEditJobActivity a);
    void inject(JobDetailActivity a);
    void inject(SettingsActivity a);
    void inject(KanbanActivity a);
    void inject(AnalyticsActivity a);
    void inject(InterviewPrepActivity a);
    void inject(OfferCompareActivity a);
    void inject(GamificationActivity a);
    void inject(DashboardFragment f);
    void inject(JobListFragment f);
    void inject(FollowUpNotificationWorker w);
    ViewModelFactory viewModelFactory();
}
