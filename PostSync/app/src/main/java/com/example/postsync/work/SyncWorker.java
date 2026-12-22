package com.example.postsync.work;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.postsync.data.PostRepository;
import com.example.postsync.data.ServiceLocator;
import com.example.postsync.notify.NotificationHelper;

import java.io.IOException;

/**
 * Đồng bộ bài viết ở nền: GET /posts, lưu vào Room, rồi báo cho người dùng.
 * Worker chạy trên luồng nền do WorkManager cấp nên được phép gọi mạng đồng bộ.
 */
public class SyncWorker extends Worker {

    /** Tổng số lần thử tối đa cho một lượt đồng bộ khi gặp lỗi mạng. */
    public static final int MAX_ATTEMPTS = 3;

    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        PostRepository repository = ServiceLocator.repository(context);

        try {
            int count = repository.refreshBlocking();
            NotificationHelper.showSyncDone(context, count);
            return Result.success();
        } catch (IOException e) {
            // Lỗi mạng/HTTP: thử lại theo backoff của WorkManager, tối đa MAX_ATTEMPTS lần.
            return getRunAttemptCount() + 1 < MAX_ATTEMPTS ? Result.retry() : Result.failure();
        } catch (RuntimeException e) {
            // Lỗi không phải do mạng (ví dụ JSON sai định dạng): thử lại cũng không ích gì.
            return Result.failure();
        }
    }
}
