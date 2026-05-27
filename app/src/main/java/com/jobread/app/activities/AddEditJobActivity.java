package com.jobread.app.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.*;
import android.widget.ArrayAdapter;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.snackbar.Snackbar;
import com.jobread.app.*;
import com.jobread.app.databinding.ActivityAddEditJobBinding;
import com.jobread.app.di.ViewModelFactory;
import com.jobread.app.models.JobStatus;
import com.jobread.app.utils.DateUtils;
import com.jobread.app.viewmodels.AddEditJobViewModel;
import java.util.Calendar;
import java.util.Date;
import javax.inject.Inject;

public class AddEditJobActivity extends AppCompatActivity {

    public static final String EXTRA_JOB_ID = "extra_job_id";
    private static final String[] SOURCES = {"Direct", "LinkedIn", "Indeed", "Referral", "Glassdoor", "Company Website", "Recruiter", "Other"};
    private static final String[] TONES = {"Formal", "Conversational", "Bold"};
    private static final String[] STATUS_NAMES;

    static {
        JobStatus[] statuses = JobStatus.values();
        STATUS_NAMES = new String[statuses.length];
        for (int i = 0; i < statuses.length; i++) STATUS_NAMES[i] = statuses[i].getDisplayName();
    }

    private ActivityAddEditJobBinding mBinding;
    private AddEditJobViewModel mViewModel;
    private Date mSelectedDate = new Date();
    private String mJobId;

    @Inject ViewModelFactory mViewModelFactory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ((JobReadApplication) getApplication()).getAppComponent().inject(this);
        mBinding = ActivityAddEditJobBinding.inflate(getLayoutInflater());
        setContentView(mBinding.getRoot());

        mJobId = getIntent().getStringExtra(EXTRA_JOB_ID);
        boolean isEditing = mJobId != null;

        setSupportActionBar(mBinding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(isEditing ? "Edit Job" : "Add Job");
        }

        mViewModel = new ViewModelProvider(this, mViewModelFactory).get(AddEditJobViewModel.class);

        setupSpinners();
        setupDatePicker();
        setupObservers();
        setupClickListeners();

