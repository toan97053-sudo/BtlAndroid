package com.example.postsync.util;

import android.content.Context;

import com.example.postsync.R;
import com.example.postsync.data.HttpStatusException;

import java.io.IOException;

/** Đổi ngoại lệ kỹ thuật thành câu thông báo dễ hiểu cho người dùng. */
public final class ErrorMapper {

    private ErrorMapper() {
    }

    public static String toMessage(Context context, Throwable error) {
        if (error instanceof HttpStatusException) {
            return context.getString(R.string.error_http, ((HttpStatusException) error).code);
        }
        if (error instanceof IOException) {
            // UnknownHostException, SocketTimeoutException, ConnectException... đều là lỗi kết nối
            return context.getString(R.string.error_network);
        }
        return context.getString(R.string.error_unknown);
    }
}
