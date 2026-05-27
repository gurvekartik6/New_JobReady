package com.jobread.app.utils;

import com.jobread.app.database.AppDatabase;
import com.jobread.app.database.entities.*;
import com.jobread.app.models.JobStatus;
import java.util.*;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class MockDataSeeder {

    public static void seedIfEmpty(AppDatabase db, String userId) {
        db.jobDao().getTotalCount(userId)
            .subscribeOn(Schedulers.io())
            .subscribe(count -> {
                if (count == 0) {
                    seedJobs(db, userId);
                    seedOffers(db, userId);
                    seedAchievements(db, userId);
                    seedUserStats(db, userId);
                }
            }, e -> {});
    }

    private static void seedJobs(AppDatabase db, String userId) {
        List<JobEntity> jobs = new ArrayList<>();
        Calendar cal = Calendar.getInstance();

        // Job 1 - Google - Interview
        JobEntity g = JobEntity.create("Google", "Senior Software Engineer", daysAgo(cal, 15), JobStatus.INTERVIEW_SCHEDULED, userId);
        g.setCompanyDomain("google.com"); g.setLocation("Mountain View, CA");
        g.setSalaryRange("$180k - $250k"); g.setContactPerson("Sarah Chen");
        g.setContactEmail("s.chen@google.com"); g.setContactPhone("+1-650-555-0100");
        g.setJobSource("LinkedIn"); g.setNotes("Great culture, strong team. Interview scheduled for next Tuesday.");
        g.setJobDescription("We are looking for a Senior Software Engineer to join our Search team. You will work on large-scale distributed systems serving billions of users worldwide.");
        jobs.add(g);

        // Job 2 - Meta - Offer
        JobEntity m = JobEntity.create("Meta", "Staff Engineer - AI", daysAgo(cal, 25), JobStatus.OFFER_RECEIVED, userId);
        m.setCompanyDomain("meta.com"); m.setLocation("Menlo Park, CA");
        m.setSalaryRange("$200k - $300k"); m.setContactPerson("John Rodriguez");
        m.setContactEmail("j.rodriguez@meta.com"); m.setJobSource("Referral");
        m.setNotes("Referral from college friend. Great offer on the table.");
        m.setJobDescription("Join Meta's AI team to build next-generation AI infrastructure powering billions of users.");
        jobs.add(m);

        // Job 3 - Apple - Applied
        JobEntity a = JobEntity.create("Apple", "iOS Engineer", daysAgo(cal, 5), JobStatus.APPLIED, userId);
        a.setCompanyDomain("apple.com"); a.setLocation("Cupertino, CA");
        a.setSalaryRange("$160k - $220k"); a.setJobSource("Direct");
        a.setNotes("Applied through careers.apple.com. Waiting for response.");
        a.setJobDescription("Help build the world's best apps for iPhone. Work on UIKit and SwiftUI frameworks.");
        jobs.add(a);

        // Job 4 - Amazon - Rejected
        JobEntity amz = JobEntity.create("Amazon", "SDE II", daysAgo(cal, 40), JobStatus.REJECTED, userId);
        amz.setCompanyDomain("amazon.com"); amz.setLocation("Seattle, WA");
        amz.setSalaryRange("$150k - $200k"); amz.setJobSource("LinkedIn");
        amz.setNotes("Rejected after 3rd round. Feedback: need stronger system design skills.");
        jobs.add(amz);

        // Job 5 - Netflix - Interview
        JobEntity n = JobEntity.create("Netflix", "Backend Engineer", daysAgo(cal, 10), JobStatus.INTERVIEW_SCHEDULED, userId);
        n.setCompanyDomain("netflix.com"); n.setLocation("Los Gatos, CA"); n.setRemote(true);
        n.setSalaryRange("$200k - $280k"); n.setContactPerson("Emily Walsh");
        n.setContactEmail("e.walsh@netflix.com"); n.setJobSource("Indeed");
        n.setNotes("Netflix has unique freedom & responsibility culture. Very excited about this one.");
        n.setJobDescription("Build and scale backend services handling 250M+ subscribers globally.");
        jobs.add(n);

        // Job 6 - Stripe - Applied
        JobEntity s = JobEntity.create("Stripe", "Platform Engineer", daysAgo(cal, 3), JobStatus.APPLIED, userId);
        s.setCompanyDomain("stripe.com"); s.setLocation("San Francisco, CA"); s.setRemote(true);
        s.setSalaryRange("$170k - $230k"); s.setJobSource("LinkedIn");
        jobs.add(s);

        // Job 7 - Spotify - Applied
        JobEntity sp = JobEntity.create("Spotify", "Android Engineer", daysAgo(cal, 7), JobStatus.APPLIED, userId);
        sp.setCompanyDomain("spotify.com"); sp.setLocation("New York, NY"); sp.setRemote(true);
        sp.setSalaryRange("$140k - $180k"); sp.setJobSource("Direct");
        jobs.add(sp);

        // Job 8 - Airbnb - Interview
        JobEntity air = JobEntity.create("Airbnb", "Full Stack Engineer", daysAgo(cal, 20), JobStatus.INTERVIEW_SCHEDULED, userId);
        air.setCompanyDomain("airbnb.com"); air.setLocation("San Francisco, CA");
        air.setSalaryRange("$160k - $210k"); air.setJobSource("Referral");
        air.setNotes("Friend referred me. Strong match for their tech stack.");
        jobs.add(air);

        // Job 9 - Uber - Accepted
        JobEntity u = JobEntity.create("Uber", "Senior Android Engineer", daysAgo(cal, 60), JobStatus.ACCEPTED, userId);
        u.setCompanyDomain("uber.com"); u.setLocation("San Francisco, CA");
        u.setSalaryRange("$175k - $225k"); u.setJobSource("LinkedIn");
        u.setNotes("Accepted! Start date is in 3 weeks.");
        jobs.add(u);

        // Job 10 - Microsoft - Applied
        JobEntity ms = JobEntity.create("Microsoft", "Senior SWE - Azure", daysAgo(cal, 2), JobStatus.APPLIED, userId);
        ms.setCompanyDomain("microsoft.com"); ms.setLocation("Redmond, WA"); ms.setRemote(true);
        ms.setSalaryRange("$170k - $240k"); ms.setJobSource("Direct");
        jobs.add(ms);

        for (JobEntity job : jobs) {
            db.jobDao().insert(job).subscribeOn(Schedulers.io()).subscribe(() -> {}, e -> {});
        }
    }

    private static void seedOffers(AppDatabase db, String userId) {
        // Meta Offer
        OfferEntity meta = OfferEntity.create("Meta", "Staff Engineer - AI", 220000, userId);
        meta.setJobId(null); meta.setBonusPercent(20); meta.setEquityValue(800000);
        meta.setSigningBonus(50000); meta.setPtoDays(21); meta.setRemoteDays(3);
        meta.setCity("Menlo Park, CA"); meta.setHealthInsurance(true); meta.setRetirementMatch(50);
        meta.setNotes("Strong offer. Equity vests over 4 years. Great AI team.");

        // Netflix Offer (competing)
        OfferEntity netflix = OfferEntity.create("Netflix", "Backend Engineer", 260000, userId);
        netflix.setJobId(null); netflix.setBonusPercent(0); netflix.setEquityValue(0);
        netflix.setSigningBonus(0); netflix.setPtoDays(999); // unlimited PTO
        netflix.setRemoteDays(2); netflix.setCity("Los Gatos, CA");
        netflix.setHealthInsurance(true); netflix.setRetirementMatch(4);
        netflix.setNotes("Netflix pays top of market in cash. No equity but very high base.");

        db.offerDao().insert(meta).subscribeOn(Schedulers.io()).subscribe(() -> {}, e -> {});
        db.offerDao().insert(netflix).subscribeOn(Schedulers.io()).subscribe(() -> {}, e -> {});
    }

    private static void seedAchievements(AppDatabase db, String userId) {
        List<AchievementEntity> all = Arrays.asList(
            AchievementEntity.firstApplication(userId),
            AchievementEntity.streak3(userId),
            AchievementEntity.streak7(userId),
            AchievementEntity.tenApplications(userId),
            AchievementEntity.firstInterview(userId),
            AchievementEntity.firstOffer(userId),
            AchievementEntity.fiftyApplications(userId),
            AchievementEntity.coverLetterWriter(userId),
            AchievementEntity.interviewPrepper(userId),
            AchievementEntity.offerComparer(userId)
        );

        // Pre-unlock some for demo
        for (AchievementEntity a : all) {
            if (a.getAchievementType().equals("FIRST_APP") ||
                a.getAchievementType().equals("TEN_APPS") ||
                a.getAchievementType().equals("FIRST_INTERVIEW") ||
                a.getAchievementType().equals("FIRST_OFFER")) {
                a.setUnlocked(true);
                a.setUnlockedAt(new Date());
            }
        }

        db.achievementDao().insertAll(all).subscribeOn(Schedulers.io()).subscribe(() -> {}, e -> {});
    }

    private static void seedUserStats(AppDatabase db, String userId) {
        UserStatsEntity stats = UserStatsEntity.createDefault(userId);
        stats.setTotalXp(850);
        stats.setCurrentStreak(4);
        stats.setLongestStreak(7);
        stats.setLastActivityDate(new Date());
        stats.setWeeklyGoal(5);
        stats.setCoverLettersGenerated(3);
        stats.setPrepSessionsCompleted(2);
        stats.setHealthScore(78);
        db.userStatsDao().insert(stats).subscribeOn(Schedulers.io()).subscribe(() -> {}, e -> {});
    }

    private static Date daysAgo(Calendar cal, int days) {
        cal.setTime(new Date());
        cal.add(Calendar.DAY_OF_YEAR, -days);
        return cal.getTime();
    }
}
