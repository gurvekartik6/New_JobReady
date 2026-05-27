package com.jobread.app.viewmodels;

import androidx.lifecycle.*;
import com.jobread.app.database.entities.*;
import com.jobread.app.models.*;
import com.jobread.app.repositories.*;
import com.jobread.app.utils.*;
import java.util.*;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class DashboardViewModel extends ViewModel {
    private final JobRepository mJobRepo;
    private final GamificationRepository mGamRepo;
    private final PreferenceManager mPrefs;
    private final CompositeDisposable mDisposables = new CompositeDisposable();

    private final MutableLiveData<DashboardStats> mStatsLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Float>> mWeeklyCountsLiveData = new MutableLiveData<>();
    private final MutableLiveData<UserStatsEntity> mUserStatsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> mLoadingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> mErrorLiveData = new MutableLiveData<>();

    public DashboardViewModel(JobRepository jobRepo, GamificationRepository gamRepo, PreferenceManager prefs) {
        mJobRepo = jobRepo; mGamRepo = gamRepo; mPrefs = prefs;
    }

    public LiveData<DashboardStats> getStats() { return mStatsLiveData; }
    public LiveData<List<Float>> getWeeklyCounts() { return mWeeklyCountsLiveData; }
    public LiveData<UserStatsEntity> getUserStats() { return mUserStatsLiveData; }
    public LiveData<Boolean> getLoading() { return mLoadingLiveData; }
    public LiveData<String> getError() { return mErrorLiveData; }

    public void loadDashboard() {
        String userId = mPrefs.getUserId();
        if (userId == null) return;
        mLoadingLiveData.setValue(true);

        mDisposables.add(
            Single.zip(
                mJobRepo.getTotalCount(userId),
                mJobRepo.getCountByStatus(userId, JobStatus.INTERVIEW_SCHEDULED),
                mJobRepo.getCountByStatus(userId, JobStatus.OFFER_RECEIVED),
                mJobRepo.getCountByStatus(userId, JobStatus.REJECTED),
                mJobRepo.getCountByStatus(userId, JobStatus.ACCEPTED),
                (total, interviews, offers, rejections, accepted) ->
                    new DashboardStats(total, interviews, offers, rejections, accepted)
            ).subscribeOn(Schedulers.io())
             .observeOn(AndroidSchedulers.mainThread())
             .subscribe(stats -> { mStatsLiveData.setValue(stats); mLoadingLiveData.setValue(false); },
                     e -> { mErrorLiveData.setValue(e.getMessage()); mLoadingLiveData.setValue(false); })
        );

        mDisposables.add(
            mJobRepo.getAllJobsOnce(userId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(jobs -> {
                    List<Float> weekly = new ArrayList<>();
                    Calendar cal = Calendar.getInstance();
                    for (int w = 3; w >= 0; w--) {
                        cal.setTime(new Date()); cal.add(Calendar.WEEK_OF_YEAR, -w);
                        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
                        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0);
                        Date start = cal.getTime();
                        cal.add(Calendar.DAY_OF_YEAR, 6);
                        cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 59);
                        Date end = cal.getTime();
                        long count = jobs.stream().filter(j -> j.getDateApplied() != null
                                && j.getDateApplied().after(start) && j.getDateApplied().before(end)).count();
                        weekly.add((float) count);
                    }
                    mWeeklyCountsLiveData.setValue(weekly);
                }, e -> {})
        );

        mDisposables.add(
            mGamRepo.getStats(userId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(mUserStatsLiveData::setValue, e -> {})
        );
    }

    public void refresh() { loadDashboard(); }

    @Override protected void onCleared() { super.onCleared(); mDisposables.clear(); }
}
