package com.example.deadlinetracker.util;

import android.content.Context;

import com.example.deadlinetracker.R;
import com.example.deadlinetracker.model.Assignment;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

 // Formats deadline timestamps and evaluates whether an assignment
 // is overdue or due soon (within 48 hours).
public final class DateUtils {

    private static final String DATE_PATTERN = "EEE, MMM d, yyyy";
    private static final String TIME_PATTERN = "h:mm a";
    private static final String DATE_TIME_PATTERN = "EEE, MMM d · h:mm a";

    private DateUtils() {
        // Utility class; prevent instantiation.
    }

     // Formats a timestamp as a readable date (e.g., "Tue, Dec 1, 2026").
    public static String formatDate(long millis) {
        SimpleDateFormat formatter = new SimpleDateFormat(DATE_PATTERN, Locale.getDefault());
        return formatter.format(new Date(millis));
    }

     // Formats a timestamp as a readable time (e.g., "11:59 PM").
    public static String formatTime(long millis) {
        SimpleDateFormat formatter = new SimpleDateFormat(TIME_PATTERN, Locale.getDefault());
        return formatter.format(new Date(millis));
    }

     // Formats a timestamp with both date and time for assignment cards.
    public static String formatDateTime(long millis) {
        SimpleDateFormat formatter = new SimpleDateFormat(DATE_TIME_PATTERN, Locale.getDefault());
        return formatter.format(new Date(millis));
    }

     // Returns true when an incomplete assignment's due timestamp is in the past.
    public static boolean isOverdue(Assignment assignment, long nowMillis) {
        return !assignment.isDone() && assignment.getDueAtMillis() < nowMillis;
    }

     // Returns true when an incomplete assignment is due within the next 48 hours.
    public static boolean isDueSoon(Assignment assignment, long nowMillis) {
        if (assignment.isDone()) {
            return false;
        }
        long diff = assignment.getDueAtMillis() - nowMillis;
        return diff >= 0 && diff <= Constants.DUE_SOON_WINDOW_MILLIS;
    }

     // Returns a short human-readable status label ("Done", "Overdue", "Due soon", or "Upcoming").
    public static String getStatusLabel(Context context, Assignment assignment, long nowMillis) {
        if (assignment.isDone()) {
            return context.getString(R.string.status_done);
        }
        if (isOverdue(assignment, nowMillis)) {
            return context.getString(R.string.status_overdue);
        }
        if (isDueSoon(assignment, nowMillis)) {
            return context.getString(R.string.status_due_soon);
        }
        return context.getString(R.string.status_upcoming);
    }
}
