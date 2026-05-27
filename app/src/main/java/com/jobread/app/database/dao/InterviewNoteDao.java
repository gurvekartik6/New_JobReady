package com.jobread.app.database.dao;

import androidx.room.*;
import com.jobread.app.database.entities.InterviewNoteEntity;
import java.util.List;
import io.reactivex.rxjava3.core.*;

@Dao
public interface InterviewNoteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    Completable insert(InterviewNoteEntity note);

    @Update
    Completable update(InterviewNoteEntity note);

    @Delete
    Completable delete(InterviewNoteEntity note);

    @Query("SELECT * FROM interview_notes WHERE job_id = :jobId ORDER BY round_number ASC")
    Flowable<List<InterviewNoteEntity>> getNotesForJob(String jobId);

    @Query("SELECT * FROM interview_notes WHERE id = :id")
    Single<InterviewNoteEntity> getNoteById(String id);

    @Query("SELECT COUNT(*) FROM interview_notes WHERE job_id = :jobId")
    Single<Integer> getCountForJob(String jobId);

    @Query("DELETE FROM interview_notes WHERE job_id = :jobId")
    Completable deleteAllForJob(String jobId);
}
