package com.jobread.app.database.entities;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.Date;

@Entity(tableName = "achievements")
public class AchievementEntity {
    @PrimaryKey @NonNull
    @ColumnInfo(name = "id")
    private String mId;

    @ColumnInfo(name = "user_id")
    private String mUserId;

    @ColumnInfo(name = "title")
    private String mTitle;

    @ColumnInfo(name = "description")
    private String mDescription;

    @ColumnInfo(name = "icon_emoji")
    private String mIconEmoji;

    @ColumnInfo(name = "xp_reward")
    private int mXpReward;

    @ColumnInfo(name = "is_unlocked")
    private boolean mUnlocked;

    @ColumnInfo(name = "unlocked_at")
    private Date mUnlockedAt;

    @ColumnInfo(name = "achievement_type")
    private String mAchievementType;  // FIRST_APP, STREAK_5, INTERVIEW_ACE, etc.

    public AchievementEntity() {}

    // Static factories for all achievement types
    public static AchievementEntity firstApplication(String userId) {
        return build("ACH_FIRST_APP", userId, "First Step! 🎯",
            "Submitted your first job application", "🎯", 50, "FIRST_APP");
    }
    public static AchievementEntity streak3(String userId) {
        return build("ACH_STREAK_3", userId, "On a Roll! 🔥",
            "Applied 3 days in a row", "🔥", 75, "STREAK_3");
    }
    public static AchievementEntity streak7(String userId) {
        return build("ACH_STREAK_7", userId, "Week Warrior! ⚡",
            "Applied every day for 7 days", "⚡", 150, "STREAK_7");
    }
    public static AchievementEntity tenApplications(String userId) {
        return build("ACH_TEN_APPS", userId, "Hustler! 💪",
            "Submitted 10 applications", "💪", 100, "TEN_APPS");
    }
    public static AchievementEntity firstInterview(String userId) {
        return build("ACH_FIRST_INTERVIEW", userId, "Interview Ace! 🎤",
            "Landed your first interview", "🎤", 200, "FIRST_INTERVIEW");
    }
    public static AchievementEntity firstOffer(String userId) {
        return build("ACH_FIRST_OFFER", userId, "Offer Received! 🎉",
            "Got your first job offer!", "🎉", 500, "FIRST_OFFER");
    }
    public static AchievementEntity fiftyApplications(String userId) {
        return build("ACH_FIFTY_APPS", userId, "Legend! 🏆",
            "Submitted 50 applications", "🏆", 300, "FIFTY_APPS");
    }
    public static AchievementEntity coverLetterWriter(String userId) {
        return build("ACH_COVER_LETTER", userId, "Wordsmith! ✍️",
            "Generated 5 AI cover letters", "✍️", 100, "COVER_LETTER");
    }
    public static AchievementEntity interviewPrepper(String userId) {
        return build("ACH_PREP", userId, "Prepared! 📚",
            "Completed 3 interview prep sessions", "📚", 150, "PREP");
    }
    public static AchievementEntity offerComparer(String userId) {
        return build("ACH_OFFER_COMPARE", userId, "Smart Negotiator! 🧮",
            "Used offer comparison tool", "🧮", 100, "OFFER_COMPARE");
    }

    private static AchievementEntity build(String id, String userId, String title,
            String desc, String emoji, int xp, String type) {
        AchievementEntity a = new AchievementEntity();
        a.mId = id;
        a.mUserId = userId;
        a.mTitle = title;
        a.mDescription = desc;
        a.mIconEmoji = emoji;
        a.mXpReward = xp;
        a.mUnlocked = false;
        a.mAchievementType = type;
        return a;
    }

    @NonNull public String getId() { return mId; }
    public void setId(@NonNull String id) { mId = id; }
    public String getUserId() { return mUserId; }
    public void setUserId(String userId) { mUserId = userId; }
    public String getTitle() { return mTitle; }
    public void setTitle(String title) { mTitle = title; }
    public String getDescription() { return mDescription; }
    public void setDescription(String description) { mDescription = description; }
    public String getIconEmoji() { return mIconEmoji; }
    public void setIconEmoji(String emoji) { mIconEmoji = emoji; }
    public int getXpReward() { return mXpReward; }
    public void setXpReward(int xp) { mXpReward = xp; }
    public boolean isUnlocked() { return mUnlocked; }
    public void setUnlocked(boolean unlocked) { mUnlocked = unlocked; }
    public Date getUnlockedAt() { return mUnlockedAt; }
    public void setUnlockedAt(Date date) { mUnlockedAt = date; }
    public String getAchievementType() { return mAchievementType; }
    public void setAchievementType(String type) { mAchievementType = type; }
}
