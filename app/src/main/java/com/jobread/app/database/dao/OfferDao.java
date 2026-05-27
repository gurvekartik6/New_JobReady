package com.jobread.app.database.dao;

import androidx.room.*;
import com.jobread.app.database.entities.OfferEntity;
import java.util.List;
import io.reactivex.rxjava3.core.*;

@Dao
public interface OfferDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    Completable insert(OfferEntity offer);

    @Update
    Completable update(OfferEntity offer);

    @Delete
    Completable delete(OfferEntity offer);

    @Query("SELECT * FROM offers WHERE user_id = :userId ORDER BY created_at DESC")
    Flowable<List<OfferEntity>> getAllOffers(String userId);

    @Query("SELECT * FROM offers WHERE id = :id")
    Single<OfferEntity> getOfferById(String id);

    @Query("SELECT * FROM offers WHERE job_id = :jobId")
    Single<OfferEntity> getOfferForJob(String jobId);

    @Query("SELECT COUNT(*) FROM offers WHERE user_id = :userId")
    Single<Integer> getOfferCount(String userId);
}
