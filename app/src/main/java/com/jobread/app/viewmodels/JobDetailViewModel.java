package com.jobread.app.viewmodels;

import androidx.lifecycle.*;
import com.jobread.app.database.entities.JobEntity;
import com.jobread.app.models.JobStatus;
import com.jobread.app.repositories.InterviewNoteRepository;
import com.jobread.app.repositories.JobRepository;
import com.jobread.app.utils.PreferenceManager;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class JobDetailViewModel extends ViewModel {
    private final JobRepository mJobRepo;
    private final InterviewNoteRepository mNoteRepo;
    private final PreferenceManager mPrefs;
    private final CompositeDisposable mDisposables = new CompositeDisposable();

    private final MutableLiveData<JobEntity> mJobLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> mErrorLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> mDeleteSuccess = new MutableLiveData<>();
    private final MutableLiveData<String> mStatusUpdateMessage = new MutableLiveData<>();

    public JobDetailViewModel(JobRepository jobRepo, InterviewNoteRepository noteRepo, PreferenceManager prefs) {
        mJobRepo = jobRepo; mNoteRepo = noteRepo; mPrefs = prefs;
    }

    public LiveData<JobEntity> getJob() { return mJobLiveData; }
    public LiveData<String> getError() { return mErrorLiveData; }
    public LiveData<Boolean> getDeleteSuccess() { return mDeleteSuccess; }
    public LiveData<String> getStatusUpdateMessage() { return mStatusUpdateMessage; }

    public void loadJob(String jobId) {
        mDisposables.add(
            mJobRepo.getJobById(jobId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(mJobLiveData::setValue, e -> mErrorLiveData.setValue(e.getMessage()))
        );
    }

    public void updateStatus(String jobId, JobStatus status) {
        mDisposables.add(
            mJobRepo.updateStatus(jobId, status)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(() -> {
                    mStatusUpdateMessage.setValue("Status updated to " + status.getDisplayName());
                    loadJob(jobId);
                }, e -> mErrorLiveData.setValue(e.getMessage()))
        );
    }

    public void deleteJob(JobEntity job) {
        mDisposables.add(
            mJobRepo.deleteJob(job)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(() -> mDeleteSuccess.setValue(true),
                        e -> mErrorLiveData.setValue(e.getMessage()))
        );
    }

    @Override protected void onCleared() { super.onCleared(); mDisposables.clear(); }
}
