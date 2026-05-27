package com.jobread.app.database.entities;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.Date;
import java.util.UUID;

@Entity(tableName = "offers")
public class OfferEntity {
    @PrimaryKey @NonNull
    @ColumnInfo(name = "id")
    private String mId;

    @ColumnInfo(name = "job_id")
    private String mJobId;   // can be null for manually entered offers

    @ColumnInfo(name = "company_name")
    private String mCompanyName;

    @ColumnInfo(name = "role")
    private String mRole;

    @ColumnInfo(name = "base_salary")
    private double mBaseSalary;

    @ColumnInfo(name = "bonus_percent")
    private double mBonusPercent;  // e.g. 15.0 = 15%

    @ColumnInfo(name = "equity_value")
    private double mEquityValue;   // total 4-year equity value

    @ColumnInfo(name = "signing_bonus")
    private double mSigningBonus;

    @ColumnInfo(name = "pto_days")
    private int mPtoDays;

    @ColumnInfo(name = "remote_days")
    private int mRemoteDays;  // per week

    @ColumnInfo(name = "city")
    private String mCity;

    @ColumnInfo(name = "health_insurance")
    private boolean mHealthInsurance;

    @ColumnInfo(name = "retirement_match")
    private double mRetirementMatch;  // percent

    @ColumnInfo(name = "notes")
    private String mNotes;

    @ColumnInfo(name = "deadline")
    private Date mDeadline;

    @ColumnInfo(name = "is_accepted")
    private boolean mAccepted;

    @ColumnInfo(name = "user_id")
    private String mUserId;

    @ColumnInfo(name = "created_at")
    private Date mCreatedAt;

    public static OfferEntity create(String companyName, String role, double baseSalary, String userId) {
        OfferEntity offer = new OfferEntity();
        offer.mId = UUID.randomUUID().toString();
        offer.mCompanyName = companyName;
        offer.mRole = role;
        offer.mBaseSalary = baseSalary;
        offer.mBonusPercent = 10.0;
        offer.mPtoDays = 15;
        offer.mRemoteDays = 0;
        offer.mHealthInsurance = true;
        offer.mRetirementMatch = 4.0;
        offer.mUserId = userId;
        offer.mCreatedAt = new Date();
        return offer;
    }

    // Calculate total annual compensation
    public double getTotalAnnualComp() {
        double bonus = mBaseSalary * (mBonusPercent / 100.0);
        double annualEquity = mEquityValue / 4.0;
        return mBaseSalary + bonus + annualEquity + (mSigningBonus / 4.0);
    }

    // Getters and Setters
    @NonNull public String getId() { return mId; }
    public void setId(@NonNull String id) { mId = id; }
    public String getJobId() { return mJobId; }
    public void setJobId(String jobId) { mJobId = jobId; }
    public String getCompanyName() { return mCompanyName; }
    public void setCompanyName(String name) { mCompanyName = name; }
    public String getRole() { return mRole; }
    public void setRole(String role) { mRole = role; }
    public double getBaseSalary() { return mBaseSalary; }
    public void setBaseSalary(double salary) { mBaseSalary = salary; }
    public double getBonusPercent() { return mBonusPercent; }
    public void setBonusPercent(double bonus) { mBonusPercent = bonus; }
    public double getEquityValue() { return mEquityValue; }
    public void setEquityValue(double equity) { mEquityValue = equity; }
    public double getSigningBonus() { return mSigningBonus; }
    public void setSigningBonus(double signing) { mSigningBonus = signing; }
    public int getPtoDays() { return mPtoDays; }
    public void setPtoDays(int pto) { mPtoDays = pto; }
    public int getRemoteDays() { return mRemoteDays; }
    public void setRemoteDays(int days) { mRemoteDays = days; }
    public String getCity() { return mCity; }
    public void setCity(String city) { mCity = city; }
    public boolean isHealthInsurance() { return mHealthInsurance; }
    public void setHealthInsurance(boolean health) { mHealthInsurance = health; }
    public double getRetirementMatch() { return mRetirementMatch; }
    public void setRetirementMatch(double match) { mRetirementMatch = match; }
    public String getNotes() { return mNotes; }
    public void setNotes(String notes) { mNotes = notes; }
    public Date getDeadline() { return mDeadline; }
    public void setDeadline(Date deadline) { mDeadline = deadline; }
    public boolean isAccepted() { return mAccepted; }
    public void setAccepted(boolean accepted) { mAccepted = accepted; }
    public String getUserId() { return mUserId; }
    public void setUserId(String userId) { mUserId = userId; }
    public Date getCreatedAt() { return mCreatedAt; }
    public void setCreatedAt(Date createdAt) { mCreatedAt = createdAt; }
}
