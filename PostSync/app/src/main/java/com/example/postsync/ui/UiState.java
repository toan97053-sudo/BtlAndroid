package com.example.postsync.ui;

import androidx.annotation.Nullable;

import com.example.postsync.data.Post;

import java.util.Collections;
import java.util.List;

/** Trạng thái màn hình danh sách. Giao diện chỉ việc vẽ theo đối tượng này. */
public final class UiState {

    /** Ba trạng thái theo yêu cầu đề bài. */
    public enum Status {LOADING, SUCCESS, ERROR}

    public final Status status;
    public final List<Post> posts;
    /** Thông báo lỗi (ERROR) hoặc lý do không làm mới được (SUCCESS + stale). */
    @Nullable
    public final String message;
    /** true: đang hiển thị dữ liệu cũ trong Room vì lần làm mới gần nhất bị lỗi. */
    public final boolean stale;
    /** true: đang làm mới ngầm, hiện vòng xoay của SwipeRefreshLayout. */
    public final boolean refreshing;

    private UiState(Status status, List<Post> posts, @Nullable String message,
                    boolean stale, boolean refreshing) {
        this.status = status;
        this.posts = posts;
        this.message = message;
        this.stale = stale;
        this.refreshing = refreshing;
    }

    public static UiState loading() {
        return new UiState(Status.LOADING, Collections.<Post>emptyList(), null, false, false);
    }

    public static UiState error(String message) {
        return new UiState(Status.ERROR, Collections.<Post>emptyList(), message, false, false);
    }

    public static UiState success(List<Post> posts, boolean stale, boolean refreshing,
                                  @Nullable String message) {
        return new UiState(Status.SUCCESS, posts, message, stale, refreshing);
    }
}
