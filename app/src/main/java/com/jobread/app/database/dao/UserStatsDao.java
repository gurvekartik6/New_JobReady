package com.jobread.app.database.dao;

import androidx.room.*;
import com.jobread.app.database.entities.UserStatsEntity;
import io.reactivex.rxjava3.core.*;

@Dao
public interface UserStatsDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    Completable insert(UserStatsEntity stats);

    @Update
    Completable update(UserStatsEntity stats);

    @Query("SELECT * FROM user_stats WHERE user_id = :userId")
    Single<UserStatsEntity> getStats(String userId);

    @Query("UPDATE user_stats SET total_xp = total_xp + :xp WHERE user_id = :userId")
    Completable addXp(String userId, int xp);

    @Query("UPDATE user_stats SET current_streak = :streak, longest_streak = MAX(longest_streak, :streak), last_activity_date = :date WHERE user_id = :userId")
    Completable updateStreak(String userId, int streak, java.util.Date date);

    @Query("UPDATE user_stats SET health_score = :score WHERE user_id = :userId")
    Completable updateHealthScore(String userId, int score);

    @Query("UPDATE user_stats SET cover_letters_generated = cover_letters_generated + 1 WHERE user_id = :userId")
    Completable incrementCoverLetters(String userId);

    @Query("UPDATE user_stats SET prep_sessions_completed = prep_sessions_completed + 1 WHERE user_id = :userId")
    Completable incrementPrepSessions(String userId);
}
