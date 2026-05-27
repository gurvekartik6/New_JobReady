package com.jobread.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.*;
import com.google.android.material.snackbar.Snackbar;
import com.jobread.app.*;
import com.jobread.app.database.entities.JobEntity;
import com.jobread.app.databinding.ActivityKanbanBinding;
import com.jobread.app.di.ViewModelFactory;
import com.jobread.app.models.JobStatus;
import com.jobread.app.viewmodels.KanbanViewModel;
import java.util.*;
import javax.inject.Inject;

public class KanbanActivity extends AppCompatActivity {

    private ActivityKanbanBinding mBinding;
    private KanbanViewModel mViewModel;

    @Inject ViewModelFactory mViewModelFactory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ((JobReadApplication) getApplication()).getAppComponent().inject(this);
        mBinding = ActivityKanbanBinding.inflate(getLayoutInflater());
        setContentView(mBinding.getRoot());

        setSupportActionBar(mBinding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Kanban Board");
        }

        mViewModel = new ViewModelProvider(this, mViewModelFactory).get(KanbanViewModel.class);
        setupObservers();
        mViewModel.loadBoard();
    }

    private void setupObservers() {
        mViewModel.getColumns().observe(this, columns -> {
            if (columns == null) return;
            mBinding.kanbanContainer.removeAllViews();
            for (Map.Entry<JobStatus, List<JobEntity>> entry : columns.entrySet()) {
                addColumn(entry.getKey(), entry.getValue());
            }
        });

        mViewModel.getError().observe(this, err -> {
            if (err != null) Snackbar.make(mBinding.getRoot(), err, Snackbar.LENGTH_SHORT).show();
        });

        mViewModel.getSuccess().observe(this, msg -> {
            if (msg != null) Snackbar.make(mBinding.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
        });
    }

    private void addColumn(JobStatus status, List<JobEntity> jobs) {
        View col = getLayoutInflater().inflate(R.layout.item_kanban_column, mBinding.kanbanContainer, false);
        TextView header = col.findViewById(R.id.tv_column_header);
        TextView count = col.findViewById(R.id.tv_column_count);
        RecyclerView rv = col.findViewById(R.id.rv_kanban_column);

        header.setText(status.getDisplayName());
        header.setBackgroundColor(getStatusColor(status));
        count.setText(String.valueOf(jobs.size()));

        KanbanCardAdapter adapter = new KanbanCardAdapter(jobs, job -> {
            Intent intent = new Intent(this, JobDetailActivity.class);
            intent.putExtra(JobDetailActivity.EXTRA_JOB_ID, job.getId());
            startActivity(intent);
        }, (job, targetStatus) -> mViewModel.moveJob(job, targetStatus));

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        // Drag and drop between columns
        ItemTouchHelper.SimpleCallback dragCallback = new ItemTouchHelper.SimpleCallback(
                ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0) {
            @Override public boolean onMove(@androidx.annotation.NonNull RecyclerView rv2,
                    @androidx.annotation.NonNull RecyclerView.ViewHolder vh,
                    @androidx.annotation.NonNull RecyclerView.ViewHolder target) { return false; }
            @Override public void onSwiped(@androidx.annotation.NonNull RecyclerView.ViewHolder vh, int dir) {}
        };
        new ItemTouchHelper(dragCallback).attachToRecyclerView(rv);

        mBinding.kanbanContainer.addView(col);
    }

    private int getStatusColor(JobStatus status) {
        switch (status) {
            case APPLIED: return 0xFF2196F3;
            case INTERVIEW_SCHEDULED: return 0xFFFF9800;
            case OFFER_RECEIVED: return 0xFF4CAF50;
            case REJECTED: return 0xFFF44336;
            case ACCEPTED: return 0xFF9C27B0;
            default: return 0xFF607D8B;
        }
    }

    @Override public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }

    // Inner adapter for Kanban cards
    static class KanbanCardAdapter extends RecyclerView.Adapter<KanbanCardAdapter.VH> {
        interface OnCardClick { void onCardClick(JobEntity job); }
        interface OnStatusChange { void onStatusChange(JobEntity job, JobStatus status); }

        private final List<JobEntity> mJobs;
        private final OnCardClick mClickListener;
        private final OnStatusChange mStatusChangeListener;

        KanbanCardAdapter(List<JobEntity> jobs, OnCardClick clickListener, OnStatusChange statusChangeListener) {
            mJobs = jobs; mClickListener = clickListener; mStatusChangeListener = statusChangeListener;
        }

        @androidx.annotation.NonNull @Override
        public VH onCreateViewHolder(@androidx.annotation.NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_kanban_card, parent, false);
            return new VH(v);
        }

        @Override public void onBindViewHolder(@androidx.annotation.NonNull VH holder, int position) {
            JobEntity job = mJobs.get(position);
            holder.tvCompany.setText(job.getCompany());
            holder.tvRole.setText(job.getRole());
            if (job.getLogoUrl() != null) {
                com.bumptech.glide.Glide.with(holder.itemView.getContext())
                    .load(job.getLogoUrl())
                    .placeholder(R.drawable.ic_briefcase)
                    .error(R.drawable.ic_briefcase)
                    .circleCrop()
                    .into(holder.ivLogo);
            }
            holder.itemView.setOnClickListener(v -> mClickListener.onCardClick(job));
            holder.itemView.setOnLongClickListener(v -> {
                showMoveMenu(holder.itemView, job);
                return true;
            });
        }

        private void showMoveMenu(View anchor, JobEntity job) {
            android.widget.PopupMenu popup = new android.widget.PopupMenu(anchor.getContext(), anchor);
            for (JobStatus s : JobStatus.values()) {
                if (s != job.getStatus()) popup.getMenu().add(s.getDisplayName());
            }
            popup.setOnMenuItemClickListener(item -> {
                for (JobStatus s : JobStatus.values()) {
                    if (s.getDisplayName().equals(item.getTitle().toString())) {
                        mStatusChangeListener.onStatusChange(job, s);
                        return true;
                    }
                }
                return false;
            });
            popup.show();
        }

        @Override public int getItemCount() { return mJobs.size(); }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvCompany, tvRole;
            android.widget.ImageView ivLogo;
            VH(View v) {
                super(v);
                tvCompany = v.findViewById(R.id.tv_company);
                tvRole = v.findViewById(R.id.tv_role);
                ivLogo = v.findViewById(R.id.iv_logo);
            }
        }
    }
}
