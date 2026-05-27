package com.jobread.app.viewmodels;

import androidx.lifecycle.*;
import com.jobread.app.database.entities.JobEntity;
import com.jobread.app.models.JobStatus;
import com.jobread.app.repositories.JobRepository;
import com.jobread.app.utils.PreferenceManager;
import java.util.*;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class KanbanViewModel extends ViewModel {
    private final JobRepository mRepo;
    private final PreferenceManager mPrefs;
    private final CompositeDisposable mDisposables = new CompositeDisposable();

    private final MutableLiveData<Map<JobStatus, List<JobEntity>>> mColumnsLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> mErrorLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> mSuccessLiveData = new MutableLiveData<>();

    public KanbanViewModel(JobRepository repo, PreferenceManager prefs) {
        mRepo = repo; mPrefs = prefs;
    }

    public LiveData<Map<JobStatus, List<JobEntity>>> getColumns() { return mColumnsLiveData; }
    public LiveData<String> getError() { return mErrorLiveData; }
    public LiveData<String> getSuccess() { return mSuccessLiveData; }

    public void loadBoard() {
        String userId = mPrefs.getUserId();
        if (userId == null) return;
        mDisposables.add(
            mRepo.getActiveJobs(userId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(jobs -> {
                    Map<JobStatus, List<JobEntity>> columns = new LinkedHashMap<>();
                    for (JobStatus s : JobStatus.values()) columns.put(s, new ArrayList<>());
                    for (JobEntity job : jobs) {
                        JobStatus status = job.getStatus() != null ? job.getStatus() : JobStatus.APPLIED;
                        columns.get(status).add(job);
                    }
                    mColumnsLiveData.setValue(columns);
                }, e -> mErrorLiveData.setValue(e.getMessage()))
        );
    }

    public void moveJob(JobEntity job, JobStatus newStatus) {
        mDisposables.add(
            mRepo.updateStatus(job.getId(), newStatus)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    () -> mSuccessLiveData.setValue("Moved to " + newStatus.getDisplayName()),
                    e -> mErrorLiveData.setValue(e.getMessage())
                )
        );
    }

    @Override protected void onCleared() { super.onCleared(); mDisposables.clear(); }
}
