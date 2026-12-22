package com.example.postsync.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.postsync.data.Post;
import com.example.postsync.data.PostRepository;
import com.example.postsync.data.ServiceLocator;
import com.example.postsync.util.AppExecutors;
import com.example.postsync.util.ErrorMapper;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Gộp hai nguồn: danh sách trong Room (offline-first) và kết quả lần làm mới gần nhất từ mạng,
 * thành một UiState duy nhất cho màn hình.
 */
public class PostListViewModel extends AndroidViewModel {

    /** Kết quả lần gọi mạng gần nhất. */
    private static final class RefreshState {
        enum Status {LOADING, IDLE, ERROR}

        final Status status;
        @Nullable
        final String message;
        /** Số bài vừa tải về, dùng để tránh chớp "danh sách trống" trước khi Room kịp phát dữ liệu mới. */
        final int fetchedCount;

        private RefreshState(Status status, @Nullable String message, int fetchedCount) {
            this.status = status;
            this.message = message;
            this.fetchedCount = fetchedCount;
        }

        static RefreshState loading() {
            return new RefreshState(Status.LOADING, null, 0);
        }

        static RefreshState idle(int fetchedCount) {
            return new RefreshState(Status.IDLE, null, fetchedCount);
        }

        static RefreshState error(String message) {
            return new RefreshState(Status.ERROR, message, 0);
        }
    }

    private final Application app;
    private final PostRepository repository;
    private final AtomicBoolean inFlight = new AtomicBoolean(false);
    private final MutableLiveData<RefreshState> refreshState =
            new MutableLiveData<>(RefreshState.loading());
    private final MediatorLiveData<UiState> uiState = new MediatorLiveData<>();

    /** Dữ liệu Room phát gần nhất; null nghĩa là Room chưa trả lời lần nào. */
    @Nullable
    private List<Post> cached;

    public PostListViewModel(@NonNull Application application) {
        super(application);
        this.app = application;
        this.repository = ServiceLocator.repository(application);

        uiState.addSource(repository.observePosts(), posts -> {
            cached = posts;
            recompute();
        });
        uiState.addSource(refreshState, state -> recompute());

        refresh();
    }

    public LiveData<UiState> getUiState() {
        return uiState;
    }

    /** Gọi mạng để làm mới Room. Gọi từ luồng chính (nút Thử lại, kéo để làm mới, lúc khởi tạo). */
    public void refresh() {
        if (!inFlight.compareAndSet(false, true)) {
            return; // đang có một lần làm mới chạy rồi
        }
        refreshState.setValue(RefreshState.loading());

        AppExecutors.io().execute(() -> {
            RefreshState result;
            try {
                int count = repository.refreshBlocking();
                result = RefreshState.idle(count);
            } catch (Exception e) {
                result = RefreshState.error(ErrorMapper.toMessage(app, e));
            }
            inFlight.set(false);
            refreshState.postValue(result);
        });
    }

    private void recompute() {
        List<Post> posts = cached;
        RefreshState state = refreshState.getValue();

        if (posts == null || state == null) {
            uiState.setValue(UiState.loading());
            return;
        }

        boolean loading = state.status == RefreshState.Status.LOADING;
        boolean failed = state.status == RefreshState.Status.ERROR;

        if (posts.isEmpty()) {
            boolean waitingForRoom = state.status == RefreshState.Status.IDLE && state.fetchedCount > 0;
            if (loading || waitingForRoom) {
                uiState.setValue(UiState.loading());                 // trạng thái 1: đang tải
            } else if (failed) {
                uiState.setValue(UiState.error(state.message));      // trạng thái 3: lỗi + nút Thử lại
            } else {
                uiState.setValue(UiState.success(posts, false, false, null)); // server trả về danh sách rỗng
            }
        } else {
            // trạng thái 2: có dữ liệu. Nếu lần làm mới lỗi thì vẫn cho xem dữ liệu cũ (offline-first).
            uiState.setValue(UiState.success(posts, failed, loading, failed ? state.message : null));
        }
    }
}
