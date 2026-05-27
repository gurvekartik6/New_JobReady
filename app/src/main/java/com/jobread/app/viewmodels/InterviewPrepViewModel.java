package com.jobread.app.viewmodels;

import androidx.lifecycle.*;
import com.jobread.app.database.entities.InterviewNoteEntity;
import com.jobread.app.repositories.GamificationRepository;
import com.jobread.app.repositories.InterviewNoteRepository;
import com.jobread.app.services.AiService;
import com.jobread.app.utils.PreferenceManager;
import java.util.List;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class InterviewPrepViewModel extends ViewModel {
    private final InterviewNoteRepository mNoteRepo;
    private final AiService mAiService;
    private final GamificationRepository mGamRepo;
    private final PreferenceManager mPrefs;
    private final CompositeDisposable mDisposables = new CompositeDisposable();

    private final MutableLiveData<List<InterviewNoteEntity>> mNotesLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> mGeneratedQuestionsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> mLoadingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> mErrorLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> mSaveSuccessLiveData = new MutableLiveData<>();

    public InterviewPrepViewModel(InterviewNoteRepository noteRepo, AiService aiService,
                                   GamificationRepository gamRepo, PreferenceManager prefs) {
        mNoteRepo = noteRepo; mAiService = aiService; mGamRepo = gamRepo; mPrefs = prefs;
    }

    public LiveData<List<InterviewNoteEntity>> getNotes() { return mNotesLiveData; }
    public LiveData<String> getGeneratedQuestions() { return mGeneratedQuestionsLiveData; }
    public LiveData<Boolean> getLoading() { return mLoadingLiveData; }
    public LiveData<String> getError() { return mErrorLiveData; }
    public LiveData<Boolean> getSaveSuccess() { return mSaveSuccessLiveData; }

    public void loadNotesForJob(String jobId) {
        mDisposables.add(
            mNoteRepo.getNotesForJob(jobId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(mNotesLiveData::setValue, e -> mErrorLiveData.setValue(e.getMessage()))
        );
    }

    public void generateInterviewQuestions(String company, String role, String description) {
        mLoadingLiveData.setValue(true);
        mDisposables.add(
            mAiService.generateInterviewQuestions(company, role, description)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(questions -> {
                    mGeneratedQuestionsLiveData.setValue(questions);
                    mLoadingLiveData.setValue(false);
                    // Award XP for prep session
                    String userId = mPrefs.getUserId();
                    if (userId != null) {
                        mGamRepo.incrementPrepSessions(userId)
                                .subscribeOn(Schedulers.io()).subscribe(() -> {}, e -> {});
                        mGamRepo.addXp(userId, 30)
                                .subscribeOn(Schedulers.io()).subscribe(() -> {}, e -> {});
                    }
                }, e -> {
                    mErrorLiveData.setValue("Failed to generate questions");
                    mLoadingLiveData.setValue(false);
                })
        );
    }

    public void saveNote(InterviewNoteEntity note) {
        mDisposables.add(
            mNoteRepo.insert(note)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(() -> mSaveSuccessLiveData.setValue(true),
                        e -> mErrorLiveData.setValue(e.getMessage()))
        );
    }

    public void updateNote(InterviewNoteEntity note) {
        mDisposables.add(
            mNoteRepo.update(note)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(() -> mSaveSuccessLiveData.setValue(true),
                        e -> mErrorLiveData.setValue(e.getMessage()))
        );
    }

    public void deleteNote(InterviewNoteEntity note) {
        mDisposables.add(
            mNoteRepo.delete(note)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(() -> {}, e -> mErrorLiveData.setValue(e.getMessage()))
        );
    }

    @Override protected void onCleared() { super.onCleared(); mDisposables.clear(); }
}
