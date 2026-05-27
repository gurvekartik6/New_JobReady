package com.jobread.app.database.entities;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.Date;

@Entity(tableName = "user_stats")
public class UserStatsEntity {
    @PrimaryKey @NonNull
    @ColumnInfo(name = "user_id")
    private String mUserId;

    @ColumnInfo(name = "total_xp")
    private int mTotalXp;

    @ColumnInfo(name = "current_streak")
    private int mCurrentStreak;

    @ColumnInfo(name = "longest_streak")
    private int mLongestStreak;

    @ColumnInfo(name = "last_activity_date")
    private Date mLastActivityDate;

    @ColumnInfo(name = "weekly_goal")
    private int mWeeklyGoal;

    @ColumnInfo(name = "cover_letters_generated")
    private int mCoverLettersGenerated;

    @ColumnInfo(name = "prep_sessions_completed")
    private int mPrepSessionsCompleted;

    @ColumnInfo(name = "health_score")
    private int mHealthScore;

    public static UserStatsEntity createDefault(String userId) {
        UserStatsEntity stats = new UserStatsEntity();
        stats.mUserId = userId;
        stats.mTotalXp = 0;
        stats.mCurrentStreak = 0;
        stats.mLongestStreak = 0;
        stats.mWeeklyGoal = 5;
        stats.mCoverLettersGenerated = 0;
        stats.mPrepSessionsCompleted = 0;
        stats.mHealthScore = 50;
        return stats;
    }

    public int getLevel() {
        if (mTotalXp < 100) return 1;
        if (mTotalXp < 300) return 2;
        if (mTotalXp < 600) return 3;
        if (mTotalXp < 1000) return 4;
        if (mTotalXp < 1500) return 5;
        if (mTotalXp < 2500) return 6;
        if (mTotalXp < 4000) return 7;
        if (mTotalXp < 6000) return 8;
        if (mTotalXp < 9000) return 9;
        return 10;
    }

    public String getLevelTitle() {
        switch (getLevel()) {
            case 1: return "Job Seeker";
            case 2: return "Applicant";
            case 3: return "Hustler";
            case 4: return "Pro Applicant";
            case 5: return "Interview Ready";
            case 6: return "Offer Magnet";
            case 7: return "Career Expert";
            case 8: return "Job Search Master";
            case 9: return "Elite Candidate";
            default: return "Legend";
        }
    }

    @NonNull public String getUserId() { return mUserId; }
    public void setUserId(@NonNull String userId) { mUserId = userId; }
    public int getTotalXp() { return mTotalXp; }
    public void setTotalXp(int totalXp) { mTotalXp = totalXp; }
    public void addXp(int xp) { mTotalXp += xp; }
    public int getCurrentStreak() { return mCurrentStreak; }
    public void setCurrentStreak(int streak) { mCurrentStreak = streak; }
    public int getLongestStreak() { return mLongestStreak; }
    public void setLongestStreak(int streak) { mLongestStreak = streak; }
    public Date getLastActivityDate() { return mLastActivityDate; }
    public void setLastActivityDate(Date date) { mLastActivityDate = date; }
    public int getWeeklyGoal() { return mWeeklyGoal; }
    public void setWeeklyGoal(int goal) { mWeeklyGoal = goal; }
    public int getCoverLettersGenerated() { return mCoverLettersGenerated; }
    public void setCoverLettersGenerated(int count) { mCoverLettersGenerated = count; }
    public int getPrepSessionsCompleted() { return mPrepSessionsCompleted; }
    public void setPrepSessionsCompleted(int count) { mPrepSessionsCompleted = count; }
    public int getHealthScore() { return mHealthScore; }
    public void setHealthScore(int score) { mHealthScore = score; }
}
