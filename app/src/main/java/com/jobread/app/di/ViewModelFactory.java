package com.jobread.app.di;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.jobread.app.repositories.*;
import com.jobread.app.services.AiService;
import com.jobread.app.services.JobUrlParser;
import com.jobread.app.utils.PreferenceManager;
import com.jobread.app.viewmodels.*;
import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class ViewModelFactory implements ViewModelProvider.Factory {
    private final JobRepository mJobRepository;
    private final InterviewNoteRepository mNoteRepository;
    private final OfferRepository mOfferRepository;
    private final GamificationRepository mGamRepository;
    private final PreferenceManager mPrefs;
    private final AiService mAiService;
    private final JobUrlParser mUrlParser;

    @Inject
    public ViewModelFactory(JobRepository jobRepo, InterviewNoteRepository noteRepo,
                             OfferRepository offerRepo, GamificationRepository gamRepo,
                             PreferenceManager prefs, AiService aiService, JobUrlParser urlParser) {
        mJobRepository = jobRepo;
        mNoteRepository = noteRepo;
        mOfferRepository = offerRepo;
        mGamRepository = gamRepo;
        mPrefs = prefs;
        mAiService = aiService;
        mUrlParser = urlParser;
    }

    @NonNull @Override @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(DashboardViewModel.class))
            return (T) new DashboardViewModel(mJobRepository, mGamRepository, mPrefs);
        if (modelClass.isAssignableFrom(JobListViewModel.class))
            return (T) new JobListViewModel(mJobRepository, mPrefs);
        if (modelClass.isAssignableFrom(AddEditJobViewModel.class))
            return (T) new AddEditJobViewModel(mJobRepository, mPrefs, mAiService, mUrlParser);
        if (modelClass.isAssignableFrom(JobDetailViewModel.class))
            return (T) new JobDetailViewModel(mJobRepository, mNoteRepository, mPrefs);
        if (modelClass.isAssignableFrom(AuthViewModel.class))
            return (T) new AuthViewModel();
        if (modelClass.isAssignableFrom(KanbanViewModel.class))
            return (T) new KanbanViewModel(mJobRepository, mPrefs);
        if (modelClass.isAssignableFrom(AnalyticsViewModel.class))
            return (T) new AnalyticsViewModel(mJobRepository, mPrefs);
        if (modelClass.isAssignableFrom(InterviewPrepViewModel.class))
            return (T) new InterviewPrepViewModel(mNoteRepository, mAiService, mGamRepository, mPrefs);
        if (modelClass.isAssignableFrom(OfferCompareViewModel.class))
            return (T) new OfferCompareViewModel(mOfferRepository, mPrefs);
        if (modelClass.isAssignableFrom(GamificationViewModel.class))
            return (T) new GamificationViewModel(mGamRepository, mPrefs);
        throw new IllegalArgumentException("Unknown ViewModel: " + modelClass.getName());
    }
}
