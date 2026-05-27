package com.jobread.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.snackbar.Snackbar;
import com.jobread.app.*;
import com.jobread.app.activities.*;
import com.jobread.app.databinding.FragmentDashboardBinding;
import com.jobread.app.di.ViewModelFactory;
import com.jobread.app.utils.DateUtils;
import com.jobread.app.viewmodels.DashboardViewModel;
import java.util.*;
import javax.inject.Inject;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding mBinding;
    private DashboardViewModel mViewModel;
    @Inject ViewModelFactory mViewModelFactory;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ((JobReadApplication) requireActivity().getApplication()).getAppComponent().inject(this);
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mBinding = FragmentDashboardBinding.inflate(inflater, container, false);
        return mBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mViewModel = new ViewModelProvider(this, mViewModelFactory).get(DashboardViewModel.class);
        setupChart();
        setupSwipeRefresh();
        setupQuickNav();
        observeViewModel();
        mViewModel.loadDashboard();
    }

    private void setupChart() {
        mBinding.barChart.setDescription(null);
        mBinding.barChart.getLegend().setEnabled(false);
        mBinding.barChart.setDrawGridBackground(false);
        mBinding.barChart.getAxisRight().setEnabled(false);
        mBinding.barChart.getAxisLeft().setGranularity(1f);
        mBinding.barChart.getAxisLeft().setAxisMinimum(0f);
        XAxis xAxis = mBinding.barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);
    }

    private void setupSwipeRefresh() {
        mBinding.swipeRefresh.setOnRefreshListener(() -> mViewModel.refresh());
    }

    private void setupQuickNav() {
        mBinding.btnKanban.setOnClickListener(v ->
            startActivity(new Intent(requireContext(), KanbanActivity.class)));
        mBinding.btnAnalytics.setOnClickListener(v ->
            startActivity(new Intent(requireContext(), AnalyticsActivity.class)));
        mBinding.btnOffers.setOnClickListener(v ->
            startActivity(new Intent(requireContext(), OfferCompareActivity.class)));
        mBinding.btnAchievements.setOnClickListener(v ->
            startActivity(new Intent(requireContext(), GamificationActivity.class)));
    }

    private void observeViewModel() {
        mViewModel.getStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats == null) return;
            mBinding.tvTotalCount.setText(String.valueOf(stats.getTotal()));
            mBinding.tvInterviewCount.setText(String.valueOf(stats.getInterviews()));
            mBinding.tvOfferCount.setText(String.valueOf(stats.getOffers()));
            mBinding.tvRejectionCount.setText(String.valueOf(stats.getRejections()));
        });

        mViewModel.getWeeklyCounts().observe(getViewLifecycleOwner(), counts -> {
            if (counts == null) return;
            List<BarEntry> entries = new ArrayList<>();
            for (int i = 0; i < counts.size(); i++) entries.add(new BarEntry(i, counts.get(i)));
            BarDataSet ds = new BarDataSet(entries, "Applications");
            ds.setColor(0xFF6200EE);
            ds.setValueTextColor(0xFF000000);
            ds.setValueTextSize(10f);
            BarData data = new BarData(ds);
            data.setBarWidth(0.7f);
            mBinding.barChart.setData(data);
            String[] labels = {"3 Wks", "2 Wks", "Last Wk", "This Wk"};
            mBinding.barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
            mBinding.barChart.invalidate();
        });

        mViewModel.getUserStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats == null) return;
            mBinding.tvUserLevel.setText("Level " + stats.getLevel() + " · " + stats.getLevelTitle());
            mBinding.tvUserXp.setText(stats.getTotalXp() + " XP");
            mBinding.tvStreak.setText(stats.getCurrentStreak() + " 🔥");
            mBinding.tvHealthScore.setText("Health: " + stats.getHealthScore() + "/100");
        });

        mViewModel.getLoading().observe(getViewLifecycleOwner(), loading ->
            mBinding.swipeRefresh.setRefreshing(loading));

        mViewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) Snackbar.make(mBinding.getRoot(), err, Snackbar.LENGTH_LONG).show();
        });
    }

    @Override public void onDestroyView() { super.onDestroyView(); mBinding = null; }
}
