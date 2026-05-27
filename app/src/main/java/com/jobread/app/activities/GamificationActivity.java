package com.jobread.app.activities;

import android.os.Bundle;
import android.view.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.*;
import com.jobread.app.*;
import com.jobread.app.database.entities.*;
import com.jobread.app.databinding.ActivityGamificationBinding;
import com.jobread.app.di.ViewModelFactory;
import com.jobread.app.viewmodels.GamificationViewModel;
import java.util.*;
import javax.inject.Inject;

public class GamificationActivity extends AppCompatActivity {

    private ActivityGamificationBinding mBinding;
    private GamificationViewModel mViewModel;
    @Inject ViewModelFactory mViewModelFactory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ((JobReadApplication) getApplication()).getAppComponent().inject(this);
        mBinding = ActivityGamificationBinding.inflate(getLayoutInflater());
        setContentView(mBinding.getRoot());

        setSupportActionBar(mBinding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Achievements & XP");
        }

        mViewModel = new ViewModelProvider(this, mViewModelFactory).get(GamificationViewModel.class);
        setupRecycler();
        setupObservers();
        mViewModel.load();
    }

    private void setupRecycler() {
        mBinding.rvAchievements.setLayoutManager(new LinearLayoutManager(this));
    }

    private void setupObservers() {
        mViewModel.getStats().observe(this, stats -> {
            if (stats == null) return;
            mBinding.tvLevel.setText("Level " + stats.getLevel());
            mBinding.tvLevelTitle.setText(stats.getLevelTitle());
            mBinding.tvXp.setText(stats.getTotalXp() + " XP");
            mBinding.tvStreak.setText(stats.getCurrentStreak() + " day streak 🔥");
            mBinding.tvHealthScore.setText("Health Score: " + stats.getHealthScore() + "/100");
            mBinding.progressHealth.setMax(100);
            mBinding.progressHealth.setProgress(stats.getHealthScore());

            // XP progress to next level
            int[] levelThresholds = {0, 100, 300, 600, 1000, 1500, 2500, 4000, 6000, 9000, Integer.MAX_VALUE};
            int level = stats.getLevel();
            int currentXp = stats.getTotalXp();
            int levelStart = level <= levelThresholds.length - 2 ? levelThresholds[level - 1] : 0;
            int levelEnd = level <= levelThresholds.length - 2 ? levelThresholds[level] : currentXp + 1;
            int progress = levelEnd > levelStart ? ((currentXp - levelStart) * 100 / (levelEnd - levelStart)) : 100;
            mBinding.progressXp.setMax(100);
            mBinding.progressXp.setProgress(progress);
            mBinding.tvXpToNext.setText((levelEnd - currentXp) + " XP to Level " + (level + 1));
        });

        mViewModel.getAchievements().observe(this, achievements -> {
            if (achievements == null) return;
            AchievementAdapter adapter = new AchievementAdapter(achievements);
            mBinding.rvAchievements.setAdapter(adapter);

            long unlocked = achievements.stream().filter(AchievementEntity::isUnlocked).count();
            mBinding.tvAchievementCount.setText(unlocked + "/" + achievements.size() + " Unlocked");
        });

        mViewModel.getLoading().observe(this, loading ->
            mBinding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE));
    }

    @Override public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }

    // Inner adapter
    static class AchievementAdapter extends RecyclerView.Adapter<AchievementAdapter.VH> {
        private final List<AchievementEntity> mList;
        AchievementAdapter(List<AchievementEntity> list) { mList = list; }

        @androidx.annotation.NonNull @Override
        public VH onCreateViewHolder(@androidx.annotation.NonNull ViewGroup parent, int type) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_achievement, parent, false);
            return new VH(v);
        }

        @Override public void onBindViewHolder(@androidx.annotation.NonNull VH h, int pos) {
            AchievementEntity a = mList.get(pos);
            h.tvEmoji.setText(a.getIconEmoji());
            h.tvTitle.setText(a.getTitle());
            h.tvDesc.setText(a.getDescription());
            h.tvXp.setText("+" + a.getXpReward() + " XP");
            h.itemView.setAlpha(a.isUnlocked() ? 1f : 0.4f);
            h.tvUnlocked.setVisibility(a.isUnlocked() ? View.VISIBLE : View.GONE);
            if (a.isUnlocked() && a.getUnlockedAt() != null) {
                h.tvUnlocked.setText("Unlocked ✓");
            }
        }

        @Override public int getItemCount() { return mList.size(); }

        static class VH extends RecyclerView.ViewHolder {
            android.widget.TextView tvEmoji, tvTitle, tvDesc, tvXp, tvUnlocked;
            VH(View v) {
                super(v);
                tvEmoji = v.findViewById(R.id.tv_emoji);
                tvTitle = v.findViewById(R.id.tv_title);
                tvDesc = v.findViewById(R.id.tv_description);
                tvXp = v.findViewById(R.id.tv_xp);
                tvUnlocked = v.findViewById(R.id.tv_unlocked);
            }
        }
    }
}
