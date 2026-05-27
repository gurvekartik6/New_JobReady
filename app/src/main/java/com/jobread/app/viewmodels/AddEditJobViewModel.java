package com.jobread.app.viewmodels;

import androidx.lifecycle.*;
import com.jobread.app.database.entities.JobEntity;
import com.jobread.app.models.JobStatus;
import com.jobread.app.repositories.JobRepository;
import com.jobread.app.services.AiService;
import com.jobread.app.services.JobUrlParser;
import com.jobread.app.utils.DateUtils;
import com.jobread.app.utils.PreferenceManager;
import java.util.Date;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class AddEditJobViewModel extends ViewModel {
    private final JobRepository mRepo;
    private final PreferenceManager mPrefs;
    private final AiService mAiService;
    private final JobUrlParser mUrlParser;
    private final CompositeDisposable mDisposables = new CompositeDisposable();

    private final MutableLiveData<JobEntity> mJobLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> mSaveSuccess = new MutableLiveData<>();
    private final MutableLiveData<String> mErrorLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> mLoadingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> mCoverLetterLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> mCoverLetterLoading = new MutableLiveData<>(false);
    private final MutableLiveData<JobUrlParser.ParsedJob> mParsedJobLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> mUrlParsing = new MutableLiveData<>(false);

    public AddEditJobViewModel(JobRepository repo, PreferenceManager prefs,
                                AiService aiService, JobUrlParser urlParser) {
        mRepo = repo; mPrefs = prefs; mAiService = aiService; mUrlParser = urlParser;
    }

    public LiveData<JobEntity> getJob() { return mJobLiveData; }
    public LiveData<Boolean> getSaveSuccess() { return mSaveSuccess; }
    public LiveData<String> getError() { return mErrorLiveData; }
    public LiveData<Boolean> getLoading() { return mLoadingLiveData; }
    public LiveData<String> getCoverLetter() { return mCoverLetterLiveData; }
    public LiveData<Boolean> getCoverLetterLoading() { return mCoverLetterLoading; }
    public LiveData<JobUrlParser.ParsedJob> getParsedJob() { return mParsedJobLiveData; }
    public LiveData<Boolean> getUrlParsing() { return mUrlParsing; }

    public void loadJob(String jobId) {
        if (jobId == null) return;
        mLoadingLiveData.setValue(true);
        mDisposables.add(
            mRepo.getJobById(jobId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(job -> { mJobLiveData.setValue(job); mLoadingLiveData.setValue(false); },
                        e -> { mErrorLiveData.setValue(e.getMessage()); mLoadingLiveData.setValue(false); })
        );
    }

    public void parseUrl(String url) {
        if (url == null || url.isEmpty()) return;
        mUrlParsing.setValue(true);
        mDisposables.add(
            mUrlParser.parseUrl(url)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(parsed -> { mParsedJobLiveData.setValue(parsed); mUrlParsing.setValue(false); },
                        e -> { mErrorLiveData.setValue("Could not parse URL"); mUrlParsing.setValue(false); })
        );
    }

    public void generateCoverLetter(String company, String role, String description, String tone) {
        if (company.isEmpty() || role.isEmpty()) {
            mErrorLiveData.setValue("Enter company and role first");
            return;
        }
        mCoverLetterLoading.setValue(true);
        mDisposables.add(
            mAiService.generateCoverLetter(company, role, description, tone)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(letter -> { mCoverLetterLiveData.setValue(letter); mCoverLetterLoading.setValue(false); },
                        e -> { mErrorLiveData.setValue("Failed to generate cover letter"); mCoverLetterLoading.setValue(false); })
        );
    }

    public void saveJob(String jobId, String company, String role, Date dateApplied,
                        JobStatus status, String notes, String contactPerson, String contactPhone,
                        String contactEmail, String salaryRange, String location, boolean isRemote,
                        String jobSource, String jobUrl, String jobDescription, String domain,
                        String coverLetter) {
        String err = validate(company, role, dateApplied);
        if (err != null) { mErrorLiveData.setValue(err); return; }
        String userId = mPrefs.getUserId();
        if (userId == null) { mErrorLiveData.setValue("Not logged in"); return; }

        mLoadingLiveData.setValue(true);
        if (jobId == null) {
            JobEntity job = JobEntity.create(company, role, dateApplied, status, userId);
            applyFields(job, notes, contactPerson, contactPhone, contactEmail, salaryRange,
                    location, isRemote, jobSource, jobUrl, jobDescription, domain, coverLetter);
            mDisposables.add(mRepo.insertJob(job).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(() -> { mLoadingLiveData.setValue(false); mSaveSuccess.setValue(true); },
                        e -> { mLoadingLiveData.setValue(false); mErrorLiveData.setValue(e.getMessage()); }));
        } else {
            JobEntity existing = mJobLiveData.getValue();
            if (existing == null) { mErrorLiveData.setValue("Job not found"); return; }
            existing.setCompany(company); existing.setRole(role); existing.setDateApplied(dateApplied);
            existing.setStatus(status);
            applyFields(existing, notes, contactPerson, contactPhone, contactEmail, salaryRange,
                    location, isRemote, jobSource, jobUrl, jobDescription, domain, coverLetter);
            existing.setUpdatedAt(new Date());
            mDisposables.add(mRepo.updateJob(existing).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(() -> { mLoadingLiveData.setValue(false); mSaveSuccess.setValue(true); },
                        e -> { mLoadingLiveData.setValue(false); mErrorLiveData.setValue(e.getMessage()); }));
        }
    }

    private void applyFields(JobEntity j, String notes, String cp, String phone, String email,
                              String salary, String location, boolean remote, String source,
                              String url, String desc, String domain, String coverLetter) {
        j.setNotes(notes); j.setContactPerson(cp); j.setContactPhone(phone);
        j.setContactEmail(email); j.setSalaryRange(salary); j.setLocation(location);
        j.setRemote(remote); j.setJobSource(source); j.setJobUrl(url);
        j.setJobDescription(desc); j.setCompanyDomain(domain);
        if (coverLetter != null && !coverLetter.isEmpty()) {
            j.setCoverLetter(coverLetter); j.setCoverLetterGeneratedAt(new Date());
        }
    }

    private String validate(String company, String role, Date dateApplied) {
        if (company == null || company.trim().isEmpty()) return "Company name is required";
        if (role == null || role.trim().isEmpty()) return "Role is required";
        if (dateApplied != null && DateUtils.isInFuture(dateApplied)) return "Date applied cannot be in the future";
        return null;
    }

    @Override protected void onCleared() { super.onCleared(); mDisposables.clear(); }
}
