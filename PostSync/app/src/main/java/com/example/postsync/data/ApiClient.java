package com.example.postsync.data;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/** Tạo đối tượng Retrofit dùng chung cho toàn ứng dụng. */
public final class ApiClient {

    public static final String BASE_URL = "https://jsonplaceholder.typicode.com/";

    private ApiClient() {
    }

    public static PostApi create() {
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build();

        return new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(PostApi.class);
    }
}
