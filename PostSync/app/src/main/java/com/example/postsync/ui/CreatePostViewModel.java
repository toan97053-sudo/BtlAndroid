package com.example.postsync.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.postsync.data.NewPost;
import com.example.postsync.data.Post;
import com.example.postsync.data.PostRepository;
import com.example.postsync.data.ServiceLocator;
import com.example.postsync.util.AppExecutors;
import com.example.postsync.util.ErrorMapper;

public class CreatePostViewModel extends AndroidViewModel {

    public static final class CreateState {
        public enum Status {IDLE, SENDING, SUCCESS, ERROR}

        public final Status status;
        /** id mà server trả về sau khi POST (JSONPlaceholder luôn trả 101). */
        public final int serverId;
        @Nullable
        public final String message;

        private CreateState(Status status, int serverId, @Nullable String message) {
            this.status = status;
            this.serverId = serverId;
            this.message = message;
        }

        static CreateState idle() {
            return new CreateState(Status.IDLE, 0, null);
        }

        static CreateState sending() {
            return new CreateState(Status.SENDING, 0, null);
        }

        static CreateState success(int serverId) {
            return new CreateState(Status.SUCCESS, serverId, null);
        }

        static CreateState error(String message) {
            return new CreateState(Status.ERROR, 0, message);
        }
    }

    private final Application app;
    private final PostRepository repository;
    private final MutableLiveData<CreateState> state = new MutableLiveData<>(CreateState.idle());

    public CreatePostViewModel(@NonNull Application application) {
        super(application);
        this.app = application;
        this.repository = ServiceLocator.repository(application);
    }

    public LiveData<CreateState> getState() {
        return state;
    }

    public void submit(NewPost request) {
        CreateState current = state.getValue();
        if (current != null && current.status == CreateState.Status.SENDING) {
            return; // tránh bấm hai lần liên tiếp
        }
        state.setValue(CreateState.sending());

        AppExecutors.io().execute(() -> {
            try {
                Post created = repository.createPostBlocking(request);
                state.postValue(CreateState.success(created.id));
            } catch (Exception e) {
                state.postValue(CreateState.error(ErrorMapper.toMessage(app, e)));
            }
        });
    }

    /** Gọi sau khi đã hiện thông báo lỗi để xoay màn hình không hiện lại lần nữa. */
    public void consumeError() {
        CreateState current = state.getValue();
        if (current != null && current.status == CreateState.Status.ERROR) {
            state.setValue(CreateState.idle());
        }
    }
}
