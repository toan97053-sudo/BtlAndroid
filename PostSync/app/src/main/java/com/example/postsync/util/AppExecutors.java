package com.example.postsync.util;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Luồng nền dùng cho các lệnh gọi mạng và Room từ ViewModel (không bao giờ gọi mạng trên luồng chính). */
public final class AppExecutors {

    private static final ExecutorService IO = Executors.newFixedThreadPool(2);

    private AppExecutors() {
    }

    public static Executor io() {
        return IO;
    }
}
