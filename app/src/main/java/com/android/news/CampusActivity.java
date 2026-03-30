package com.android.news;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CampusActivity extends AppCompatActivity {

    private RecyclerView recyclerView;

    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;
    private int currentPage = 1;
    private boolean isLoading = false;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_campus);

        Button loginButton = findViewById(R.id.login_button);
        Button backToNewsButton = findViewById(R.id.back_to_news_button);
        // 设置按钮点击事件
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 你需要跳转的网址
                String url = "https://sso.scnu.edu.cn/AccountService/user/login.html;jsessionid=AEBBF4716C528B595993EC264F1E68F0";  // 替换为你的校园认证网 URL

                // 创建一个 Intent，打开浏览器
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(intent);
            }
        });
        // 设置返回新闻页面按钮点击事件
        backToNewsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 启动 MainActivity 并返回
                Intent intent = new Intent(CampusActivity.this, MainActivity.class);
                // 如果已经存在 MainActivity，则清除 CampusActivity 和 MainActivity 之间的所有中间页面
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish(); // 结束当前页面
            }
        });

    }
}
