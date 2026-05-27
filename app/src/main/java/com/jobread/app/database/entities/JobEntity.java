package com.jobread.app.database.entities;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.jobread.app.models.JobStatus;
import java.util.Date;
import java.util.UUID;

@Entity(tableName = "jobs")
public class JobEntity {
    @PrimaryKey @NonNull
    @ColumnInfo(name = "id")
    private String mId;

    @ColumnInfo(name = "company") private String mCompany;
    @ColumnInfo(name = "role") private String mRole;
    @ColumnInfo(name = "date_applied") private Date mDateApplied;
    @ColumnInfo(name = "status") private JobStatus mStatus;
    @ColumnInfo(name = "notes") private String mNotes;
    @ColumnInfo(name = "contact_person") private String mContactPerson;
    @ColumnInfo(name = "contact_phone") private String mContactPhone;
    @ColumnInfo(name = "contact_email") private String mContactEmail;
    @ColumnInfo(name = "salary_range") private String mSalaryRange;
    @ColumnInfo(name = "is_archived") private boolean mArchived;
    @ColumnInfo(name = "user_id") private String mUserId;
    @ColumnInfo(name = "created_at") private Date mCreatedAt;
    @ColumnInfo(name = "updated_at") private Date mUpdatedAt;

    // Feature 2: Company logo + URL auto-fill
    @ColumnInfo(name = "company_domain") private String mCompanyDomain;
    @ColumnInfo(name = "job_url") private String mJobUrl;
    @ColumnInfo(name = "job_description") private String mJobDescription;
    @ColumnInfo(name = "location") private String mLocation;
    @ColumnInfo(name = "is_remote") private boolean mRemote;
    @ColumnInfo(name = "job_source") private String mJobSource; // LinkedIn, Indeed, Referral, Direct

    // Feature 1: AI cover letter
    @ColumnInfo(name = "cover_letter") private String mCoverLetter;
    @ColumnInfo(name = "cover_letter_generated_at") private Date mCoverLetterGeneratedAt;

    public static JobEntity create(String company, String role, Date dateApplied,
                                    JobStatus status, String userId) {
        JobEntity entity = new JobEntity();
        entity.mId = UUID.randomUUID().toString();
        entity.mCompany = company;
        entity.mRole = role;
        entity.mDateApplied = dateApplied != null ? dateApplied : new Date();
        entity.mStatus = status != null ? status : JobStatus.APPLIED;
        entity.mArchived = false;
        entity.mUserId = userId;
        entity.mCreatedAt = new Date();
        entity.mUpdatedAt = new Date();
        entity.mJobSource = "Direct";
        return entity;
    }

    public JobEntity duplicate() {
        JobEntity copy = new JobEntity();
        copy.mId = UUID.randomUUID().toString();
        copy.mCompany = this.mCompany + " (Copy)";
        copy.mRole = this.mRole;
        copy.mDateApplied = new Date();
        copy.mStatus = JobStatus.APPLIED;
        copy.mNotes = this.mNotes;
        copy.mContactPerson = this.mContactPerson;
        copy.mContactPhone = this.mContactPhone;
        copy.mContactEmail = this.mContactEmail;
        copy.mSalaryRange = this.mSalaryRange;
        copy.mArchived = false;
        copy.mUserId = this.mUserId;
        copy.mCompanyDomain = this.mCompanyDomain;
        copy.mLocation = this.mLocation;
        copy.mRemote = this.mRemote;
        copy.mJobSource = this.mJobSource;
        copy.mCreatedAt = new Date();
        copy.mUpdatedAt = new Date();
        return copy;
    }

    public String getLogoUrl() {
        if (mCompanyDomain != null && !mCompanyDomain.isEmpty()) {
            return "https://logo.clearbit.com/" + mCompanyDomain;
        }
        if (mCompany != null && !mCompany.isEmpty()) {
            String domain = mCompany.toLowerCase()
                    .replaceAll("[^a-z0-9]", "") + ".com";
            return "https://logo.clearbit.com/" + domain;
        }
        return null;
    }

    @NonNull public String getId() { return mId; }
    public void setId(@NonNull String id) { mId = id; }
    public String getCompany() { return mCompany; }
    public void setCompany(String company) { mCompany = company; }
    public String getRole() { return mRole; }
    public void setRole(String role) { mRole = role; }
    public Date getDateApplied() { return mDateApplied; }
    public void setDateApplied(Date date) { mDateApplied = date; }
    public JobStatus getStatus() { return mStatus; }
    public void setStatus(JobStatus status) { mStatus = status; mUpdatedAt = new Date(); }
    public String getNotes() { return mNotes; }
    public void setNotes(String notes) { mNotes = notes; }
    public String getContactPerson() { return mContactPerson; }
    public void setContactPerson(String cp) { mContactPerson = cp; }
    public String getContactPhone() { return mContactPhone; }
    public void setContactPhone(String cp) { mContactPhone = cp; }
    public String getContactEmail() { return mContactEmail; }
    public void setContactEmail(String ce) { mContactEmail = ce; }
    public String getSalaryRange() { return mSalaryRange; }
    public void setSalaryRange(String sr) { mSalaryRange = sr; }
    public boolean isArchived() { return mArchived; }
    public void setArchived(boolean archived) { mArchived = archived; }
    public String getUserId() { return mUserId; }
    public void setUserId(String userId) { mUserId = userId; }
    public Date getCreatedAt() { return mCreatedAt; }
    public void setCreatedAt(Date date) { mCreatedAt = date; }
    public Date getUpdatedAt() { return mUpdatedAt; }
    public void setUpdatedAt(Date date) { mUpdatedAt = date; }
    public String getCompanyDomain() { return mCompanyDomain; }
    public void setCompanyDomain(String domain) { mCompanyDomain = domain; }
    public String getJobUrl() { return mJobUrl; }
    public void setJobUrl(String url) { mJobUrl = url; }
    public String getJobDescription() { return mJobDescription; }
    public void setJobDescription(String desc) { mJobDescription = desc; }
    public String getLocation() { return mLocation; }
    public void setLocation(String location) { mLocation = location; }
    public boolean isRemote() { return mRemote; }
    public void setRemote(boolean remote) { mRemote = remote; }
    public String getJobSource() { return mJobSource; }
    public void setJobSource(String source) { mJobSource = source; }
    public String getCoverLetter() { return mCoverLetter; }
    public void setCoverLetter(String cl) { mCoverLetter = cl; }
    public Date getCoverLetterGeneratedAt() { return mCoverLetterGeneratedAt; }
    public void setCoverLetterGeneratedAt(Date date) { mCoverLetterGeneratedAt = date; }
}
