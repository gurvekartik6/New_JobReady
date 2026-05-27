package com.jobread.app.database.dao;

import androidx.room.*;
import com.jobread.app.database.entities.AchievementEntity;
import java.util.List;
import io.reactivex.rxjava3.core.*;

@Dao
public interface AchievementDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    Completable insert(AchievementEntity achievement);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    Completable insertAll(List<AchievementEntity> achievements);

    @Update
    Completable update(AchievementEntity achievement);

    @Query("SELECT * FROM achievements WHERE user_id = :userId ORDER BY is_unlocked DESC, xp_reward DESC")
    Flowable<List<AchievementEntity>> getAllAchievements(String userId);

    @Query("SELECT * FROM achievements WHERE user_id = :userId AND is_unlocked = 1")
    Single<List<AchievementEntity>> getUnlockedAchievements(String userId);

    @Query("SELECT * FROM achievements WHERE user_id = :userId AND achievement_type = :type")
    Single<AchievementEntity> getByType(String userId, String type);

    @Query("UPDATE achievements SET is_unlocked = 1, unlocked_at = :unlockedAt WHERE user_id = :userId AND achievement_type = :type AND is_unlocked = 0")
    Completable unlock(String userId, String type, java.util.Date unlockedAt);
}
