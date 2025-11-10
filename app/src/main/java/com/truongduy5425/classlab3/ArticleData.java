package com.truongduy5425.classlab3;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

public class ArticleData {
    public static List<Article> fromJson(String json) {
        Gson gson = new Gson();
        // JSON structure: { "articles": [ ... ] }
        Type mapType = new TypeToken<Map<String, List<Article>>>() {}.getType();
        Map<String, List<Article>> map = gson.fromJson(json, mapType);
        return map.get("articles");
    }
}
