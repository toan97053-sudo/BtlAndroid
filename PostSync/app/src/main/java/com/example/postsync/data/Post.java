package com.example.postsync.data;

import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.util.Objects;

/**
 * Một bài viết. Dùng chung cho cả Retrofit/Gson (tên trường khớp JSON của API)
 * và Room (bảng "posts" làm cache offline).
 */
@Entity(tableName = "posts")
public class Post {

    @PrimaryKey
    public int id;
    public int userId;
    @Nullable
    public String title;
    @Nullable
    public String body;

    /** Constructor rỗng cho Room và Gson. */
    public Post() {
    }

    @Ignore
    public Post(int userId, int id, @Nullable String title, @Nullable String body) {
        this.userId = userId;
        this.id = id;
        this.title = title;
        this.body = body;
    }

    /** So sánh nội dung để DiffUtil biết dòng nào cần vẽ lại. */
    public boolean sameContentAs(Post other) {
        return id == other.id
                && userId == other.userId
                && Objects.equals(title, other.title)
                && Objects.equals(body, other.body);
    }
}
