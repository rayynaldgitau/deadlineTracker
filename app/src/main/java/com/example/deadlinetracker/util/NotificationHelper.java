package com.example.deadlinetracker.util;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.deadlinetracker.R;

 // Manages the deadline reminder NotificationChannel, Android 13+ runtime permission,
 // and AlarmManager scheduling/cancellation for individual assignments.
public final class NotificationHelper {

    private NotificationHelper() {
        // Utility class; prevent instantiation.
    }

     // Creates the notification channel required on Android 8.0 (API 26) and higher.
    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) {
            return;
        }
        NotificationChannel channel = new NotificationChannel(
                Constants.NOTIFICATION_CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH
        );
        channel.setDescription(context.getString(R.string.notification_channel_description));
        manager.createNotificationChannel(channel);
    }

     // Returns true if the app is allowed to post notifications on this Android version.
    public static boolean hasNotificationPermission(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true;
        }
        return ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED;
    }

     // Requests POST_NOTIFICATIONS runtime permission on Android 13+ if not yet granted.
    public static void requestNotificationPermissionIfNeeded(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && !hasNotificationPermission(activity)) {
            ActivityCompat.requestPermissions(
                    activity,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    Constants.REQUEST_CODE_POST_NOTIFICATIONS
            );
        }
    }

     // Schedules a reminder 1 hour before the deadline (or in 10 seconds if the deadline is
     // less than 1 hour away and still in the future). Cancels if the assignment is already done.
    public static void scheduleReminder(
            Context context,
            String assignmentId,
            String title,
            String course,
            long dueAtMillis,
            boolean isDone
    ) {
        if (assignmentId == null || assignmentId.isEmpty()) {
            return;
        }
        if (isDone) {
            cancelReminder(context, assignmentId);
            return;
        }

        long now = System.currentTimeMillis();
        if (dueAtMillis <= now) {
            cancelReminder(context, assignmentId);
            return;
        }

        long triggerAtMillis = dueAtMillis - Constants.REMINDER_LEAD_TIME_MILLIS;
        if (triggerAtMillis <= now) {
            // Deadline is less than 1 hour away; notify shortly so near-term deadlines still alert.
            triggerAtMillis = now + 10_000L;
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }

        PendingIntent pendingIntent = buildPendingIntent(
                context, assignmentId, title, course, PendingIntent.FLAG_UPDATE_CURRENT
        );
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
    }

     // Cancels any pending reminder alarm for the given assignment ID.
    public static void cancelReminder(Context context, String assignmentId) {
        if (assignmentId == null || assignmentId.isEmpty()) {
            return;
        }
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }
        PendingIntent pendingIntent = buildPendingIntent(
                context, assignmentId, "", "", PendingIntent.FLAG_NO_CREATE
        );
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel();
        }
    }

    private static PendingIntent buildPendingIntent(
            Context context,
            String assignmentId,
            String title,
            String course,
            int flag
    ) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra(Constants.EXTRA_ASSIGNMENT_ID, assignmentId);
        intent.putExtra(Constants.EXTRA_ASSIGNMENT_TITLE, title);
        intent.putExtra(Constants.EXTRA_ASSIGNMENT_COURSE, course);

        int flags = flag | PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(context, assignmentId.hashCode(), intent, flags);
    }
}
