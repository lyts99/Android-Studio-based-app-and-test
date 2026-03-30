package com.android.news;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.android.news.adapter.NewListAdapter;
import com.android.news.db.HistoryDbHelpter;
import com.android.news.tools.ToastUtils;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;


public class NewsTabfragment extends Fragment {
    private static final String ARG_PARAM = "title";
    private static final String BASE_URL = "http://nezha.sytes.net:3000/get-news?type=";
    private String title;
    private View rootView;
    private RecyclerView mRecyclerView;
    private NewListAdapter mNewListAdapter;
    private final Handler handler = new Handler(Objects.requireNonNull(Looper.myLooper())) {
        @Override
        public void handleMessage(@NonNull Message msg) {
            super.handleMessage(msg);
            if (msg.what == 200) {
                String data = (String) msg.obj;
                NewInfo newInfo = new Gson().fromJson(data, NewInfo.class);
                if (newInfo != null && newInfo.getError_code() == 0) {
                    if (null != mNewListAdapter) {
                        mNewListAdapter.setListData(newInfo.getResult().getData());
                    }
                } else {
                   ToastUtils.showCustomToast(getActivity(),"获取数据失败,稍后再试");
                }
            }
        }
    };

    public NewsTabfragment() {

    }

    public static NewsTabfragment newInstance(String param) {
        NewsTabfragment fragment = new NewsTabfragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM, param);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            title = getArguments().getString(ARG_PARAM);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        rootView = inflater.inflate(R.layout.fragment_news_tabfragment, container, false);
        //初始化控件
        mRecyclerView = rootView.findViewById(R.id.recyclerView);
        return rootView;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        //初始化recyclerView的适配器
        mNewListAdapter = new NewListAdapter(getActivity());
        //设置recyclerView的adapter
        mRecyclerView.setAdapter(mNewListAdapter);
        //获取网络数据
        getHttpData();

        //item点击事件
        mNewListAdapter.setMyOnItemClickListener(new NewListAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(NewInfo.ResultDTO.DataDTO item, int position) {
                //跳转到详情页
                Intent intent = new Intent(getActivity(), NewItemDetailsActivity.class);
                intent.putExtra("item", item);
                startActivity(intent);
            }
        });

    }
    private void getHttpData() {
        OkHttpClient client = new OkHttpClient();
        //构建request对象
        Request request = new Request.Builder()
                .url(BASE_URL + title)//获取每个fragment对应的标题链接
                .get()
                .build();
        //okHttpClient --> request
        Call call = client.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                //Log.d("hello","fail");
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {

                //获取数据
                assert response.body() != null;
                String data = response.body().string();
                Message message = new Message();
                message.what = 200;
                message.obj = data;
                handler.sendMessage(message);
            }
        });
    }
}