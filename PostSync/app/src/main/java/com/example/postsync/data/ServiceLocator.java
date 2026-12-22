package com.example.postsync.data;

import android.content.Context;

import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

/**
 * Chỗ duy nhất tạo PostRepository. ViewModel và Worker đều lấy repository từ đây,
 * còn unit test thì thay bằng repository giả (không cần mạng thật).
 */
public final class ServiceLocator {

    private static volatile PostRepository repository;

    private ServiceLocator() {
    }

    public static PostRepository repository(Context context) {
        PostRepository result = repository;
        if (result == null) {
            synchronized (ServiceLocator.class) {
                if (repository == null) {
                    repository = new PostRepository(
                            ApiClient.create(),
                            AppDatabase.get(context).postDao());
                }
                result = repository;
            }
        }
        return result;
    }

    @VisibleForTesting
    public static void setRepository(@Nullable PostRepository testRepository) {
        repository = testRepository;
    }
}
