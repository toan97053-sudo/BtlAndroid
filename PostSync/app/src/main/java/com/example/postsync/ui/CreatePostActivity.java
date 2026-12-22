package com.example.postsync.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.postsync.R;
import com.example.postsync.data.NewPost;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class CreatePostActivity extends AppCompatActivity {

    private CreatePostViewModel viewModel;

    private View root;
    private TextInputLayout layoutTitle;
    private TextInputLayout layoutBody;
    private TextInputLayout layoutUser;
    private TextInputEditText edtTitle;
    private TextInputEditText edtBody;
    private TextInputEditText edtUser;
    private Button btnSubmit;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_post);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        root = findViewById(R.id.root);
        layoutTitle = findViewById(R.id.layoutTitle);
        layoutBody = findViewById(R.id.layoutBody);
        layoutUser = findViewById(R.id.layoutUser);
        edtTitle = findViewById(R.id.edtTitle);
        edtBody = findViewById(R.id.edtBody);
        edtUser = findViewById(R.id.edtUser);
        btnSubmit = findViewById(R.id.btnSubmit);
        progress = findViewById(R.id.progress);

        viewModel = new ViewModelProvider(this).get(CreatePostViewModel.class);
        viewModel.getState().observe(this, this::render);

        btnSubmit.setOnClickListener(v -> submit());
    }

    private void submit() {
        String title = textOf(edtTitle);
        String body = textOf(edtBody);

        layoutTitle.setError(title.isEmpty() ? getString(R.string.create_error_title) : null);
        layoutBody.setError(body.isEmpty() ? getString(R.string.create_error_body) : null);

        int userId = -1;
        try {
            userId = Integer.parseInt(textOf(edtUser));
        } catch (NumberFormatException ignored) {
            // để userId = -1 và báo lỗi bên dưới
        }
        layoutUser.setError(userId > 0 ? null : getString(R.string.create_error_user));

        if (title.isEmpty() || body.isEmpty() || userId <= 0) {
            return;
        }
        viewModel.submit(new NewPost(title, body, userId));
    }

    private void render(CreatePostViewModel.CreateState state) {
        boolean sending = state.status == CreatePostViewModel.CreateState.Status.SENDING;
        progress.setVisibility(sending ? View.VISIBLE : View.GONE);
        btnSubmit.setEnabled(!sending);

        switch (state.status) {
            case SUCCESS:
                Toast.makeText(this, getString(R.string.create_success, state.serverId),
                        Toast.LENGTH_LONG).show();
                finish(); // quay về danh sách, bài mới đã nằm trong Room nên hiện ở đầu danh sách
                break;
            case ERROR:
                Snackbar.make(root, String.valueOf(state.message), Snackbar.LENGTH_INDEFINITE)
                        .setAction(R.string.action_retry, v -> submit())
                        .show();
                viewModel.consumeError();
                break;
            default:
                break;
        }
    }

    private static String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}
