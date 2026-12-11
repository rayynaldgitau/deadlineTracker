package com.example.deadlinetracker.util;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.deadlinetracker.R;
import com.example.deadlinetracker.ui.main.HomeActivity;

 // Receives scheduled AlarmManager broadcasts and posts a local reminder notification
 // for an upcoming assignment deadline.
public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!NotificationHelper.hasNotificationPermission(context)) {
            return;
        }

        NotificationHelper.createNotificationChannel(context);

        String assignmentId = intent.getStringExtra(Constants.EXTRA_ASSIGNMENT_ID);
        String title = intent.getStringExtra(Constants.EXTRA_ASSIGNMENT_TITLE);
        String course = intent.getStringExtra(Constants.EXTRA_ASSIGNMENT_COURSE);

        if (TextUtils.isEmpty(title)) {
            title = context.getString(R.string.app_name);
        }

        String notificationTitle = context.getString(R.string.notification_title_format, title);
        String notificationBody = TextUtils.isEmpty(course)
                ? context.getString(R.string.notification_body_no_course)
                : context.getString(R.string.notification_body_format, course);

        Intent openAppIntent = new Intent(context, HomeActivity.class);
        openAppIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentIntent = PendingIntent.getActivity(
                context,
                assignmentId != null ? assignmentId.hashCode() : 0,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(
                context, Constants.NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_deadline_logo)
                .setContentTitle(notificationTitle)
                .setContentText(notificationBody)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(contentIntent);

        int notificationId = assignmentId != null ? assignmentId.hashCode() : (int) System.currentTimeMillis();
        try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build());
        } catch (SecurityException ignored) {
            // Permission may be revoked between scheduling and delivery.
        }
    }
}
