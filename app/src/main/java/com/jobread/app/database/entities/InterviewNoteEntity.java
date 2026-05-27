package com.jobread.app.database.entities;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import java.util.Date;
import java.util.UUID;

@Entity(
    tableName = "interview_notes",
    foreignKeys = @ForeignKey(
        entity = JobEntity.class,
        parentColumns = "id",
        childColumns = "job_id",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("job_id")}
)
public class InterviewNoteEntity {
    @PrimaryKey @NonNull
    @ColumnInfo(name = "id")
    private String mId;

    @ColumnInfo(name = "job_id")
    private String mJobId;

    @ColumnInfo(name = "round_name")
    private String mRoundName;  // e.g. "HR Screen", "Technical Round 1"

    @ColumnInfo(name = "round_number")
    private int mRoundNumber;

    @ColumnInfo(name = "interviewer_name")
    private String mInterviewerName;

    @ColumnInfo(name = "interview_date")
    private Date mInterviewDate;

    @ColumnInfo(name = "notes")
    private String mNotes;

    @ColumnInfo(name = "questions_asked")
    private String mQuestionsAsked;  // JSON array stored as string

    @ColumnInfo(name = "rating")
    private int mRating;  // 1-5, user's self-assessment

    @ColumnInfo(name = "audio_path")
    private String mAudioPath;  // local file path to recording

    @ColumnInfo(name = "transcript")
    private String mTranscript;

    @ColumnInfo(name = "red_flags")
    private String mRedFlags;

    @ColumnInfo(name = "created_at")
    private Date mCreatedAt;

    public static InterviewNoteEntity create(String jobId, String roundName, int roundNumber) {
        InterviewNoteEntity note = new InterviewNoteEntity();
        note.mId = UUID.randomUUID().toString();
        note.mJobId = jobId;
        note.mRoundName = roundName;
        note.mRoundNumber = roundNumber;
        note.mCreatedAt = new Date();
        note.mRating = 3;
        return note;
    }

    // Getters and Setters
    @NonNull public String getId() { return mId; }
    public void setId(@NonNull String id) { mId = id; }
    public String getJobId() { return mJobId; }
    public void setJobId(String jobId) { mJobId = jobId; }
    public String getRoundName() { return mRoundName; }
    public void setRoundName(String roundName) { mRoundName = roundName; }
    public int getRoundNumber() { return mRoundNumber; }
    public void setRoundNumber(int roundNumber) { mRoundNumber = roundNumber; }
    public String getInterviewerName() { return mInterviewerName; }
    public void setInterviewerName(String name) { mInterviewerName = name; }
    public Date getInterviewDate() { return mInterviewDate; }
    public void setInterviewDate(Date date) { mInterviewDate = date; }
    public String getNotes() { return mNotes; }
    public void setNotes(String notes) { mNotes = notes; }
    public String getQuestionsAsked() { return mQuestionsAsked; }
    public void setQuestionsAsked(String questions) { mQuestionsAsked = questions; }
    public int getRating() { return mRating; }
    public void setRating(int rating) { mRating = rating; }
    public String getAudioPath() { return mAudioPath; }
    public void setAudioPath(String audioPath) { mAudioPath = audioPath; }
    public String getTranscript() { return mTranscript; }
    public void setTranscript(String transcript) { mTranscript = transcript; }
    public String getRedFlags() { return mRedFlags; }
    public void setRedFlags(String redFlags) { mRedFlags = redFlags; }
    public Date getCreatedAt() { return mCreatedAt; }
    public void setCreatedAt(Date createdAt) { mCreatedAt = createdAt; }
}
