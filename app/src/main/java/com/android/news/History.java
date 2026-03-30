package com.android.news;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.android.news.adapter.NewListAdapter;
import com.android.news.db.HistoryDbHelpter;
import com.android.news.entity.HistoryInfo;
import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.android.news.tools.ToastUtils;


public class History extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NewListAdapter mNewListAdapter;
    private List<NewInfo.ResultDTO.DataDTO> item = new ArrayList<>();
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        
        //初始化SharedPreferences
        sharedPreferences = getSharedPreferences("user_info", Context.MODE_PRIVATE);
        String username = sharedPreferences.getString("username", null);

        //初始化控件
        recyclerView = findViewById(R.id.recyclerView);
        //初始化适配器
        mNewListAdapter = new NewListAdapter(this);
        //设置适配器
        recyclerView.setAdapter(mNewListAdapter);
        //获取数据，传入当前登录用户名
        List<HistoryInfo> historyInfos = HistoryDbHelpter.getInstance(History.this).queryHistoryListData(username);
         
        //设置数据
        Gson gson = new Gson();
        for (int i = 0; i < historyInfos.size(); i++) {
            item.add(gson.fromJson(historyInfos.get(i).getNew_json(),NewInfo.ResultDTO.DataDTO.class));
        }
        mNewListAdapter.setListData(item);
        //recyclerView设置点击事件
        mNewListAdapter.setMyOnItemClickListener(new NewListAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(NewInfo.ResultDTO.DataDTO item, int position) {
                //跳转到详情页
                Intent intent = new Intent(History.this, NewItemDetailsActivity.class);
                intent.putExtra("item",item);
                startActivity(intent);

            }
        });
        //长按删除历史记录条目
        mNewListAdapter.setOnItemLongClickListener(new NewListAdapter.OnItemLongClickListener() {
            @Override
            public void onItemLongClick(NewInfo.ResultDTO.DataDTO item, int position) {
                showDeleteDialog(item,position);
            }
        });

        findViewById(R.id.toolbar).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //销毁返回
                finish();
            }
        });
    }

    private void showDeleteDialog(NewInfo.ResultDTO.DataDTO item, int position) {
        // 使用LayoutInflater加载自定义布局
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_delete, null);

        // 获取控件
        TextView messageTextView = dialogView.findViewById(R.id.dialog_message);
        Button cancelButton = dialogView.findViewById(R.id.dialog_cancel_button);
        Button deleteAllButton = dialogView.findViewById(R.id.dialog_delete_all_button);
        Button confirmButton = dialogView.findViewById(R.id.dialog_confirm_button);

        // 设置消息文本
        messageTextView.setText("确定删除这条新闻吗？");

        // 创建自定义对话框
        Dialog dialog = new Dialog(History.this);
        dialog.setContentView(dialogView);
        Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawableResource(android.R.color.transparent);
        dialog.show();

        // 设置取消按钮事件
        cancelButton.setOnClickListener(v -> dialog.dismiss());

        // 设置全部删除按钮事件
        deleteAllButton.setOnClickListener(v -> {
            // 修改对话框消息，确认用户是否真的要删除所有历史记录
            messageTextView.setText("确定删除所有历史记录吗？");
            
                // 获取当前用户
                String username = sharedPreferences.getString("username", null);
                
                // 删除该用户的所有历史记录
                HistoryDbHelpter dbHelper = HistoryDbHelpter.getInstance(History.this);
                int deletedRows = dbHelper.deleteAllHistoryByUsername(username);
                
                // 清空本地数据并更新UI
                if (deletedRows > 0) {
                    // 清空适配器数据
                    mNewListAdapter.setListData(new ArrayList<>());
                    // 通知适配器数据已更新
                    mNewListAdapter.notifyDataSetChanged();
                    ToastUtils.showCustomToast(History.this, "已删除" + deletedRows + "条历史记录");
                } else if (deletedRows == 0) {
                    ToastUtils.showCustomToast(History.this, "没有历史记录可删除");
                } else {
                    ToastUtils.showCustomToast(History.this, "删除失败!");
                }
                dialog.dismiss();
            });


        // 设置确认按钮事件（单条删除）
        confirmButton.setOnClickListener(v -> {
            // 获取当前用户
            String username = sharedPreferences.getString("username", null);

            // 删除数据库记录，传入当前登录用户名
            HistoryDbHelpter dbHelper = HistoryDbHelpter.getInstance(History.this);
            int deletedRows = dbHelper.deleteByUniquekey(item.getUniquekey(), username);

            // 删除本地数据并更新UI
            if (deletedRows > 0) {
                List<NewInfo.ResultDTO.DataDTO> dataList = mNewListAdapter.getDataList();
                if (dataList != null && position < dataList.size()) {
                    dataList.remove(position);
                    mNewListAdapter.notifyItemRemoved(position);
                    mNewListAdapter.notifyItemRangeChanged(position, dataList.size() - position);
                }
                ToastUtils.showCustomToast(History.this,"删除成功");
            } else {
                ToastUtils.showCustomToast(History.this,"删除失败!");
            }
            dialog.dismiss();
        });
    }
    }

