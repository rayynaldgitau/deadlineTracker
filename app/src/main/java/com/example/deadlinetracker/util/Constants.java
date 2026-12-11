package com.example.deadlinetracker.util;

 // Holds app-wide constant keys, Firestore field names, priority levels,
 // and notification identifiers so they are never hardcoded across classes.
public final class Constants {

    private Constants() {
        // Utility class; prevent instantiation.
    }

    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final long DUE_SOON_WINDOW_MILLIS = 48L * 60L * 60L * 1000L;
    public static final long REMINDER_LEAD_TIME_MILLIS = 60L * 60L * 1000L;

    public static final String COLLECTION_ASSIGNMENTS = "assignments";
    public static final String FIELD_USER_ID = "userId";
    public static final String FIELD_DUE_AT = "dueAtMillis";
    public static final String FIELD_DONE = "done";

    public static final String PRIORITY_LOW = "LOW";
    public static final String PRIORITY_MEDIUM = "MEDIUM";
    public static final String PRIORITY_HIGH = "HIGH";

    public static final int FILTER_ALL = 0;
    public static final int FILTER_PENDING = 1;
    public static final int FILTER_DONE = 2;
    public static final int FILTER_OVERDUE = 3;
    public static final int FILTER_HIGH_PRIORITY = 4;

    public static final String EXTRA_ASSIGNMENT_ID = "extra_assignment_id";
    public static final String EXTRA_ASSIGNMENT_TITLE = "extra_assignment_title";
    public static final String EXTRA_ASSIGNMENT_COURSE = "extra_assignment_course";

    public static final String NOTIFICATION_CHANNEL_ID = "deadline_reminders";
    public static final int REQUEST_CODE_POST_NOTIFICATIONS = 1001;
}
