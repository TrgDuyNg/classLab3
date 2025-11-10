package com.truongduy5425.classlab3;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.ProgressBar;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class Downloader {
    public static String cached_file_path = "";

    public static File downloadFile(String url, File cachedDir) {
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) return null;

            String contentType = response.header("Content-Type", "");
            String extension = getExtensionFromMyType(contentType);
            File out = File.createTempFile("downloaded_file", extension, cachedDir);

            try (InputStream is = response.body().byteStream();
                 FileOutputStream fos = new FileOutputStream(out)) {
                byte[] buffer = new byte[8 * 1024];
                int len;
                while ((len = is.read(buffer)) != -1) {
                    fos.write(buffer, 0, len);
                }
                fos.flush();
            }
            cached_file_path = out.getAbsolutePath();
            return out;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Download with progress. mainHandler is used to post progress updates to the UI thread.
     * - inputurl: remote URL
     * - mainHandler: e.g. new Handler(Looper.getMainLooper())
     * - context: to get cache dir
     * - where2store: target directory (can be context.getCacheDir())
     * - progressBar: ProgressBar to update (determinate)
     * - imageView: optional ImageView to set the downloaded file (if an image)
     */
    public static void downloadWithProgress(String inputurl, Handler mainHandler, Context context, File where2store, ProgressBar progressBar, ImageView imageView) {
        new Thread(() -> {
            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder().url(inputurl).build();
            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    postToMain(mainHandler, () -> {
                        if (progressBar != null) progressBar.setIndeterminate(false);
                    });
                    return;
                }

                long contentLength = response.body().contentLength();
                InputStream is = response.body().byteStream();
                String contentType = response.header("Content-Type", "");
                String extension = getExtensionFromMyType(contentType);
                File out = File.createTempFile("downloaded_file", extension, where2store);

                try (FileOutputStream fos = new FileOutputStream(out)) {
                    byte[] buffer = new byte[8 * 1024];
                    long total = 0;
                    int read;
                    while ((read = is.read(buffer)) != -1) {
                        fos.write(buffer, 0, read);
                        total += read;
                        final int progress = (contentLength > 0) ? (int) ((total * 100) / contentLength) : -1;
                        postToMain(mainHandler, () -> {
                            if (progressBar != null) {
                                if (progress >= 0) {
                                    progressBar.setIndeterminate(false);
                                    progressBar.setMax(100);
                                    progressBar.setProgress(progress);
                                } else {
                                    progressBar.setIndeterminate(true);
                                }
                            }
                        });
                    }
                    fos.flush();
                }

                cached_file_path = out.getAbsolutePath();

                postToMain(mainHandler, () -> {
                    if (progressBar != null) progressBar.setProgress(100);
                    if (imageView != null && out.exists()) {
                        // load local file into ImageView using Picasso
                        com.squareup.picasso.Picasso.get().load(out).into(imageView);
                    }
                });

            } catch (IOException e) {
                e.printStackTrace();
                postToMain(mainHandler, () -> {
                    if (progressBar != null) progressBar.setIndeterminate(false);
                });
            }
        }).start();
    }

    private static void postToMain(Handler h, Runnable r) {
        if (h != null) h.post(r);
        else new Handler(Looper.getMainLooper()).post(r);
    }

    private static String getExtensionFromMyType(String mimeType) {
        if (mimeType == null) return "";
        mimeType = mimeType.toLowerCase();
        switch (mimeType) {
            case "image/jpeg": return ".jpg";
            case "image/png": return ".png";
            case "application/json": return ".json";
            default:
                if (mimeType.contains("jpeg")) return ".jpg";
                if (mimeType.contains("png")) return ".png";
                return "";
        }
    }
}
