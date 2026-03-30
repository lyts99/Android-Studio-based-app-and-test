package com.android.news;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class AboutAppActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private ImageView ivAppLogo;
    private TextView tvUsername;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about_app);

        // 初始化视图组件
        initViews();

        // 设置工具栏
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("关于App");

        //toolbar返回键
        toolbar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        ivAppLogo = findViewById(R.id.iv_app_logo);
        tvUsername = findViewById(R.id.tv_username);
        
        // 获取当前登录用户名并显示
        sharedPreferences = getSharedPreferences("user_info", Context.MODE_PRIVATE);
        String username = sharedPreferences.getString("username", "未登录");
        tvUsername.setText("当前用户：" + username);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}