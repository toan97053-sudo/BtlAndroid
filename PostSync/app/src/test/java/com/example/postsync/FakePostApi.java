package com.example.postsync;

import com.example.postsync.data.NewPost;
import com.example.postsync.data.Post;
import com.example.postsync.data.PostApi;

import java.util.List;

import retrofit2.Call;

/** API giả cho test: trả về đúng "cuộc gọi" mà test chuẩn bị sẵn, không đụng tới mạng thật. */
class FakePostApi implements PostApi {

    private final Call<List<Post>> postsCall;

    FakePostApi(Call<List<Post>> postsCall) {
        this.postsCall = postsCall;
    }

    @Override
    public Call<List<Post>> getPosts() {
        return postsCall;
    }

    @Override
    public Call<Post> getPost(int id) {
        throw new UnsupportedOperationException("không dùng trong test này");
    }

    @Override
    public Call<Post> createPost(NewPost post) {
        throw new UnsupportedOperationException("không dùng trong test này");
    }
}
