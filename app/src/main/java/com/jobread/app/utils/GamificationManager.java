package com.jobread.app.utils;

import com.jobread.app.database.AppDatabase;
import com.jobread.app.database.dao.AchievementDao;
import com.jobread.app.database.dao.UserStatsDao;
import com.jobread.app.database.entities.AchievementEntity;
import com.jobread.app.database.entities.UserStatsEntity;
import com.jobread.app.models.JobStatus;
import java.util.Calendar;
import java.util.Date;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class GamificationManager {

    // XP values for different actions
    public static final int XP_APPLY = 20;
    public static final int XP_FOLLOW_UP = 10;
    public static final int XP_STATUS_UPDATE = 15;
    public static final int XP_ADD_NOTES = 10;
    public static final int XP_INTERVIEW = 50;
    public static final int XP_OFFER = 100;
    public static final int XP_COVER_LETTER = 25;
    public static final int XP_PREP_SESSION = 30;

    private final AppDatabase mDb;
    private final String mUserId;

    public GamificationManager(AppDatabase db, String userId) {
        mDb = db;
        mUserId = userId;
    }

    public void onJobApplied(int totalApplications) {
        addXp(XP_APPLY);
        updateStreak();
        checkUnlock("FIRST_APP", totalApplications >= 1);
        checkUnlock("TEN_APPS", totalApplications >= 10);
        checkUnlock("FIFTY_APPS", totalApplications >= 50);
    }

    public void onStatusChanged(JobStatus newStatus) {
        addXp(XP_STATUS_UPDATE);
        if (newStatus == JobStatus.INTERVIEW_SCHEDULED) {
            addXp(XP_INTERVIEW);
            checkUnlock("FIRST_INTERVIEW", true);
        } else if (newStatus == JobStatus.OFFER_RECEIVED) {
            addXp(XP_OFFER);
            checkUnlock("FIRST_OFFER", true);
        }
    }

    public void onCoverLetterGenerated(int totalGenerated) {
        addXp(XP_COVER_LETTER);
        mDb.userStatsDao().incrementCoverLetters(mUserId)
                .subscribeOn(Schedulers.io()).subscribe(() -> {}, e -> {});
        checkUnlock("COVER_LETTER", totalGenerated >= 5);
    }

    public void onPrepSessionCompleted(int totalSessions) {
        addXp(XP_PREP_SESSION);
        mDb.userStatsDao().incrementPrepSessions(mUserId)
                .subscribeOn(Schedulers.io()).subscribe(() -> {}, e -> {});
        checkUnlock("PREP", totalSessions >= 3);
    }

    public void onOfferCompared() {
        checkUnlock("OFFER_COMPARE", true);
    }

    private void addXp(int xp) {
        mDb.userStatsDao().addXp(mUserId, xp)
                .subscribeOn(Schedulers.io()).subscribe(() -> {}, e -> {});
    }

    private void updateStreak() {
        mDb.userStatsDao().getStats(mUserId)
            .subscribeOn(Schedulers.io())
            .subscribe(stats -> {
                Date last = stats.getLastActivityDate();
                int newStreak = stats.getCurrentStreak();
                if (last == null) {
                    newStreak = 1;
                } else {
                    Calendar lastCal = Calendar.getInstance();
                    lastCal.setTime(last);
                    Calendar today = Calendar.getInstance();
                    long diffDays = (today.getTimeInMillis() - lastCal.getTimeInMillis())
                            / (1000 * 60 * 60 * 24);
                    if (diffDays == 1) {
                        newStreak = stats.getCurrentStreak() + 1;
                    } else if (diffDays > 1) {
                        newStreak = 1; // reset streak
                    }
                    // diffDays == 0 means same day, keep streak
                }
                mDb.userStatsDao().updateStreak(mUserId, newStreak, new Date())
                        .subscribeOn(Schedulers.io()).subscribe(() -> {}, e -> {});

                // Check streak achievements
                checkUnlock("STREAK_3", newStreak >= 3);
                checkUnlock("STREAK_7", newStreak >= 7);
            }, e -> {});
    }

    private void checkUnlock(String type, boolean condition) {
        if (!condition) return;
        mDb.achievementDao().unlock(mUserId, type, new Date())
                .subscribeOn(Schedulers.io()).subscribe(() -> {}, e -> {});
    }

    public Completable updateHealthScore(int totalApps, int weeklyApps,
                                          int followUpRate, int interviewConvRate) {
        // Health score formula: pace (40%) + diversity (20%) + follow-up (20%) + conversion (20%)
        int paceScore = Math.min(40, (weeklyApps * 8));
        int diversityScore = Math.min(20, totalApps > 0 ? 20 : 0);
        int followUpScore = (followUpRate * 20) / 100;
        int conversionScore = Math.min(20, interviewConvRate / 5);
        int health = paceScore + diversityScore + followUpScore + conversionScore;
        health = Math.max(0, Math.min(100, health));
        return mDb.userStatsDao().updateHealthScore(mUserId, health);
    }
}
