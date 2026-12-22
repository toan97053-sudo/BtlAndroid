package com.example.postsync.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.postsync.R;
import com.example.postsync.data.Post;

public class PostAdapter extends ListAdapter<Post, PostAdapter.Holder> {

    public interface OnPostClickListener {
        void onPostClick(Post post);
    }

    private static final DiffUtil.ItemCallback<Post> DIFF = new DiffUtil.ItemCallback<Post>() {
        @Override
        public boolean areItemsTheSame(@NonNull Post oldItem, @NonNull Post newItem) {
            return oldItem.id == newItem.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull Post oldItem, @NonNull Post newItem) {
            return oldItem.sameContentAs(newItem);
        }
    };

    private final OnPostClickListener listener;

    public PostAdapter(OnPostClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_post, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Post post = getItem(position);
        holder.txtTitle.setText(post.title);
        holder.txtBody.setText(post.body);
        holder.txtMeta.setText(holder.itemView.getContext()
                .getString(R.string.meta_post, post.id, post.userId));
        holder.itemView.setOnClickListener(v -> listener.onPostClick(post));
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView txtTitle;
        final TextView txtBody;
        final TextView txtMeta;

        Holder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtBody = itemView.findViewById(R.id.txtBody);
            txtMeta = itemView.findViewById(R.id.txtMeta);
        }
    }
}
