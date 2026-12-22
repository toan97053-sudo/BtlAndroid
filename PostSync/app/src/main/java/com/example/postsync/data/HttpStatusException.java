package com.example.postsync.data;

import java.io.IOException;

/** Server trả về mã lỗi HTTP (4xx, 5xx). Kế thừa IOException để Worker biết đây là lỗi có thể thử lại. */
public class HttpStatusException extends IOException {

    public final int code;

    public HttpStatusException(int code) {
        super("HTTP " + code);
        this.code = code;
    }
}
