package com.jobread.app.activities;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.MenuItem;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.jobread.app.*;
import com.jobread.app.databinding.ActivityAnalyticsBinding;
import com.jobread.app.di.ViewModelFactory;
import com.jobread.app.viewmodels.AnalyticsViewModel;
import java.util.*;
import javax.inject.Inject;

public class AnalyticsActivity extends AppCompatActivity {

    private ActivityAnalyticsBinding mBinding;
    private AnalyticsViewModel mViewModel;
    @Inject ViewModelFactory mViewModelFactory;

    private static final String[] DAY_LABELS = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
    private static final String[] WEEK_LABELS = {"3 Weeks Ago", "2 Weeks Ago", "Last Week", "This Week"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ((JobReadApplication) getApplication()).getAppComponent().inject(this);
        mBinding = ActivityAnalyticsBinding.inflate(getLayoutInflater());
        setContentView(mBinding.getRoot());

        setSupportActionBar(mBinding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Analytics");
        }

        mViewModel = new ViewModelProvider(this, mViewModelFactory).get(AnalyticsViewModel.class);
        setupCharts();
        setupObservers();
        mViewModel.loadAnalytics();
    }

    private void setupCharts() {
        // Weekly bar chart
        mBinding.barChartWeekly.setDescription(null);
        mBinding.barChartWeekly.getLegend().setEnabled(false);
        mBinding.barChartWeekly.getAxisRight().setEnabled(false);
        mBinding.barChartWeekly.getAxisLeft().setAxisMinimum(0f);
        XAxis xAxis = mBinding.barChartWeekly.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(WEEK_LABELS));
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);

        // Day heatmap bar chart
        mBinding.barChartDays.setDescription(null);
        mBinding.barChartDays.getLegend().setEnabled(false);
        mBinding.barChartDays.getAxisRight().setEnabled(false);
        mBinding.barChartDays.getAxisLeft().setAxisMinimum(0f);
        XAxis xAxis2 = mBinding.barChartDays.getXAxis();
        xAxis2.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis2.setValueFormatter(new IndexAxisValueFormatter(DAY_LABELS));
        xAxis2.setGranularity(1f);
        xAxis2.setDrawGridLines(false);
    }

    private void setupObservers() {
        mViewModel.getFunnel().observe(this, funnel -> {
            if (funnel == null) return;
            mBinding.tvAppliedCount.setText(String.valueOf(funnel.applied));
            mBinding.tvInterviewCount.setText(String.valueOf(funnel.interviews));
            mBinding.tvOfferCount.setText(String.valueOf(funnel.offers));
            mBinding.tvAcceptedCount.setText(String.valueOf(funnel.accepted));
            mBinding.tvInterviewRate.setText(String.format("%.0f%%", funnel.interviewRate));
            mBinding.tvOfferRate.setText(String.format("%.0f%%", funnel.offerRate));
            mBinding.tvAcceptRate.setText(String.format("%.0f%%", funnel.acceptRate));
            // Funnel bars
            mBinding.progressApplied.setMax(funnel.applied > 0 ? funnel.applied : 1);
            mBinding.progressApplied.setProgress(funnel.applied);
            mBinding.progressInterview.setMax(funnel.applied > 0 ? funnel.applied : 1);
            mBinding.progressInterview.setProgress(funnel.interviews);
            mBinding.progressOffer.setMax(funnel.applied > 0 ? funnel.applied : 1);
            mBinding.progressOffer.setProgress(funnel.offers);
        });

        mViewModel.getWeeklyCounts().observe(this, counts -> {
            if (counts == null) return;
            List<BarEntry> entries = new ArrayList<>();
            for (int i = 0; i < counts.size(); i++) entries.add(new BarEntry(i, counts.get(i)));
            BarDataSet ds = new BarDataSet(entries, "Applications");
            ds.setColor(0xFF6200EE);
            ds.setValueTextColor(Color.BLACK);
            mBinding.barChartWeekly.setData(new BarData(ds));
            mBinding.barChartWeekly.invalidate();
        });

        mViewModel.getDayHeatmap().observe(this, days -> {
            if (days == null) return;
            List<BarEntry> entries = new ArrayList<>();
            for (int i = 0; i < days.length; i++) entries.add(new BarEntry(i, days[i]));
            BarDataSet ds = new BarDataSet(entries, "By Day");
            ds.setColors(0xFF4CAF50, 0xFF2196F3, 0xFF2196F3, 0xFF2196F3, 0xFF2196F3, 0xFF2196F3, 0xFF4CAF50);
            mBinding.barChartDays.setData(new BarData(ds));
            mBinding.barChartDays.invalidate();
        });

        mViewModel.getSources().observe(this, sources -> {
            if (sources == null || sources.isEmpty()) return;
            StringBuilder sb = new StringBuilder();
            for (AnalyticsViewModel.SourceBreakdown s : sources) {
                sb.append(s.source).append(": ").append(s.count)
                  .append(" (").append(String.format("%.0f%%", s.percent)).append(")\n");
            }
            mBinding.tvSourceBreakdown.setText(sb.toString().trim());
        });

        mViewModel.getAvgResponseDays().observe(this, avg -> {
            if (avg != null) mBinding.tvAvgResponse.setText(String.format("%.1f days", avg));
        });

        mViewModel.getLoading().observe(this, loading ->
            mBinding.progressBar.setVisibility(loading ? android.view.View.VISIBLE : android.view.View.GONE));
    }

    @Override public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
