package com.android.news;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.news.db.HistoryDbHelpter;
import com.google.gson.Gson;

public class NewItemDetailsActivity extends AppCompatActivity {

    private NewInfo.ResultDTO.DataDTO item;
    private WebView webView;
    private Toolbar toolbar;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_item_detail);
        item = (NewInfo.ResultDTO.DataDTO) getIntent().getSerializableExtra("item");
        webView = findViewById(R.id.webview);
        sharedPreferences = getSharedPreferences("user_info", Context.MODE_PRIVATE);

        toolbar = findViewById(R.id.toolbar);
        //设置数据
        if (null != item) {
            toolbar.setTitle(item.getTitle());
            webView.loadUrl(item.getUrl());

            //添加历史记录，使用当前登录用户名
            String username = sharedPreferences.getString("username", null);
            String jsonData = new Gson().toJson(item);
            HistoryDbHelpter.getInstance(NewItemDetailsActivity.this).addHistory(username, item.getUniquekey(), jsonData);
        }
        //toolbar返回键
        toolbar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });


    }
}