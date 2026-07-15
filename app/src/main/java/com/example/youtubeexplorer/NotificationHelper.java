package com.example.youtubeexplorer;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;

public final class NotificationHelper {

    private static final String CHANNEL_ID = "video_updates";
    private static final int NOTIFICATION_SUCCESS_ID = 1;
    private static final int NOTIFICATION_ERROR_ID = 2;

    private NotificationHelper() {
    }

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription(context.getString(R.string.notification_channel_desc));
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public static void showSuccess(Context context, int videoCount, String query) {
        String text = context.getString(R.string.notification_success_text, videoCount, query);
        show(context, NOTIFICATION_SUCCESS_ID,
                context.getString(R.string.notification_success_title), text);
    }

    public static void showError(Context context, String errorMessage) {
        String text = context.getString(R.string.notification_error_text,
                errorMessage != null ? errorMessage : "Unknown error");
        show(context, NOTIFICATION_ERROR_ID,
                context.getString(R.string.notification_error_title), text);
    }

    private static void show(Context context, int id, String title, String text) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        androidx.core.app.NotificationManagerCompat.from(context).notify(id, builder.build());
    }
}