        if (isEditing) mViewModel.loadJob(mJobId);
    }

    private void setupSpinners() {
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, STATUS_NAMES);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mBinding.spinnerStatus.setAdapter(statusAdapter);

        ArrayAdapter<String> sourceAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, SOURCES);
        sourceAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mBinding.spinnerSource.setAdapter(sourceAdapter);

        ArrayAdapter<String> toneAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, TONES);
        toneAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mBinding.spinnerTone.setAdapter(toneAdapter);
    }

    private void setupDatePicker() {
        mBinding.etDateApplied.setText(DateUtils.formatDisplay(mSelectedDate));
        mBinding.etDateApplied.setOnClickListener(v -> showDatePicker());
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        if (mSelectedDate != null) cal.setTime(mSelectedDate);
        new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar sel = Calendar.getInstance();
            sel.set(year, month, day);
            mSelectedDate = sel.getTime();
            mBinding.etDateApplied.setText(DateUtils.formatDisplay(mSelectedDate));
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
        {{ getDatePicker().setMaxDate(System.currentTimeMillis()); }}.show();
    }

    private void setupObservers() {
        mViewModel.getJob().observe(this, job -> {
            if (job == null) return;
            mBinding.etCompany.setText(job.getCompany());
            mBinding.etRole.setText(job.getRole());
            mBinding.etNotes.setText(job.getNotes());
            mBinding.etContactPerson.setText(job.getContactPerson());
            mBinding.etContactPhone.setText(job.getContactPhone());
            mBinding.etContactEmail.setText(job.getContactEmail());
            mBinding.etSalaryRange.setText(job.getSalaryRange());
            if (job.getLocation() != null) mBinding.etLocation.setText(job.getLocation());
            mBinding.switchRemote.setChecked(job.isRemote());
            if (job.getJobUrl() != null) mBinding.etJobUrl.setText(job.getJobUrl());
            if (job.getJobDescription() != null) mBinding.etJobDescription.setText(job.getJobDescription());
            if (job.getCoverLetter() != null && !job.getCoverLetter().isEmpty()) {
                mBinding.etCoverLetter.setText(job.getCoverLetter());
                mBinding.tilCoverLetter.setVisibility(View.VISIBLE);
            }
            if (job.getDateApplied() != null) {
                mSelectedDate = job.getDateApplied();
                mBinding.etDateApplied.setText(DateUtils.formatDisplay(mSelectedDate));
            }
            if (job.getStatus() != null) {
                for (int i = 0; i < JobStatus.values().length; i++) {
                    if (JobStatus.values()[i] == job.getStatus()) { mBinding.spinnerStatus.setSelection(i); break; }
                }
            }
            if (job.getJobSource() != null) {
                for (int i = 0; i < SOURCES.length; i++) {
                    if (SOURCES[i].equals(job.getJobSource())) { mBinding.spinnerSource.setSelection(i); break; }
                }
            }
        });

        mViewModel.getSaveSuccess().observe(this, ok -> { if (Boolean.TRUE.equals(ok)) { setResult(RESULT_OK); finish(); } });

        mViewModel.getError().observe(this, err -> {
            if (err == null) return;
            Snackbar.make(mBinding.getRoot(), err, Snackbar.LENGTH_LONG).show();
            if (err.contains("Company")) mBinding.tilCompany.setError(err);
            else if (err.contains("Role")) mBinding.tilRole.setError(err);
            else if (err.contains("future")) mBinding.tilDateApplied.setError(err);
        });

        mViewModel.getLoading().observe(this, loading -> {
            mBinding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            mBinding.btnSave.setEnabled(!loading);
        });

        mViewModel.getCoverLetter().observe(this, letter -> {
            if (letter == null) return;
            mBinding.etCoverLetter.setText(letter);
            mBinding.tilCoverLetter.setVisibility(View.VISIBLE);
            Snackbar.make(mBinding.getRoot(), "Cover letter generated! ✍️", Snackbar.LENGTH_SHORT).show();
        });

        mViewModel.getCoverLetterLoading().observe(this, loading -> {
            mBinding.progressCoverLetter.setVisibility(loading ? View.VISIBLE : View.GONE);
            mBinding.btnGenerateCoverLetter.setEnabled(!loading);
            mBinding.btnGenerateCoverLetter.setText(loading ? "Generating..." : "✨ Generate Cover Letter");
        });

        mViewModel.getParsedJob().observe(this, parsed -> {
            if (parsed == null) return;
            if (parsed.company != null && !parsed.company.isEmpty() && mBinding.etCompany.getText().toString().isEmpty())
                mBinding.etCompany.setText(parsed.company);
            if (parsed.role != null && !parsed.role.isEmpty() && mBinding.etRole.getText().toString().isEmpty())
                mBinding.etRole.setText(parsed.role);
            if (parsed.location != null && !parsed.location.isEmpty())
                mBinding.etLocation.setText(parsed.location);
            if (parsed.description != null && !parsed.description.isEmpty())
                mBinding.etJobDescription.setText(parsed.description);
            if (parsed.isRemote) mBinding.switchRemote.setChecked(true);
            Snackbar.make(mBinding.getRoot(), "Job details filled from URL!", Snackbar.LENGTH_SHORT).show();
        });

        mViewModel.getUrlParsing().observe(this, parsing ->
            mBinding.progressUrl.setVisibility(parsing ? View.VISIBLE : View.GONE));
    }

    private void setupClickListeners() {
        mBinding.btnParseUrl.setOnClickListener(v -> {
            String url = getText(mBinding.etJobUrl);
            if (!url.isEmpty()) mViewModel.parseUrl(url);
        });

        mBinding.btnGenerateCoverLetter.setOnClickListener(v -> {
            mBinding.tilCompany.setError(null);
            mBinding.tilRole.setError(null);
            mViewModel.generateCoverLetter(
                getText(mBinding.etCompany), getText(mBinding.etRole),
                getText(mBinding.etJobDescription),
                TONES[mBinding.spinnerTone.getSelectedItemPosition()]);
        });

        mBinding.btnSave.setOnClickListener(v -> {
            mBinding.tilCompany.setError(null);
            mBinding.tilRole.setError(null);
            mBinding.tilDateApplied.setError(null);
            JobStatus status = JobStatus.values()[mBinding.spinnerStatus.getSelectedItemPosition()];
            String source = SOURCES[mBinding.spinnerSource.getSelectedItemPosition()];
            mViewModel.saveJob(mJobId,
                getText(mBinding.etCompany), getText(mBinding.etRole),
                mSelectedDate, status, getText(mBinding.etNotes),
                getText(mBinding.etContactPerson), getText(mBinding.etContactPhone),
                getText(mBinding.etContactEmail), getText(mBinding.etSalaryRange),
                getText(mBinding.etLocation), mBinding.switchRemote.isChecked(),
                source, getText(mBinding.etJobUrl), getText(mBinding.etJobDescription),
                null, getText(mBinding.etCoverLetter));
        });
    }

    private String getText(com.google.android.material.textfield.TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    @Override public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
