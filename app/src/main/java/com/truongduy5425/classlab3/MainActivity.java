package com.truongduy5425.classlab3;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;

import java.io.IOException;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    private static final String JSON_URL = "https://raw.githubusercontent.com/thanhdnh/json/main/products.json";
    private RecyclerView rv;
    private ProgressBar progressBar;
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rv = findViewById(R.id.rvArticles);
        progressBar = findViewById(R.id.progressMain);
        rv.setLayoutManager(new LinearLayoutManager(this));

        fetchArticles();
    }

    private void fetchArticles() {
        progressBar.setVisibility(View.VISIBLE);
        OkHttpClient client = new OkHttpClient();
        Request req = new Request.Builder().url(JSON_URL).build();
        client.newCall(req).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(MainActivity.this, "Failed to load data", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful() || response.body() == null) {
                    mainHandler.post(() -> {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(MainActivity.this, "Empty response", Toast.LENGTH_SHORT).show();
                    });
                    return;
                }
                String body = response.body().string();
                List<Article> list = ArticleData.fromJson(body);
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    if (list == null || list.isEmpty()) {
                        Toast.makeText(MainActivity.this, "No articles found", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    ArticleAdapter adapter = new ArticleAdapter(MainActivity.this, list);
                    rv.setAdapter(adapter);
                });
            }
        });
    }
}
