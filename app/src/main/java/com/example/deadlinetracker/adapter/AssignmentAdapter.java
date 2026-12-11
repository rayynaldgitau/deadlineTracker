package com.example.deadlinetracker.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.deadlinetracker.R;
import com.example.deadlinetracker.model.Assignment;
import com.example.deadlinetracker.util.Constants;
import com.example.deadlinetracker.util.DateUtils;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

 // Binds {@link Assignment} records to ConstraintLayout cards inside the Home RecyclerView.
 // Applies overdue/due-soon color coding and subtle 220ms ease-out entrance animations.
public class AssignmentAdapter extends RecyclerView.Adapter<AssignmentAdapter.AssignmentViewHolder> {

     // Listener for card clicks and per-item overflow menu clicks.
    public interface OnAssignmentActionListener {
        void onItemClick(Assignment assignment);
        void onMoreClick(Assignment assignment, View anchorView);
    }

    private static final long ITEM_ANIMATION_DURATION_MS = 220L;
    private static final PathInterpolator EASE_OUT = new PathInterpolator(0.23f, 1f, 0.32f, 1f);

    private final List<Assignment> items = new ArrayList<>();
    private final OnAssignmentActionListener actionListener;
    private int lastAnimatedPosition = -1;

    public AssignmentAdapter(OnAssignmentActionListener actionListener) {
        this.actionListener = actionListener;
    }

     // Replaces the displayed list and refreshes the RecyclerView.
    public void submitList(List<Assignment> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        lastAnimatedPosition = -1;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AssignmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_assignment, parent, false);
        return new AssignmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AssignmentViewHolder holder, int position) {
        Assignment assignment = items.get(position);
        holder.bind(assignment, actionListener);
        animateItemIfNeeded(holder.itemView, position);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

     // Subtle 220ms ease-out fade and slide-up entrance when items first appear.
    private void animateItemIfNeeded(View view, int position) {
        if (position <= lastAnimatedPosition) {
            return;
        }
        lastAnimatedPosition = position;
        view.setAlpha(0f);
        view.setTranslationY(18f);
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(ITEM_ANIMATION_DURATION_MS)
                .setInterpolator(EASE_OUT)
                .start();
    }

     // Holds references to views inside a single assignment card.
    static class AssignmentViewHolder extends RecyclerView.ViewHolder {

        private final MaterialCardView cardView;
        private final View statusStrip;
        private final TextView courseText;
        private final TextView statusBadge;
        private final TextView titleText;
        private final TextView dueDateText;
        private final TextView priorityBadge;
        private final ImageButton moreButton;

        AssignmentViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.assignmentCard);
            statusStrip = itemView.findViewById(R.id.statusStrip);
            courseText = itemView.findViewById(R.id.courseText);
            statusBadge = itemView.findViewById(R.id.statusBadge);
            titleText = itemView.findViewById(R.id.titleText);
            dueDateText = itemView.findViewById(R.id.dueDateText);
            priorityBadge = itemView.findViewById(R.id.priorityBadge);
            moreButton = itemView.findViewById(R.id.moreButton);
        }

        void bind(Assignment assignment, OnAssignmentActionListener listener) {
            Context context = itemView.getContext();
            long nowMillis = System.currentTimeMillis();

            courseText.setText(assignment.getCourse());
            titleText.setText(assignment.getTitle());
            dueDateText.setText(DateUtils.formatDateTime(assignment.getDueAtMillis()));

            applyStatusStyling(context, assignment, nowMillis);
            applyPriorityBadge(context, assignment.getPriority());
            applyDoneStrikeThrough(assignment.isDone());

            cardView.setOnClickListener(v -> listener.onItemClick(assignment));
            moreButton.setOnClickListener(v -> listener.onMoreClick(assignment, moreButton));
        }

        private void applyStatusStyling(Context context, Assignment assignment, long nowMillis) {
            int accentColor;
            int badgeBgColor;

            if (assignment.isDone()) {
                accentColor = ContextCompat.getColor(context, R.color.status_done);
                badgeBgColor = ContextCompat.getColor(context, R.color.status_done_bg);
            } else if (DateUtils.isOverdue(assignment, nowMillis)) {
                accentColor = ContextCompat.getColor(context, R.color.status_overdue);
                badgeBgColor = ContextCompat.getColor(context, R.color.status_overdue_bg);
            } else if (DateUtils.isDueSoon(assignment, nowMillis)) {
                accentColor = ContextCompat.getColor(context, R.color.status_due_soon);
                badgeBgColor = ContextCompat.getColor(context, R.color.status_due_soon_bg);
            } else {
                accentColor = ContextCompat.getColor(context, R.color.indigo_primary);
                badgeBgColor = ContextCompat.getColor(context, R.color.indigo_primary_container);
            }

            statusStrip.setBackgroundColor(accentColor);
            statusBadge.setText(DateUtils.getStatusLabel(context, assignment, nowMillis));
            statusBadge.setTextColor(accentColor);
            statusBadge.setBackgroundTintList(ColorStateList.valueOf(badgeBgColor));
        }

        private void applyPriorityBadge(Context context, String priority) {
            String label;
            if (Constants.PRIORITY_HIGH.equals(priority)) {
                label = context.getString(R.string.priority_high);
            } else if (Constants.PRIORITY_LOW.equals(priority)) {
                label = context.getString(R.string.priority_low);
            } else {
                label = context.getString(R.string.priority_medium);
            }
            priorityBadge.setText(context.getString(R.string.priority_badge_format, label));
        }

        private void applyDoneStrikeThrough(boolean isDone) {
            int flags = titleText.getPaintFlags();
            if (isDone) {
                titleText.setPaintFlags(flags | Paint.STRIKE_THRU_TEXT_FLAG);
                cardView.setAlpha(0.72f);
            } else {
                titleText.setPaintFlags(flags & ~Paint.STRIKE_THRU_TEXT_FLAG);
                cardView.setAlpha(1f);
            }
        }
    }
}
