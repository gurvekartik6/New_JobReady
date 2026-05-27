package com.jobread.app.adapters;

import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.*;
import com.jobread.app.R;
import com.jobread.app.database.entities.InterviewNoteEntity;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class InterviewNoteAdapter extends RecyclerView.Adapter<InterviewNoteAdapter.VH> {

    public interface OnDeleteClick { void onDelete(InterviewNoteEntity note); }

    private final List<InterviewNoteEntity> mList;
    private final OnDeleteClick mDeleteListener;
    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("MMM dd, yyyy", Locale.US);

    public InterviewNoteAdapter(List<InterviewNoteEntity> list, OnDeleteClick deleteListener) {
        mList = list;
        mDeleteListener = deleteListener;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_interview_note, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        InterviewNoteEntity note = mList.get(pos);
        h.tvRound.setText(note.getRoundName());
        h.tvInterviewer.setText(note.getInterviewerName() != null && !note.getInterviewerName().isEmpty()
                ? "Interviewer: " + note.getInterviewerName() : "");
        h.tvDate.setText(note.getInterviewDate() != null ? DATE_FMT.format(note.getInterviewDate()) : "");
        h.tvNotes.setText(note.getNotes() != null ? note.getNotes() : "No notes");
        h.ratingBar.setRating(note.getRating());

        if (note.getAudioPath() != null) {
            h.tvAudioAvailable.setVisibility(View.VISIBLE);
        } else {
            h.tvAudioAvailable.setVisibility(View.GONE);
        }

        // Stars display
        String stars = "";
        for (int i = 0; i < 5; i++) stars += (i < note.getRating()) ? "⭐" : "☆";
        h.tvRatingStars.setText(stars);

        h.btnDelete.setOnClickListener(v -> mDeleteListener.onDelete(note));
    }

    @Override public int getItemCount() { return mList.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvRound, tvInterviewer, tvDate, tvNotes, tvAudioAvailable, tvRatingStars;
        RatingBar ratingBar;
        ImageButton btnDelete;

        VH(View v) {
            super(v);
            tvRound = v.findViewById(R.id.tv_round_name);
            tvInterviewer = v.findViewById(R.id.tv_interviewer);
            tvDate = v.findViewById(R.id.tv_date);
            tvNotes = v.findViewById(R.id.tv_notes);
            tvAudioAvailable = v.findViewById(R.id.tv_audio_available);
            tvRatingStars = v.findViewById(R.id.tv_rating_stars);
            ratingBar = v.findViewById(R.id.rating_bar);
            btnDelete = v.findViewById(R.id.btn_delete);
        }
    }
}
