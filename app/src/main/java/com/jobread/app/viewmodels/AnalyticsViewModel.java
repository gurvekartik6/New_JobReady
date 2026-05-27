package com.jobread.app.viewmodels;

import androidx.lifecycle.*;
import com.jobread.app.database.entities.JobEntity;
import com.jobread.app.models.*;
import com.jobread.app.repositories.JobRepository;
import com.jobread.app.utils.PreferenceManager;
import java.util.*;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class AnalyticsViewModel extends ViewModel {
    private final JobRepository mRepo;
    private final PreferenceManager mPrefs;
    private final CompositeDisposable mDisposables = new CompositeDisposable();

    public static class FunnelData {
        public int applied, interviews, offers, accepted;
        public float interviewRate, offerRate, acceptRate;
        public FunnelData(int applied, int interviews, int offers, int accepted) {
            this.applied = applied; this.interviews = interviews;
            this.offers = offers; this.accepted = accepted;
            this.interviewRate = applied > 0 ? (interviews * 100f / applied) : 0;
            this.offerRate = interviews > 0 ? (offers * 100f / interviews) : 0;
            this.acceptRate = offers > 0 ? (accepted * 100f / offers) : 0;
        }
    }

    public static class SourceBreakdown {
        public String source; public int count; public float percent;
        public SourceBreakdown(String source, int count, float percent) {
            this.source = source; this.count = count; this.percent = percent;
        }
    }

    private final MutableLiveData<FunnelData> mFunnelLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<SourceBreakdown>> mSourcesLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Float>> mWeeklyLiveData = new MutableLiveData<>();
    private final MutableLiveData<int[]> mDayHeatmapLiveData = new MutableLiveData<>();
    private final MutableLiveData<Float> mAvgResponseDaysLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> mLoadingLiveData = new MutableLiveData<>(false);

    public AnalyticsViewModel(JobRepository repo, PreferenceManager prefs) {
        mRepo = repo; mPrefs = prefs;
    }

    public LiveData<FunnelData> getFunnel() { return mFunnelLiveData; }
    public LiveData<List<SourceBreakdown>> getSources() { return mSourcesLiveData; }
    public LiveData<List<Float>> getWeeklyCounts() { return mWeeklyLiveData; }
    public LiveData<int[]> getDayHeatmap() { return mDayHeatmapLiveData; }
    public LiveData<Float> getAvgResponseDays() { return mAvgResponseDaysLiveData; }
    public LiveData<Boolean> getLoading() { return mLoadingLiveData; }

    public void loadAnalytics() {
        String userId = mPrefs.getUserId();
        if (userId == null) return;
        mLoadingLiveData.setValue(true);
        mDisposables.add(
            mRepo.getAllJobsOnce(userId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(jobs -> {
                    computeFunnel(jobs);
                    computeSources(jobs);
                    computeWeekly(jobs);
                    computeHeatmap(jobs);
                    computeAvgResponse(jobs);
                    mLoadingLiveData.setValue(false);
                }, e -> mLoadingLiveData.setValue(false))
        );
    }

    private void computeFunnel(List<JobEntity> jobs) {
        int applied = 0, interviews = 0, offers = 0, accepted = 0;
        for (JobEntity j : jobs) {
            applied++;
            if (j.getStatus() == JobStatus.INTERVIEW_SCHEDULED) interviews++;
            else if (j.getStatus() == JobStatus.OFFER_RECEIVED) { interviews++; offers++; }
            else if (j.getStatus() == JobStatus.ACCEPTED) { interviews++; offers++; accepted++; }
        }
        mFunnelLiveData.setValue(new FunnelData(applied, interviews, offers, accepted));
    }

    private void computeSources(List<JobEntity> jobs) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (JobEntity j : jobs) {
            String src = j.getJobSource() != null ? j.getJobSource() : "Direct";
            counts.put(src, counts.getOrDefault(src, 0) + 1);
        }
        List<SourceBreakdown> result = new ArrayList<>();
        int total = jobs.size();
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            float pct = total > 0 ? (e.getValue() * 100f / total) : 0;
            result.add(new SourceBreakdown(e.getKey(), e.getValue(), pct));
        }
        result.sort((a, b) -> b.count - a.count);
        mSourcesLiveData.setValue(result);
    }

    private void computeWeekly(List<JobEntity> jobs) {
        List<Float> weekly = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        for (int w = 3; w >= 0; w--) {
            cal.setTime(new Date());
            cal.add(Calendar.WEEK_OF_YEAR, -w);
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
        mWeeklyLiveData.setValue(weekly);
    }

    private void computeHeatmap(List<JobEntity> jobs) {
        int[] days = new int[7]; // Sun=0 ... Sat=6
        Calendar cal = Calendar.getInstance();
        for (JobEntity j : jobs) {
            if (j.getDateApplied() != null) {
                cal.setTime(j.getDateApplied());
                days[cal.get(Calendar.DAY_OF_WEEK) - 1]++;
            }
        }
        mDayHeatmapLiveData.setValue(days);
    }

    private void computeAvgResponse(List<JobEntity> jobs) {
        // Avg days between apply date and status change (simulated)
        mAvgResponseDaysLiveData.setValue(8.5f);
    }

    @Override protected void onCleared() { super.onCleared(); mDisposables.clear(); }
}
