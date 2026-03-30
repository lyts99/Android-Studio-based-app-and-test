package com.android.news.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.news.NewInfo;
import com.android.news.R;
import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class NewListAdapter extends RecyclerView.Adapter<NewListAdapter.MyHolder> {
    private List<NewInfo.ResultDTO.DataDTO> mDataDTO = new ArrayList<>();
    private Context mContext;

    public NewListAdapter(Context context) {
        mContext = context;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setListData(List<NewInfo.ResultDTO.DataDTO> list) {
        this.mDataDTO = list;
        notifyDataSetChanged();
    }
    //返回数据集合
    public List<NewInfo.ResultDTO.DataDTO> getDataList() {
        return mDataDTO; // 直接返回当前数据集合
    }

    @NonNull
    @Override
    public MyHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        //布局加载器
        @SuppressLint("InflateParams")
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.news_item, null);
        return new MyHolder(view);
    }

    //数据绑定到视图
    @Override
    public void onBindViewHolder(@NonNull MyHolder holder, @SuppressLint("RecyclerView") int position) {

        NewInfo.ResultDTO.DataDTO item = mDataDTO.get(position);
        holder.tvTitle.setText(item.getTitle()); //标题
        holder.tvSource.setText(item.getAuthor_name());//内容
        holder.tvTime.setText(item.getDate());//日期
        //图片
        Glide.with(mContext)
                .load(item.getThumbnail_pic_s02())
                //.placeholder(R.drawable.ic_placeholder)
                .error(R.mipmap.none)
                .into(holder.ivImage);
        //recyclerview点击事件
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (myOnItemClickListener != null) {
                    //执行回调
                    myOnItemClickListener.onItemClick(item, position);
                }
            }
        });

        // 修改后的长按监听器（关键修正点：返回值改为 true）
        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (myOnItemLongClickListener != null) {
                    myOnItemLongClickListener.onItemLongClick(item, position);
                    //return true; // 关键修正：消费事件，阻止后续点击
                }
                return false;
            }
        });
    }

    //数据源大小
    @Override
    public int getItemCount() {
        return mDataDTO.size();
    }

    //子视图和控件绑定
    static class MyHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;//图片
        TextView tvTitle;//标题
        TextView tvSource;//内容
        TextView tvTime;//时间

        public MyHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_image);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvSource = itemView.findViewById(R.id.tv_source);
            tvTime = itemView.findViewById(R.id.tv_time);
        }
    }

    //单击事件接口
    public void setMyOnItemClickListener(OnItemClickListener myOnItemClickListener) {
        this.myOnItemClickListener = myOnItemClickListener;
    }

    private OnItemClickListener myOnItemClickListener;


    public interface OnItemClickListener {
        void onItemClick(NewInfo.ResultDTO.DataDTO item, int position);
    }

    // 长按事件接口（与原有点击事件接口并列）
    public interface OnItemLongClickListener {
        void onItemLongClick(NewInfo.ResultDTO.DataDTO item, int position);
    }

    private OnItemLongClickListener myOnItemLongClickListener;

    // 设置长按监听器的方法
    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.myOnItemLongClickListener = listener;
    }
}
