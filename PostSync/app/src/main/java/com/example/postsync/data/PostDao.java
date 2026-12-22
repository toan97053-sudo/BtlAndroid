package com.example.postsync.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface PostDao {

    /** Room tự phát dữ liệu mới mỗi khi bảng thay đổi, nên giao diện luôn khớp với cache. */
    @Query("SELECT * FROM posts ORDER BY id DESC")
    LiveData<List<Post>> observeAll();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<Post> posts);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(Post post);

    @Query("SELECT * FROM posts WHERE id = :id LIMIT 1")
    Post findById(int id);

    @Query("SELECT COALESCE(MAX(id), 0) FROM posts")
    int maxId();

    @Query("SELECT COUNT(*) FROM posts")
    int count();
}
