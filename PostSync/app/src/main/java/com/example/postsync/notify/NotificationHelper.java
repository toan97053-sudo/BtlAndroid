package com.example.postsync.notify;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.postsync.R;
import com.example.postsync.ui.MainActivity;

public final class NotificationHelper {

    public static final String CHANNEL_ID = "sync_channel";
    public static final int SYNC_DONE_ID = 1001;

    private NotificationHelper() {
    }

    /** Từ Android 8.0 mọi thông báo phải thuộc một kênh. Gọi nhiều lần vẫn an toàn. */
    public static void createChannel(Context context) {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.channel_sync_name),
                NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription(context.getString(R.string.channel_sync_desc));

        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.createNotificationChannel(channel);
        }
    }

    /**
     * Hiện thông báo "đồng bộ xong".
     *
     * @return false nếu người dùng chưa cấp quyền POST_NOTIFICATIONS (Android 13+), khi đó không hiện gì.
     */
    @SuppressLint("MissingPermission") // đã kiểm tra quyền ngay bên dưới
    public static boolean showSyncDone(Context context, int count) {
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }

        createChannel(context); // Worker có thể chạy khi app vừa được khởi động lại, nên đảm bảo kênh tồn tại

        Intent openApp = new Intent(context, MainActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentIntent = PendingIntent.getActivity(
                context, 0, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_notify_sync)
                .setContentTitle(context.getString(R.string.notif_sync_title))
                .setContentText(context.getString(R.string.notif_sync_text, count))
                .setContentIntent(contentIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build();

        NotificationManagerCompat.from(context).notify(SYNC_DONE_ID, notification);
        return true;
    }
}
