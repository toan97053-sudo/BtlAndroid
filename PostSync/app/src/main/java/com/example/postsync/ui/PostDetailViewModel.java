package com.example.postsync.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.postsync.data.Post;
import com.example.postsync.data.PostRepository;
import com.example.postsync.data.ServiceLocator;
import com.example.postsync.util.AppExecutors;
import com.example.postsync.util.ErrorMapper;

public class PostDetailViewModel extends AndroidViewModel {

    public static final class DetailState {
        public enum Status {LOADING, SUCCESS, ERROR}

        public final Status status;
        @Nullable
        public final Post post;
        /** true: không gọi được mạng nên đang hiển thị bản đã lưu trong Room. */
        public final boolean fromCache;
        @Nullable
        public final String message;

        private DetailState(Status status, @Nullable Post post, boolean fromCache, @Nullable String message) {
            this.status = status;
            this.post = post;
            this.fromCache = fromCache;
            this.message = message;
        }

        static DetailState loading() {
            return new DetailState(Status.LOADING, null, false, null);
        }

        static DetailState success(Post post, boolean fromCache) {
            return new DetailState(Status.SUCCESS, post, fromCache, null);
        }

        static DetailState error(String message) {
            return new DetailState(Status.ERROR, null, false, message);
        }
    }

    private final Application app;
    private final PostRepository repository;
    private final MutableLiveData<DetailState> state = new MutableLiveData<>();

    public PostDetailViewModel(@NonNull Application application) {
        super(application);
        this.app = application;
        this.repository = ServiceLocator.repository(application);
    }

    public LiveData<DetailState> getState() {
        return state;
    }

    /** Gọi GET /posts/{id}. Nếu lỗi mạng mà trong Room đã có bài này thì hiển thị bản đã lưu. */
    public void load(int id) {
        state.setValue(DetailState.loading());

        AppExecutors.io().execute(() -> {
            try {
                Post post = repository.fetchPostBlocking(id);
                state.postValue(DetailState.success(post, false));
            } catch (Exception e) {
                Post cached = repository.getCachedPost(id);
                if (cached != null) {
                    state.postValue(DetailState.success(cached, true));
                } else {
                    state.postValue(DetailState.error(ErrorMapper.toMessage(app, e)));
                }
            }
        });
    }
}
