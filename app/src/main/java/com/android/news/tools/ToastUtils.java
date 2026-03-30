package com.android.news.tools;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.android.news.R;

public class ToastUtils {

    // 私有构造方法防止实例化
    private ToastUtils() {}

    /**
     * 显示自定义Toast
     * @param context 上下文（推荐使用Activity的Context）
     * @param message 提示信息
     */
    public static void showCustomToast(Context context, String message) {
        // 确保上下文非空
        if (context == null) return;

        // 加载自定义布局
        LayoutInflater inflater = LayoutInflater.from(context);
        View layout = inflater.inflate(R.layout.custom_toast, null);

        // 设置提示信息
        TextView toastMessage = layout.findViewById(R.id.toast_message);
        toastMessage.setText(message);

        // 创建并显示Toast
        Toast toast = new Toast(context);
        toast.setDuration(Toast.LENGTH_SHORT);
        toast.setView(layout);
        toast.show();
    }

//    /**
//     * 扩展方法：支持自定义显示位置
//     * @param gravity 位置（如Gravity.TOP）
//     * @param xOffset X轴偏移
//     * @param yOffset Y轴偏移
//     */
//    public static void showCustomToast(Context context, String message, int gravity, int xOffset, int yOffset) {
//        // ...（同上加载布局代码）
//        toast.setGravity(gravity, xOffset, yOffset);
//        toast.show();
//    }
}