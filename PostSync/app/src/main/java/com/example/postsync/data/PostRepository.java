package com.example.postsync.data;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import java.io.IOException;
import java.util.List;

import retrofit2.Response;

/**
 * Nguồn dữ liệu duy nhất cho cả giao diện lẫn Worker (mô hình offline-first):
 * giao diện luôn đọc từ Room; mạng chỉ dùng để làm mới Room.
 *
 * Các hàm *Blocking phải gọi trên luồng nền (ViewModel dùng AppExecutors, Worker vốn đã chạy nền).
 */
public class PostRepository {

    /** JSONPlaceholder chỉ có bài 1..100, bài tạo ở máy được đánh id từ 101 trở đi để không bị ghi đè. */
    private static final int FIRST_LOCAL_ID = 101;

    private final PostApi api;
    private final PostDao dao;

    public PostRepository(PostApi api, PostDao dao) {
        this.api = api;
        this.dao = dao;
    }

    /** Danh sách bài viết đang lưu trong Room (tự cập nhật khi Room thay đổi). */
    public LiveData<List<Post>> observePosts() {
        return dao.observeAll();
    }

    /** GET /posts, lưu vào Room. Trả về số bài viết nhận được. */
    public int refreshBlocking() throws IOException {
        List<Post> posts = bodyOrThrow(api.getPosts().execute());
        dao.upsertAll(posts);
        return posts.size();
    }

    /** GET /posts/{id}, đồng thời cập nhật bản cache của bài đó. */
    public Post fetchPostBlocking(int id) throws IOException {
        Post post = bodyOrThrow(api.getPost(id).execute());
        dao.upsert(post);
        return post;
    }

    /** Bản lưu trong Room, dùng khi mất mạng. Trả về null nếu chưa từng tải bài này. */
    @Nullable
    public Post getCachedPost(int id) {
        return dao.findById(id);
    }

    /**
     * POST /posts. JSONPlaceholder là API giả lập: nó trả về id=101 nhưng không lưu thật,
     * nên ta lưu bài vào Room với id riêng để nó hiện trong danh sách.
     * Trả về phản hồi của server (để hiển thị id server cấp).
     */
    public Post createPostBlocking(NewPost request) throws IOException {
        Post created = bodyOrThrow(api.createPost(request).execute());
        int localId = Math.max(dao.maxId(), FIRST_LOCAL_ID - 1) + 1;
        dao.upsert(new Post(request.userId, localId, request.title, request.body));
        return created;
    }

    private static <T> T bodyOrThrow(Response<T> response) throws IOException {
        if (!response.isSuccessful()) {
            throw new HttpStatusException(response.code());
        }
        T body = response.body();
        if (body == null) {
            throw new IOException("Phản hồi rỗng");
        }
        return body;
    }
}
