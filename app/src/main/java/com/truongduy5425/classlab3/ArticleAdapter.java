package com.truongduy5425.classlab3;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.squareup.picasso.Picasso;

import java.util.List;

public class ArticleAdapter extends RecyclerView.Adapter<ArticleAdapter.VH> {

    private final List<Article> items;
    private final Context ctx;

    public ArticleAdapter(Context ctx, List<Article> items) {
        this.items = items;
        this.ctx = ctx;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.article_disp_tpl, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Article a = items.get(position);
        holder.title.setText(a.getArticle_title());
        holder.description.setText(a.getArticle_description());
        // Picasso load remote image (fit/centerCrop)
        Picasso.get()
                .load(a.getArticle_image())
                .placeholder(android.R.drawable.progress_indeterminate_horizontal)
                .error(android.R.drawable.ic_menu_report_image)
                .fit()
                .centerCrop()
                .into(holder.image);

        holder.itemView.setOnClickListener(v -> {
            Intent i = new Intent(ctx, ViewArticleActivity.class);
            // pass article as JSON
            String json = new Gson().toJson(a);
            i.putExtra("article_json", json);
            ctx.startActivity(i);
        });
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView image;
        TextView title, description;

        VH(@NonNull View v) {
            super(v);
            image = v.findViewById(R.id.tpl_image);
            title = v.findViewById(R.id.tpl_title);
            description = v.findViewById(R.id.tpl_desc);
        }
    }
}
