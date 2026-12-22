package com.example.postsync.data;

/** Dữ liệu gửi lên khi tạo bài viết mới (POST /posts). Chưa có id vì id do server cấp. */
public class NewPost {

    public final String title;
    public final String body;
    public final int userId;

    public NewPost(String title, String body, int userId) {
        this.title = title;
        this.body = body;
        this.userId = userId;
    }
}
