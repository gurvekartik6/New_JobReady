package com.jobread.app.activities;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.view.*;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.*;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.jobread.app.*;
import com.jobread.app.database.entities.InterviewNoteEntity;
import com.jobread.app.database.entities.JobEntity;
import com.jobread.app.databinding.ActivityInterviewPrepBinding;
import com.jobread.app.di.ViewModelFactory;
import com.jobread.app.viewmodels.InterviewPrepViewModel;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.inject.Inject;

public class InterviewPrepActivity extends AppCompatActivity {

    public static final String EXTRA_JOB_ID = "extra_job_id";
    public static final String EXTRA_COMPANY = "extra_company";
    public static final String EXTRA_ROLE = "extra_role";
    public static final String EXTRA_DESCRIPTION = "extra_description";

    private static final int PERMISSION_RECORD_AUDIO = 2001;

    private ActivityInterviewPrepBinding mBinding;
    private InterviewPrepViewModel mViewModel;
    private String mJobId, mCompany, mRole, mDescription;
    private MediaRecorder mRecorder;
    private boolean mIsRecording = false;
    private String mCurrentRecordingPath;

    @Inject ViewModelFactory mViewModelFactory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ((JobReadApplication) getApplication()).getAppComponent().inject(this);
        mBinding = ActivityInterviewPrepBinding.inflate(getLayoutInflater());
        setContentView(mBinding.getRoot());

        mJobId = getIntent().getStringExtra(EXTRA_JOB_ID);
        mCompany = getIntent().getStringExtra(EXTRA_COMPANY);
        mRole = getIntent().getStringExtra(EXTRA_ROLE);
        mDescription = getIntent().getStringExtra(EXTRA_DESCRIPTION);
        if (mDescription == null) mDescription = "";

        setSupportActionBar(mBinding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Interview Prep");
        }

        mBinding.tvJobTitle.setText(mRole + " @ " + mCompany);

        mViewModel = new ViewModelProvider(this, mViewModelFactory).get(InterviewPrepViewModel.class);
        setupObservers();
        setupClickListeners();
        setupNotesRecycler();

