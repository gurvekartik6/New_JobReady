package com.jobread.app.adapters;

import android.graphics.Color;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.*;
import androidx.recyclerview.widget.ListAdapter;
import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;
import com.jobread.app.R;
import com.jobread.app.database.entities.JobEntity;
import com.jobread.app.models.JobStatus;
import com.jobread.app.utils.DateUtils;
import java.util.List;

public class JobAdapter extends ListAdapter<JobEntity, JobAdapter.JobViewHolder> {

    public interface OnJobClickListener { void onJobClick(JobEntity job, View sharedView); }
    public interface OnJobLongClickListener { void onJobLongClick(JobEntity job, View anchor); }

    private OnJobClickListener mClickListener;
    private OnJobLongClickListener mLongClickListener;

    private static final DiffUtil.ItemCallback<JobEntity> DIFF_CALLBACK =
        new DiffUtil.ItemCallback<JobEntity>() {
            @Override public boolean areItemsTheSame(@NonNull JobEntity a, @NonNull JobEntity b) {
                return a.getId().equals(b.getId());
            }
            @Override public boolean areContentsTheSame(@NonNull JobEntity a, @NonNull JobEntity b) {
                return a.getId().equals(b.getId())
                    && a.getCompany().equals(b.getCompany())
                    && a.getRole().equals(b.getRole())
                    && a.getStatus() == b.getStatus()
                    && a.isArchived() == b.isArchived();
            }
        };

    public JobAdapter() { super(DIFF_CALLBACK); }

    public void setClickListener(OnJobClickListener l) { mClickListener = l; }
    public void setLongClickListener(OnJobLongClickListener l) { mLongClickListener = l; }

    @NonNull @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_job, parent, false);
        return new JobViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull JobViewHolder h, int pos) {
        JobEntity job = getItem(pos);
        h.bind(job);
        h.itemView.setOnClickListener(v -> { if (mClickListener != null) mClickListener.onJobClick(job, h.mCardView); });
        h.itemView.setOnLongClickListener(v -> { if (mLongClickListener != null) { mLongClickListener.onJobLongClick(job, v); return true; } return false; });
    }

    public JobEntity getJobAt(int position) { return getItem(position); }

    static class JobViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView mCardView;
        final TextView mTvCompany, mTvRole, mTvDate, mTvStatus, mTvLocation;
        final View mStatusIndicator;
        final ImageView mIvLogo;
        final TextView mTvRemote, mTvSource;

        JobViewHolder(@NonNull View v) {
            super(v);
            mCardView = v.findViewById(R.id.card_view);
            mTvCompany = v.findViewById(R.id.tv_company);
            mTvRole = v.findViewById(R.id.tv_role);
            mTvDate = v.findViewById(R.id.tv_date);
            mTvStatus = v.findViewById(R.id.tv_status);
            mStatusIndicator = v.findViewById(R.id.status_indicator);
            mIvLogo = v.findViewById(R.id.iv_company_logo);
            mTvLocation = v.findViewById(R.id.tv_location);
            mTvRemote = v.findViewById(R.id.tv_remote);
            mTvSource = v.findViewById(R.id.tv_source);
        }

        void bind(JobEntity job) {
            mTvCompany.setText(job.getCompany());
            mTvRole.setText(job.getRole());
            mTvDate.setText(DateUtils.formatDisplay(job.getDateApplied()));
            mTvStatus.setText(job.getStatus() != null ? job.getStatus().getDisplayName() : "Applied");
            int color = getStatusColor(job.getStatus());
            mStatusIndicator.setBackgroundColor(color);
            mTvStatus.setTextColor(color);
            mCardView.setTransitionName("job_card_" + job.getId());

            // Location
            if (mTvLocation != null) {
                if (job.getLocation() != null && !job.getLocation().isEmpty()) {
                    mTvLocation.setVisibility(View.VISIBLE);
                    mTvLocation.setText("📍 " + job.getLocation());
                } else {
                    mTvLocation.setVisibility(View.GONE);
                }
            }

            // Remote badge
            if (mTvRemote != null) {
                mTvRemote.setVisibility(job.isRemote() ? View.VISIBLE : View.GONE);
            }

            // Source badge
            if (mTvSource != null) {
                if (job.getJobSource() != null && !job.getJobSource().isEmpty()) {
                    mTvSource.setVisibility(View.VISIBLE);
                    mTvSource.setText(job.getJobSource());
                } else {
                    mTvSource.setVisibility(View.GONE);
                }
            }

            // Logo via Clearbit
            if (mIvLogo != null) {
                String logoUrl = job.getLogoUrl();
                if (logoUrl != null) {
                    Glide.with(mIvLogo.getContext())
                        .load(logoUrl)
                        .placeholder(R.drawable.ic_briefcase)
                        .error(R.drawable.ic_briefcase)
                        .circleCrop()
                        .into(mIvLogo);
                } else {
                    mIvLogo.setImageResource(R.drawable.ic_briefcase);
                }
            }
        }

        private int getStatusColor(JobStatus s) {
            if (s == null) return Color.parseColor("#2196F3");
            switch (s) {
                case APPLIED: return Color.parseColor("#2196F3");
                case INTERVIEW_SCHEDULED: return Color.parseColor("#FF9800");
                case OFFER_RECEIVED: return Color.parseColor("#4CAF50");
                case REJECTED: return Color.parseColor("#F44336");
                case ACCEPTED: return Color.parseColor("#9C27B0");
                default: return Color.parseColor("#2196F3");
            }
        }
    }
}
