package com.example.postsync;

import static org.junit.Assert.assertEquals;

import android.app.Application;
import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.work.Configuration;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;
import androidx.work.testing.SynchronousExecutor;
import androidx.work.testing.WorkManagerTestInitHelper;

import com.example.postsync.data.AppDatabase;
import com.example.postsync.data.Post;
import com.example.postsync.data.PostRepository;
import com.example.postsync.data.ServiceLocator;
import com.example.postsync.work.SyncScheduler;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import retrofit2.mock.Calls;

/** Kiểm tra cách xếp lịch: unique work và ràng buộc mạng. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, application = Application.class)
public class SyncSchedulerTest {

    private Context context;
    private AppDatabase db;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        Configuration config = new Configuration.Builder()
                .setExecutor(new SynchronousExecutor())
                .build();
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config);

        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
    }

    @After
    public void tearDown() {
        ServiceLocator.setRepository(null);
        db.close();
    }

    private WorkInfo onlyWorkOf(String uniqueName) throws Exception {
        List<WorkInfo> infos = WorkManager.getInstance(context)
                .getWorkInfosForUniqueWork(uniqueName).get();
        assertEquals(1, infos.size());
        return infos.get(0);
    }

    @Test
    public void xepLichDinhKyHaiLan_vanChiCoMotCongViecDuyNhat() throws Exception {
        SyncScheduler.schedulePeriodic(context);
        UUID firstId = onlyWorkOf(SyncScheduler.UNIQUE_PERIODIC).getId();

        SyncScheduler.schedulePeriodic(context); // ExistingPeriodicWorkPolicy.KEEP: giữ bản cũ

        WorkInfo after = onlyWorkOf(SyncScheduler.UNIQUE_PERIODIC);
        assertEquals(firstId, after.getId());
        assertEquals(WorkInfo.State.ENQUEUED, after.getState());
    }

    @Test
    public void dongBoNgay_chiChayKhiCoMang() throws Exception {
        ServiceLocator.setRepository(new PostRepository(
                new FakePostApi(Calls.response(Collections.singletonList(new Post(1, 1, "a", "b")))),
                db.postDao()));

        SyncScheduler.syncNow(context);
        WorkInfo waiting = onlyWorkOf(SyncScheduler.UNIQUE_NOW);
        // Chưa có mạng nên công việc nằm chờ
        assertEquals(WorkInfo.State.ENQUEUED, waiting.getState());
        assertEquals(0, db.postDao().count());

        // Giả lập "mạng đã quay lại"
        WorkManagerTestInitHelper.getTestDriver(context).setAllConstraintsMet(waiting.getId());

        assertEquals(WorkInfo.State.SUCCEEDED, onlyWorkOf(SyncScheduler.UNIQUE_NOW).getState());
        assertEquals(1, db.postDao().count());
    }
}
