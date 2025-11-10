package com.truongduy5425.classlab3;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.squareup.picasso.Picasso;

import java.io.File;

public class ViewArticleActivity extends AppCompatActivity {

    private ImageView img;
    private TextView title, desc;
    private ProgressBar progressBar;
    private Button btnDownload;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_article);

        img = findViewById(R.id.view_img);
        title = findViewById(R.id.view_title);
        desc = findViewById(R.id.view_desc);
        progressBar = findViewById(R.id.view_progress);
        btnDownload = findViewById(R.id.btn_download);

        String json = getIntent().getStringExtra("article_json");
        if (json == null) {
            Toast.makeText(this, "No article data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Article a = new Gson().fromJson(json, Article.class);
        title.setText(a.getArticle_title());
        desc.setText(a.getArticle_description());

        Picasso.get()
                .load(a.getArticle_image())
                .placeholder(android.R.drawable.progress_indeterminate_horizontal)
                .error(android.R.drawable.ic_menu_report_image)
                .fit()
                .centerCrop()
                .into(img);

        Handler uiHandler = new Handler(Looper.getMainLooper());

        btnDownload.setOnClickListener(v -> {
            progressBar.setProgress(0);
            progressBar.setVisibility(View.VISIBLE);
            // use cache dir as store
            File cache = getCacheDir();
            Downloader.downloadWithProgress(a.getArticle_image(), uiHandler, this, cache, progressBar, null);
            Toast.makeText(this, "Download started (to cache).", Toast.LENGTH_SHORT).show();
        });
    }
}
