package com.jobread.app.viewmodels;

import androidx.lifecycle.*;
import com.jobread.app.database.entities.AchievementEntity;
import com.jobread.app.database.entities.UserStatsEntity;
import com.jobread.app.repositories.GamificationRepository;
import com.jobread.app.utils.PreferenceManager;
import java.util.List;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class GamificationViewModel extends ViewModel {
    private final GamificationRepository mRepo;
    private final PreferenceManager mPrefs;
    private final CompositeDisposable mDisposables = new CompositeDisposable();

    private final MutableLiveData<UserStatsEntity> mStatsLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<AchievementEntity>> mAchievementsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> mLoadingLiveData = new MutableLiveData<>(false);

    public GamificationViewModel(GamificationRepository repo, PreferenceManager prefs) {
        mRepo = repo; mPrefs = prefs;
    }

    public LiveData<UserStatsEntity> getStats() { return mStatsLiveData; }
    public LiveData<List<AchievementEntity>> getAchievements() { return mAchievementsLiveData; }
    public LiveData<Boolean> getLoading() { return mLoadingLiveData; }

    public void load() {
        String userId = mPrefs.getUserId();
        if (userId == null) return;
        mLoadingLiveData.setValue(true);

        mDisposables.add(
            mRepo.getStats(userId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(stats -> {
                    mStatsLiveData.setValue(stats);
                    mLoadingLiveData.setValue(false);
                }, e -> mLoadingLiveData.setValue(false))
        );

        mDisposables.add(
            mRepo.getAllAchievements(userId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(mAchievementsLiveData::setValue, e -> {})
        );
    }

    @Override protected void onCleared() { super.onCleared(); mDisposables.clear(); }
}
