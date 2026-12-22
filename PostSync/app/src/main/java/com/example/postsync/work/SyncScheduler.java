package com.example.postsync.work;

import android.content.Context;

import androidx.work.BackoffPolicy;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

public final class SyncScheduler {

    /** Tên của unique work định kỳ. */
    public static final String UNIQUE_PERIODIC = "post_sync_periodic";
    /** Tên của unique work bấm "Đồng bộ ngay" (dùng để demo, vì chu kỳ tối thiểu là 15 phút). */
    public static final String UNIQUE_NOW = "post_sync_now";

    private SyncScheduler() {
    }

    /** Chỉ chạy khi có kết nối mạng. */
    private static Constraints requireNetwork() {
        return new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();
    }

    /** Đồng bộ định kỳ mỗi 15 phút (mức tối thiểu WorkManager cho phép), có ràng buộc mạng. */
    public static void schedulePeriodic(Context context) {
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                SyncWorker.class, 15, TimeUnit.MINUTES)
                .setConstraints(requireNetwork())
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build();

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_PERIODIC,
                ExistingPeriodicWorkPolicy.KEEP,
                request);
    }

    /** Đồng bộ một lần ngay khi có mạng. Nếu đang tắt mạng, công việc nằm chờ rồi tự chạy khi mạng quay lại. */
    public static void syncNow(Context context) {
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(SyncWorker.class)
                .setConstraints(requireNetwork())
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build();

        WorkManager.getInstance(context).enqueueUniqueWork(
                UNIQUE_NOW,
                ExistingWorkPolicy.KEEP,
                request);
    }
}
