package com.android.news.search;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.android.news.NewInfo;
import com.android.news.NewItemDetailsActivity;
import com.android.news.R;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.news.adapter.NewListAdapter;
import com.google.gson.Gson;
import org.jetbrains.annotations.NotNull;
import java.io.IOException;
import java.util.List;

import com.android.news.tools.ToastUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class SearchActivity extends AppCompatActivity {
    private RecyclerView rvResults;
    private NewListAdapter adapter;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        // 绑定控件
        rvResults = findViewById(R.id.rv_results);
        progressBar = findViewById(R.id.progress_bar);

        // 初始化适配器
        adapter = new NewListAdapter(this);
        rvResults.setLayoutManager(new LinearLayoutManager(this));
        rvResults.setAdapter(adapter);
        //返回
        findViewById(R.id.toolbar).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //销毁返回
                finish();
            }
        });

        adapter.setMyOnItemClickListener(new NewListAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(NewInfo.ResultDTO.DataDTO item, int position) {
                //跳转到详情页
                Intent intent = new Intent(SearchActivity.this, NewItemDetailsActivity.class);
                intent.putExtra("item", item);
                startActivity(intent);
            }
        });

        // 获取关键词并搜索
        String keywords = getIntent().getStringExtra("keywords");
        if (keywords != null && !keywords.isEmpty()) {
            performSearch(keywords);
        } else {
            ToastUtils.showCustomToast(SearchActivity.this,"未获取到搜索关键词");
            finish();
        }
    }

    private void performSearch(String keywords) {
        progressBar.setVisibility(View.VISIBLE);
        OkHttpClient client = new OkHttpClient();

        // 构建请求URL
        String encodedKeywords = Uri.encode(keywords);
        String url = "http://nezha.sytes.net:3000/search-news?keywords=" + encodedKeywords;

        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NotNull Call call, @NotNull IOException e) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    ToastUtils.showCustomToast(SearchActivity.this, "网络连接失败");
                });
            }

            @Override
            public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {
                if (!response.isSuccessful()) {
                    runOnUiThread(() -> {
                        progressBar.setVisibility(View.GONE);
                        ToastUtils.showCustomToast(SearchActivity.this, "服务器响应错误: " + response.code());
                    });
                    return;
                }

                String json = response.body().string();
                NewInfo result = new Gson().fromJson(json, NewInfo.class);

                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    if (result != null && result.getError_code() == 0) {
                        updateResults(result.getResult().getData());
                    } else {
                        String errorMsg = (result != null) ? result.getReason() : "数据解析失败";
                        ToastUtils.showCustomToast(SearchActivity.this, errorMsg);
                    }
                });
            }
        });
    }

    private void updateResults(List<NewInfo.ResultDTO.DataDTO> results) {
        if (results.isEmpty()) {
            ToastUtils.showCustomToast(SearchActivity.this, "未找到相关新闻");
        }
        adapter.setListData(results);
    }
}