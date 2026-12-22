package com.example.postsync;

import static org.junit.Assert.assertEquals;
import static org.robolectric.Shadows.shadowOf;

import android.Manifest;
import android.app.Application;
import android.app.NotificationManager;
import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.work.ListenableWorker;
import androidx.work.testing.TestListenableWorkerBuilder;

import com.example.postsync.data.AppDatabase;
import com.example.postsync.data.Post;
import com.example.postsync.data.PostRepository;
import com.example.postsync.data.ServiceLocator;
import com.example.postsync.work.SyncWorker;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.IOException;
import java.util.Arrays;

import retrofit2.mock.Calls;

/**
 * Unit test cho SyncWorker bằng thư viện work-testing.
 * Dùng API giả + Room trong bộ nhớ nên test chạy được ngay trên JVM, không cần mạng hay máy ảo.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, application = Application.class)
public class SyncWorkerTest {

    private Context context;
    private AppDatabase db;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
        // Android 13+: cấp sẵn quyền POST_NOTIFICATIONS để kiểm tra thông báo
        shadowOf((Application) context).grantPermissions(Manifest.permission.POST_NOTIFICATIONS);
    }

    @After
    public void tearDown() {
        ServiceLocator.setRepository(null);
        db.close();
    }

    private void useFakeApi(FakePostApi api) {
        ServiceLocator.setRepository(new PostRepository(api, db.postDao()));
    }

    private int postedNotifications() {
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        return shadowOf(manager).size();
    }

    @Test
    public void khiCoMang_luuBaiVietVaoRoom_vaHienThongBao() throws Exception {
        useFakeApi(new FakePostApi(Calls.response(Arrays.asList(
                new Post(1, 1, "Tiêu đề 1", "Nội dung 1"),
                new Post(1, 2, "Tiêu đề 2", "Nội dung 2")))));

        SyncWorker worker = TestListenableWorkerBuilder.from(context, SyncWorker.class).build();
        ListenableWorker.Result result = worker.startWork().get();

        assertEquals(ListenableWorker.Result.success(), result);
        assertEquals(2, db.postDao().count());
        assertEquals(1, postedNotifications());
    }

    @Test
    public void khiMatMang_lanDauThuLai_khongHienThongBao() throws Exception {
        useFakeApi(new FakePostApi(Calls.failure(new IOException("không có mạng"))));

        SyncWorker worker = TestListenableWorkerBuilder.from(context, SyncWorker.class).build();
        ListenableWorker.Result result = worker.startWork().get();

        assertEquals(ListenableWorker.Result.retry(), result);
        assertEquals(0, db.postDao().count());
        assertEquals(0, postedNotifications());
    }

    @Test
    public void khiMatMang_lanThuBa_thatBai() throws Exception {
        useFakeApi(new FakePostApi(Calls.failure(new IOException("không có mạng"))));

        SyncWorker worker = TestListenableWorkerBuilder.from(context, SyncWorker.class)
                .setRunAttemptCount(SyncWorker.MAX_ATTEMPTS - 1) // đây là lần chạy thứ 3
                .build();
        ListenableWorker.Result result = worker.startWork().get();

        assertEquals(ListenableWorker.Result.failure(), result);
    }
}
