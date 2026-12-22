package com.example.postsync.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.postsync.R;
import com.example.postsync.data.Post;

public class PostDetailActivity extends AppCompatActivity {

    private static final String EXTRA_POST_ID = "post_id";

    public static Intent intent(Context context, int postId) {
        Intent intent = new Intent(context, PostDetailActivity.class);
        intent.putExtra(EXTRA_POST_ID, postId);
        return intent;
    }

    private PostDetailViewModel viewModel;
    private int postId;

    private ProgressBar progress;
    private View errorGroup;
    private TextView txtError;
    private View content;
    private TextView txtTitle;
    private TextView txtMeta;
    private TextView txtBody;
    private TextView txtSource;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        postId = getIntent().getIntExtra(EXTRA_POST_ID, -1);

        progress = findViewById(R.id.progress);
        errorGroup = findViewById(R.id.errorGroup);
        txtError = findViewById(R.id.txtError);
        content = findViewById(R.id.content);
        txtTitle = findViewById(R.id.txtTitle);
        txtMeta = findViewById(R.id.txtMeta);
        txtBody = findViewById(R.id.txtBody);
        txtSource = findViewById(R.id.txtSource);

        findViewById(R.id.btnRetry).setOnClickListener(v -> viewModel.load(postId));

        viewModel = new ViewModelProvider(this).get(PostDetailViewModel.class);
        viewModel.getState().observe(this, this::render);

        // Chỉ gọi API lần đầu; khi xoay màn hình ViewModel vẫn giữ kết quả cũ.
        if (viewModel.getState().getValue() == null) {
            viewModel.load(postId);
        }
    }

    private void render(PostDetailViewModel.DetailState state) {
        progress.setVisibility(state.status == PostDetailViewModel.DetailState.Status.LOADING
                ? View.VISIBLE : View.GONE);
        errorGroup.setVisibility(state.status == PostDetailViewModel.DetailState.Status.ERROR
                ? View.VISIBLE : View.GONE);
        content.setVisibility(state.status == PostDetailViewModel.DetailState.Status.SUCCESS
                ? View.VISIBLE : View.GONE);

        if (state.status == PostDetailViewModel.DetailState.Status.ERROR) {
            txtError.setText(state.message);
        }

        if (state.status == PostDetailViewModel.DetailState.Status.SUCCESS && state.post != null) {
            Post post = state.post;
            txtTitle.setText(post.title);
            txtBody.setText(post.body);
            txtMeta.setText(getString(R.string.meta_post, post.id, post.userId));
            txtSource.setVisibility(state.fromCache ? View.VISIBLE : View.GONE);
        }
    }
}
