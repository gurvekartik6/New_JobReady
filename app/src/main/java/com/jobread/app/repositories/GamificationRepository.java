package com.jobread.app.repositories;

import com.jobread.app.database.dao.AchievementDao;
import com.jobread.app.database.dao.UserStatsDao;
import com.jobread.app.database.entities.AchievementEntity;
import com.jobread.app.database.entities.UserStatsEntity;
import java.util.Date;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import io.reactivex.rxjava3.core.*;

@Singleton
public class GamificationRepository {
    private final AchievementDao mAchievementDao;
    private final UserStatsDao mUserStatsDao;

    @Inject
    public GamificationRepository(AchievementDao achievementDao, UserStatsDao userStatsDao) {
        this.mAchievementDao = achievementDao;
        this.mUserStatsDao = userStatsDao;
    }

    public Completable insertStats(UserStatsEntity stats) { return mUserStatsDao.insert(stats); }
    public Completable updateStats(UserStatsEntity stats) { return mUserStatsDao.update(stats); }
    public Single<UserStatsEntity> getStats(String userId) { return mUserStatsDao.getStats(userId); }
    public Completable addXp(String userId, int xp) { return mUserStatsDao.addXp(userId, xp); }
    public Completable updateStreak(String userId, int streak, Date date) { return mUserStatsDao.updateStreak(userId, streak, date); }
    public Completable updateHealthScore(String userId, int score) { return mUserStatsDao.updateHealthScore(userId, score); }
    public Completable incrementCoverLetters(String userId) { return mUserStatsDao.incrementCoverLetters(userId); }
    public Completable incrementPrepSessions(String userId) { return mUserStatsDao.incrementPrepSessions(userId); }

    public Completable insertAllAchievements(List<AchievementEntity> list) { return mAchievementDao.insertAll(list); }
    public Flowable<List<AchievementEntity>> getAllAchievements(String userId) { return mAchievementDao.getAllAchievements(userId); }
    public Single<List<AchievementEntity>> getUnlocked(String userId) { return mAchievementDao.getUnlockedAchievements(userId); }
    public Completable unlock(String userId, String type, Date date) { return mAchievementDao.unlock(userId, type, date); }
}
