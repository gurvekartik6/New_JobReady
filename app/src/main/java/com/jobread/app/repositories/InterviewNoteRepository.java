package com.jobread.app.repositories;

import com.jobread.app.database.dao.InterviewNoteDao;
import com.jobread.app.database.entities.InterviewNoteEntity;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import io.reactivex.rxjava3.core.*;

@Singleton
public class InterviewNoteRepository {
    private final InterviewNoteDao mDao;

    @Inject
    public InterviewNoteRepository(InterviewNoteDao dao) { this.mDao = dao; }

    public Completable insert(InterviewNoteEntity note) { return mDao.insert(note); }
    public Completable update(InterviewNoteEntity note) { return mDao.update(note); }
    public Completable delete(InterviewNoteEntity note) { return mDao.delete(note); }
    public Flowable<List<InterviewNoteEntity>> getNotesForJob(String jobId) { return mDao.getNotesForJob(jobId); }
    public Single<InterviewNoteEntity> getNoteById(String id) { return mDao.getNoteById(id); }
    public Single<Integer> getCountForJob(String jobId) { return mDao.getCountForJob(jobId); }
}
