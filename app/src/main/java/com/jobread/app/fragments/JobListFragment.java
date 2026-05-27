package com.jobread.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.core.app.ActivityOptionsCompat;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.jobread.app.*;
import com.jobread.app.activities.*;
import com.jobread.app.adapters.*;
import com.jobread.app.database.entities.JobEntity;
import com.jobread.app.databinding.FragmentJobListBinding;
import com.jobread.app.di.ViewModelFactory;
import com.jobread.app.models.*;
import com.jobread.app.viewmodels.JobListViewModel;
import java.util.List;
import javax.inject.Inject;

public class JobListFragment extends Fragment {

    private static final int ADD_JOB_REQUEST = 1001;
    private static final int EDIT_JOB_REQUEST = 1002;

    private FragmentJobListBinding mBinding;
    private JobListViewModel mViewModel;
    private JobAdapter mAdapter;
    private LinearLayoutManager mLayoutManager;
    private int mScrollPosition = 0;

    @Inject ViewModelFactory mViewModelFactory;

    @Override public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ((JobReadApplication) requireActivity().getApplication()).getAppComponent().inject(this);
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mBinding = FragmentJobListBinding.inflate(inflater, container, false);
        return mBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mViewModel = new ViewModelProvider(this, mViewModelFactory).get(JobListViewModel.class);
        setupRecyclerView();
        setupStatusFilter();
        setupFab();
        setupMenuProvider();
        observeViewModel();
        if (savedInstanceState != null) mScrollPosition = savedInstanceState.getInt("scroll_pos", 0);
        mViewModel.loadJobs();
    }

    @Override public void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        if (mLayoutManager != null) out.putInt("scroll_pos", mLayoutManager.findFirstVisibleItemPosition());
    }

    private void setupRecyclerView() {
        mAdapter = new JobAdapter();
        mLayoutManager = new LinearLayoutManager(requireContext());
        mBinding.recyclerView.setLayoutManager(mLayoutManager);
        mBinding.recyclerView.setAdapter(mAdapter);

        mAdapter.setClickListener((job, sharedView) -> {
            Intent intent = new Intent(requireContext(), JobDetailActivity.class);
            intent.putExtra(JobDetailActivity.EXTRA_JOB_ID, job.getId());
            intent.putExtra(JobDetailActivity.EXTRA_TRANSITION_NAME, sharedView.getTransitionName());
            ActivityOptionsCompat opts = ActivityOptionsCompat.makeSceneTransitionAnimation(
                requireActivity(), sharedView, sharedView.getTransitionName());
            startActivityForResult(intent, EDIT_JOB_REQUEST, opts.toBundle());
        });

        mAdapter.setLongClickListener((job, anchor) -> showContextMenu(job, anchor));

        SwipeToActionCallback swipe = new SwipeToActionCallback(requireContext(),
            new SwipeToActionCallback.OnSwipeListener() {
                @Override public void onSwipeDelete(int pos) {
                    JobEntity job = mAdapter.getJobAt(pos);
                    mViewModel.deleteJob(job);
                    showUndoSnackbar("Job deleted", job, false);
                }
                @Override public void onSwipeArchive(int pos) {
                    JobEntity job = mAdapter.getJobAt(pos);
                    mViewModel.archiveJob(job.getId(), true);
                    showUndoSnackbar("Job archived", job, true);
                }
            });
        new ItemTouchHelper(swipe).attachToRecyclerView(mBinding.recyclerView);
    }

    private void setupStatusFilter() {
        String[] opts = {"All", "Applied", "Interview Scheduled", "Offer Received", "Rejected", "Accepted"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, opts);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mBinding.spinnerFilter.setAdapter(adapter);
        mBinding.spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                mViewModel.setFilter(pos == 0 ? null : JobStatus.values()[pos - 1]);
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });
    }

    private void setupFab() {
        mBinding.fabAddJob.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddEditJobActivity.class);
            startActivityForResult(intent, ADD_JOB_REQUEST);
        });
    }

    private void setupMenuProvider() {
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
                inflater.inflate(R.menu.job_list_menu, menu);
                MenuItem searchItem = menu.findItem(R.id.action_search);
                SearchView sv = (SearchView) searchItem.getActionView();
                if (sv != null) {
                    sv.setQueryHint("Search company or role...");
                    sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                        @Override public boolean onQueryTextSubmit(String q) { mViewModel.setSearchQuery(q); return true; }
                        @Override public boolean onQueryTextChange(String q) { mViewModel.setSearchQuery(q); return true; }
                    });
                    searchItem.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
                        @Override public boolean onMenuItemActionExpand(MenuItem i) { return true; }
                        @Override public boolean onMenuItemActionCollapse(MenuItem i) { mViewModel.setSearchQuery(""); return true; }
                    });
                }
            }
            @Override public boolean onMenuItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.action_sort_date) { mViewModel.setSort(SortOption.DATE_NEWEST); return true; }
                if (item.getItemId() == R.id.action_sort_company) { mViewModel.setSort(SortOption.COMPANY_AZ); return true; }
                if (item.getItemId() == R.id.action_sort_status) { mViewModel.setSort(SortOption.STATUS); return true; }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    private void observeViewModel() {
        mViewModel.getJobs().observe(getViewLifecycleOwner(), jobs -> {
            if (jobs == null) return;
            mAdapter.submitList(jobs);
            boolean empty = jobs.isEmpty();
            mBinding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            mBinding.recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
            if (!empty && mScrollPosition > 0) { mLayoutManager.scrollToPosition(mScrollPosition); mScrollPosition = 0; }
        });
        mViewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) Snackbar.make(mBinding.getRoot(), err, Snackbar.LENGTH_LONG).show();
        });
        mViewModel.getOperationSuccess().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) Snackbar.make(mBinding.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
        });
    }

    private void showContextMenu(JobEntity job, View anchor) {
        new MaterialAlertDialogBuilder(requireContext())
            .setTitle(job.getCompany() + " - " + job.getRole())
            .setItems(new String[]{"Edit", "Delete", "Archive", "Duplicate"}, (d, which) -> {
                switch (which) {
                    case 0: editJob(job); break;
                    case 1: confirmDelete(job); break;
                    case 2: mViewModel.archiveJob(job.getId(), !job.isArchived()); break;
                    case 3: mViewModel.duplicateJob(job); break;
                }
            }).show();
    }

    private void editJob(JobEntity job) {
        Intent i = new Intent(requireContext(), AddEditJobActivity.class);
        i.putExtra(AddEditJobActivity.EXTRA_JOB_ID, job.getId());
        startActivityForResult(i, EDIT_JOB_REQUEST);
    }

    private void confirmDelete(JobEntity job) {
        new MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Job").setMessage("Delete " + job.getCompany() + " - " + job.getRole() + "?")
            .setPositiveButton("Delete", (d, w) -> mViewModel.deleteJob(job))
            .setNegativeButton("Cancel", null).show();
    }

    private void showUndoSnackbar(String message, JobEntity job, boolean wasArchive) {
        Snackbar.make(mBinding.getRoot(), message, Snackbar.LENGTH_LONG)
            .setAction("Undo", v -> {
                if (wasArchive) mViewModel.archiveJob(job.getId(), false);
                else mViewModel.restoreJob(job);
            }).show();
    }

    @Override public void onActivityResult(int req, int res, @Nullable Intent data) {
        super.onActivityResult(req, res, data);
        if (req == ADD_JOB_REQUEST || req == EDIT_JOB_REQUEST) mViewModel.loadJobs();
    }

    @Override public void onDestroyView() { super.onDestroyView(); mBinding = null; }
}
