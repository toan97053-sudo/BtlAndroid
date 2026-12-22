package com.example.postsync;

import android.app.Application;

import com.example.postsync.notify.NotificationHelper;
import com.example.postsync.work.SyncScheduler;

public class App extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationHelper.createChannel(this);
        // Unique work + KEEP: mở app bao nhiêu lần cũng chỉ có đúng một lịch đồng bộ định kỳ.
        SyncScheduler.schedulePeriodic(this);
    }
}