        if (mJobId != null) mViewModel.loadNotesForJob(mJobId);
    }

    private void setupObservers() {
        mViewModel.getGeneratedQuestions().observe(this, questions -> {
            if (questions == null) return;
            mBinding.cardQuestions.setVisibility(View.VISIBLE);
            mBinding.tvGeneratedQuestions.setText(questions);
        });

        mViewModel.getLoading().observe(this, loading -> {
            mBinding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            mBinding.btnGenerateQuestions.setEnabled(!loading);
            mBinding.btnGenerateQuestions.setText(loading ? "Generating..." : "Generate AI Questions");
        });

        mViewModel.getError().observe(this, err -> {
            if (err != null) Snackbar.make(mBinding.getRoot(), err, Snackbar.LENGTH_LONG).show();
        });

        mViewModel.getSaveSuccess().observe(this, ok -> {
            if (Boolean.TRUE.equals(ok)) {
                Snackbar.make(mBinding.getRoot(), "Note saved!", Snackbar.LENGTH_SHORT).show();
                clearNoteForm();
            }
        });

        mViewModel.getNotes().observe(this, notes -> updateNotesList(notes));
    }

    private void setupClickListeners() {
        mBinding.btnGenerateQuestions.setOnClickListener(v ->
            mViewModel.generateInterviewQuestions(mCompany, mRole, mDescription));

        mBinding.btnAddNote.setOnClickListener(v -> showAddNoteDialog());

        mBinding.btnRecordToggle.setOnClickListener(v -> {
            if (mIsRecording) stopRecording();
            else startRecording();
        });
    }

    private void setupNotesRecycler() {
        mBinding.rvNotes.setLayoutManager(new LinearLayoutManager(this));
    }

    private void showAddNoteDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_interview_note, null);
        android.widget.EditText etRound = dialogView.findViewById(R.id.et_round_name);
        android.widget.EditText etInterviewer = dialogView.findViewById(R.id.et_interviewer_name);
        android.widget.EditText etNotes = dialogView.findViewById(R.id.et_notes);
        android.widget.EditText etQuestions = dialogView.findViewById(R.id.et_questions);
        android.widget.RatingBar ratingBar = dialogView.findViewById(R.id.rating_bar);

        new MaterialAlertDialogBuilder(this)
            .setTitle("Add Interview Note")
            .setView(dialogView)
            .setPositiveButton("Save", (d, w) -> {
                if (etRound.getText().toString().trim().isEmpty()) {
                    Toast.makeText(this, "Round name required", Toast.LENGTH_SHORT).show();
                    return;
                }
                InterviewNoteEntity note = InterviewNoteEntity.create(
                    mJobId, etRound.getText().toString().trim(), 1);
                note.setInterviewerName(etInterviewer.getText().toString());
                note.setNotes(etNotes.getText().toString());
                note.setQuestionsAsked(etQuestions.getText().toString());
                note.setRating((int) ratingBar.getRating());
                note.setInterviewDate(new java.util.Date());
                if (mCurrentRecordingPath != null) note.setAudioPath(mCurrentRecordingPath);
                mViewModel.saveNote(note);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void updateNotesList(List<InterviewNoteEntity> notes) {
        if (notes == null || notes.isEmpty()) {
            mBinding.tvNoNotes.setVisibility(View.VISIBLE);
            mBinding.rvNotes.setVisibility(View.GONE);
            return;
        }
        mBinding.tvNoNotes.setVisibility(View.GONE);
        mBinding.rvNotes.setVisibility(View.VISIBLE);

        // Simple text adapter
        com.jobread.app.adapters.InterviewNoteAdapter adapter =
            new com.jobread.app.adapters.InterviewNoteAdapter(notes, note -> {
                new MaterialAlertDialogBuilder(this)
                    .setTitle("Delete Note")
                    .setMessage("Delete this interview note?")
                    .setPositiveButton("Delete", (d, w) -> mViewModel.deleteNote(note))
                    .setNegativeButton("Cancel", null)
                    .show();
            });
        mBinding.rvNotes.setAdapter(adapter);
    }

    private void startRecording() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.RECORD_AUDIO}, PERMISSION_RECORD_AUDIO);
            return;
        }
        try {
            File recordFile = new File(getCacheDir(), "interview_" + System.currentTimeMillis() + ".m4a");
            mCurrentRecordingPath = recordFile.getAbsolutePath();
            mRecorder = new MediaRecorder();
            mRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            mRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            mRecorder.setOutputFile(mCurrentRecordingPath);
            mRecorder.prepare();
            mRecorder.start();
            mIsRecording = true;
            mBinding.btnRecordToggle.setText("⏹ Stop Recording");
            mBinding.btnRecordToggle.setBackgroundColor(0xFFF44336);
            mBinding.tvRecordingStatus.setVisibility(View.VISIBLE);
            mBinding.tvRecordingStatus.setText("🔴 Recording...");
        } catch (IOException e) {
            Snackbar.make(mBinding.getRoot(), "Could not start recording", Snackbar.LENGTH_SHORT).show();
        }
    }

    private void stopRecording() {
        if (mRecorder != null) {
            try { mRecorder.stop(); } catch (Exception ignored) {}
            mRecorder.release();
            mRecorder = null;
        }
        mIsRecording = false;
        mBinding.btnRecordToggle.setText("🎙 Record Interview");
        mBinding.btnRecordToggle.setBackgroundColor(0xFF6200EE);
        mBinding.tvRecordingStatus.setText("Recording saved");
    }

    private void clearNoteForm() { mCurrentRecordingPath = null; }

    @Override
    public void onRequestPermissionsResult(int code, @androidx.annotation.NonNull String[] perms, @androidx.annotation.NonNull int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code == PERMISSION_RECORD_AUDIO && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED)
            startRecording();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mRecorder != null) { try { mRecorder.release(); } catch (Exception ignored) {} }
    }

    @Override public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
