package com.example.postsync.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.postsync.R;
import com.example.postsync.data.Post;
import com.example.postsync.work.SyncScheduler;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.Collections;

public class MainActivity extends AppCompatActivity {

    private PostListViewModel viewModel;
    private PostAdapter adapter;

    private View root;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView recycler;
    private ProgressBar progress;
    private View errorGroup;
    private TextView txtError;
    private TextView txtEmpty;
    private TextView txtBanner;
    private ExtendedFloatingActionButton fabCreate;

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted) {
                    Snackbar.make(root, R.string.notif_permission_denied, Snackbar.LENGTH_LONG)
                            .setAnchorView(fabCreate)
                            .show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        root = findViewById(R.id.root);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        recycler = findViewById(R.id.recycler);
        progress = findViewById(R.id.progress);
        errorGroup = findViewById(R.id.errorGroup);
        txtError = findViewById(R.id.txtError);
        txtEmpty = findViewById(R.id.txtEmpty);
        txtBanner = findViewById(R.id.txtBanner);
        fabCreate = findViewById(R.id.fabCreate);

        setupList();

        viewModel = new ViewModelProvider(this).get(PostListViewModel.class);
        viewModel.getUiState().observe(this, this::render);

        // Kéo để làm mới
        swipeRefresh.setOnRefreshListener(() -> viewModel.refresh());
        // Nút Thử lại ở trạng thái lỗi
        findViewById(R.id.btnRetry).setOnClickListener(v -> viewModel.refresh());
        // Mở màn hình tạo bài viết (POST)
        fabCreate.setOnClickListener(v -> startActivity(new Intent(this, CreatePostActivity.class)));

        askNotificationPermission();
    }

    private void setupList() {
        adapter = new PostAdapter(post -> startActivity(PostDetailActivity.intent(this, post.id)));
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        // Có bài mới ở đầu danh sách (ví dụ vừa tạo bài) thì cuộn lên để người dùng thấy ngay.
        adapter.registerAdapterDataObserver(new RecyclerView.AdapterDataObserver() {
            @Override
            public void onItemRangeInserted(int positionStart, int itemCount) {
                if (positionStart == 0) {
                    recycler.scrollToPosition(0);
                }
            }
        });

        // SwipeRefreshLayout chỉ có con trực tiếp là FrameLayout nên phải chỉ cho nó biết RecyclerView có đang cuộn không.
        swipeRefresh.setOnChildScrollUpCallback((parent, child) -> recycler.canScrollVertically(-1));
    }

    /** Vẽ giao diện theo UiState: LOADING / SUCCESS / ERROR. */
    private void render(UiState state) {
        boolean success = state.status == UiState.Status.SUCCESS;

        progress.setVisibility(state.status == UiState.Status.LOADING ? View.VISIBLE : View.GONE);
        errorGroup.setVisibility(state.status == UiState.Status.ERROR ? View.VISIBLE : View.GONE);
        recycler.setVisibility(success ? View.VISIBLE : View.GONE);
        txtEmpty.setVisibility(success && state.posts.isEmpty() ? View.VISIBLE : View.GONE);
        swipeRefresh.setRefreshing(state.refreshing);

        if (state.status == UiState.Status.ERROR) {
            txtError.setText(state.message);
        }

        boolean showBanner = success && state.stale;
        txtBanner.setVisibility(showBanner ? View.VISIBLE : View.GONE);
        if (showBanner) {
            txtBanner.setText(getString(R.string.banner_offline, state.message));
        }

        adapter.submitList(success ? state.posts : Collections.<Post>emptyList());
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_sync_now) {
            SyncScheduler.syncNow(this);
            Snackbar.make(root, R.string.sync_scheduled, Snackbar.LENGTH_LONG)
                    .setAnchorView(fabCreate)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
