package com.android.news;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.core.view.GravityCompat;
import androidx.appcompat.app.AlertDialog;
import com.android.news.db.DatabaseHelper;
import com.google.android.material.textfield.TextInputEditText;


import com.android.news.search.SearchActivity;
import com.google.android.material.navigation.NavigationView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;

import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import android.provider.Settings;
import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import androidx.core.content.ContextCompat;
import android.widget.ImageView;
import java.io.FileOutputStream;
import java.io.IOException;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import android.content.ContentResolver;
import java.io.InputStream;

public class MainActivity extends AppCompatActivity {

    private List<TitleInfo> titles = new ArrayList<>();
    //标签页面
    private ViewPager2 viewPager;
    //标签页
    private TabLayout tabLayout;
    //导航菜单
    private NavigationView nav_view;

    //抽屉
    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle drawerToggle;
    //工具栏
    private Toolbar toolbar;


    //搜索
    private EditText etSearch;
    private Button btnSearch;
    private SharedPreferences sharedPreferences;

    //头像初始化
    // 替换旧的成员变量
    private ImageView ivAvatar; // 头像视图
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private ActivityResultLauncher<String> requestPermissionLauncher;

    private static final int REQUEST_CODE_SELECT_IMAGE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        sharedPreferences = getSharedPreferences("user_info", Context.MODE_PRIVATE);
        //初始化标题
        titles.add(new TitleInfo("推荐", "top"));
        titles.add(new TitleInfo("国内", "guonei"));
        titles.add(new TitleInfo("国际", "guoji"));
        titles.add(new TitleInfo("娱乐", "yule"));
        titles.add(new TitleInfo("体育", "tiyu"));
        titles.add(new TitleInfo("军事", "junshi"));
        titles.add(new TitleInfo("科技", "keji"));
        titles.add(new TitleInfo("财经", "caijing"));
        titles.add(new TitleInfo("游戏", "youxi"));
        titles.add(new TitleInfo("汽车", "qiche"));
        titles.add(new TitleInfo("健康", "jiankang"));

        NavigationView navigationView = findViewById(R.id.nav_view);
        View headerView = navigationView.getHeaderView(0); // 获取导航头部视图
        ivAvatar = headerView.findViewById(R.id.imageView); // 初始化头像视图
        // 绑定控件
        drawerLayout = findViewById(R.id.drawer_layout);
        toolbar = findViewById(R.id.nav_tool_bar);
        //初始化搜索控件
        // 绑定控件
        etSearch = findViewById(R.id.et_search);
        btnSearch = findViewById(R.id.btn_search);
        // 设置搜索按钮点击事件
        btnSearch.setOnClickListener(v -> {
            String keywords = etSearch.getText().toString().trim();
            if (!keywords.isEmpty()) {
                Intent intent = new Intent(MainActivity.this, SearchActivity.class);
                intent.putExtra("keywords", keywords);
                startActivity(intent);
            } else {
                Toast.makeText(this, "请输入搜索关键词", Toast.LENGTH_SHORT).show();
            }
        });


        // 初始化 ViewPager2 和适配器
        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tabLayout);
        nav_view = findViewById(R.id.nav_view);

        // 绑定控件
        drawerLayout = findViewById(R.id.drawer_layout);
        toolbar = findViewById(R.id.nav_tool_bar); // 确保 Toolbar 的 ID 是 nav_tool_bar
        // 1. 设置 Toolbar 为 ActionBar
        setSupportActionBar(toolbar);
        // 2. 创建 ActionBarDrawerToggle（关键！）
        drawerToggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar, // 关联 Toolbar
                R.string.navigation_drawer_open, // 打开抽屉的提示文字
                R.string.navigation_drawer_close // 关闭抽屉的提示文字
        );
        // 3. 绑定 DrawerLayout 和 Toggle
        drawerLayout.addDrawerListener(drawerToggle);

        // 4. 同步 Toggle 状态（关键！）
        drawerToggle.syncState();


        nav_view.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();

                if (id == R.id.nav_history) {
                    // 跳转到历史记录页面
                    Intent intent = new Intent(MainActivity.this, History.class);
                    startActivity(intent);
                } else if (id == R.id.nav_gallery) {
                    showChangePasswordDialog();
                } else if (id == R.id.nav_about) {
                    // 跳转到关于app页面
                    Intent intent = new Intent(MainActivity.this, AboutAppActivity.class);
                    startActivity(intent);
                } else if (id == R.id.nav_change_avatar) { // 添加头像选择功能
                    selectImage();
                }

                drawerLayout.closeDrawer(GravityCompat.START); // 关闭抽屉菜单
                return true;
            }
        });


        viewPager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                String title = titles.get(position).getTitle_alias();
                return NewsTabfragment.newInstance(title);
            }

            @Override
            public int getItemCount() {
                return titles.size();
            }
        });


        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                viewPager.setCurrentItem(tab.getPosition(), false);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });
        // 绑定 TabLayout 和 ViewPager2
        TabLayoutMediator tabLayoutMediator = new TabLayoutMediator(tabLayout, viewPager, new TabLayoutMediator.TabConfigurationStrategy() {
            @Override
            public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                tab.setText(titles.get(position).getTitle());
            }
        });
        tabLayoutMediator.attach();

        // 1. 初始化图片选择启动器
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        handleSelectedImage(result.getData());
                    }
                }
        );

        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        openImagePicker();
                    } else {
                        String permission = "";
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permission = Manifest.permission.READ_MEDIA_IMAGES;
                        } else {
                            permission = Manifest.permission.READ_EXTERNAL_STORAGE;
                        }

                        if (shouldShowRequestPermissionRationale(permission)) {
                            showPermissionExplanation();
                        } else {
                            showManualEnableGuide();
                        }
                    }
                }
        );
    }

    public void selectImage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ 使用新权限
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    == PackageManager.PERMISSION_GRANTED) {
                openImagePicker();
            } else {
                requestPermissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES);
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10-12 使用旧权限
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {
                openImagePicker();
            } else {
                requestPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
            }
        } else {
            // Android 9 及以下直接打开
            openImagePicker();
        }
    }


    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        // 创建选择器确保有应用可以处理
        Intent chooser = Intent.createChooser(intent, "选择头像");

        try {
            imagePickerLauncher.launch(chooser);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "未找到图片选择应用", Toast.LENGTH_SHORT).show();
        }
    }

    private void showPermissionExplanation() {
        new AlertDialog.Builder(this)
                .setTitle("为什么需要权限？")
                .setMessage("我们需要访问您的相册才能选择头像照片\n\n您的照片不会被上传到任何服务器")
                .setPositiveButton("我明白了", (dialog, which) -> {
                    // 再次发起权限请求
                    requestPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
                })
                .setCancelable(false)
                .show();
    }

    private void handleSelectedImage(Intent data) {
        Uri selectedImage = data.getData();
        if (selectedImage != null) {
            try {
                // 获取持久化读取权限
                getContentResolver().takePersistableUriPermission(
                        selectedImage,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                );

                Bitmap bitmap = loadBitmapFromUri(selectedImage);
                Bitmap squareBitmap = createSquareBitmap(bitmap);
                ivAvatar.setImageBitmap(squareBitmap);
                saveAvatar(squareBitmap);
                Toast.makeText(this, "头像已更新", Toast.LENGTH_SHORT).show();
            } catch (SecurityException e) {
                Toast.makeText(this, "无法获取图片访问权限", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                Toast.makeText(this, "无法加载图像", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showManualEnableGuide() {
        new AlertDialog.Builder(this)
                .setTitle("需要存储权限")
                .setMessage("您已永久拒绝权限，请在设置中手动开启：\n\n设置 → 应用 → 本应用 → 权限")
                .setPositiveButton("去设置", (dialog, which) -> {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    intent.setData(Uri.fromParts("package", getPackageName(), null));
                    startActivity(intent);
                })
                .setNegativeButton("取消", null)
                .setCancelable(false)
                .show();
    }

    private Bitmap loadBitmapFromUri(Uri uri) throws IOException {
        ContentResolver resolver = getContentResolver();
        try (InputStream inputStream = resolver.openInputStream(uri)) {
            // 添加采样以减少内存使用
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(inputStream, null, options);

            // 关闭流后重新打开
            try (InputStream newInputStream = resolver.openInputStream(uri)) {
                // 计算采样率
                options.inSampleSize = calculateInSampleSize(options, 300, 300);
                options.inJustDecodeBounds = false;
                return BitmapFactory.decodeStream(newInputStream, null, options);
            }
        }
    }

    private int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;

            while ((halfHeight / inSampleSize) >= reqHeight
                    && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }

        return inSampleSize;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_SELECT_IMAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openImagePicker();
            } else {
                Toast.makeText(this, "需要存储权限才能选择头像", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void requestStoragePermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED) {
            openImagePicker();
        } else {
            // 使用新API触发请求
            requestPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
        }
    }

    // 创建正方形位图（保持原始比例）
    private Bitmap createSquareBitmap(Bitmap srcBitmap) {
        // 获取原始尺寸
        int width = srcBitmap.getWidth();
        int height = srcBitmap.getHeight();

        // 计算正方形尺寸（取较小值）
        int size = Math.min(width, height);

        // 计算裁剪起点（居中裁剪）
        int x = (width - size) / 2;
        int y = (height - size) / 2;

        // 创建正方形位图
        return Bitmap.createBitmap(srcBitmap, x, y, size, size);
    }

    // 保存头像到本地
    private void saveAvatar(Bitmap bitmap) {
        try (FileOutputStream fos = openFileOutput("user_avatar.png", Context.MODE_PRIVATE)) {
            bitmap.compress(Bitmap.CompressFormat.WEBP, 80, fos);
        } catch (IOException e) {
            Log.e("Avatar", "保存头像失败", e);
        }
    }

    // 加载保存的头像
    private void loadSavedAvatar() {
        File file = new File(getFilesDir(), "user_avatar.png");
        if (file.exists()) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getAbsolutePath(), options);

            options.inSampleSize = calculateInSampleSize(options, 150, 150);
            options.inJustDecodeBounds = false;

            Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath(), options);
            if (bitmap != null) {
                ivAvatar.setImageBitmap(bitmap);
                return;
            }
        }
        ivAvatar.setImageResource(R.mipmap.pic);
    }
    private void showChangePasswordDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_change_password, null);
        TextInputEditText etOldPassword = dialogView.findViewById(R.id.et_old_password);
        TextInputEditText etNewPassword = dialogView.findViewById(R.id.et_new_password);
        TextInputEditText etConfirmNewPassword = dialogView.findViewById(R.id.et_confirm_new_password);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("修改密码")
                .setView(dialogView)
                .setPositiveButton("确定", (dialog, which) -> {
                    String oldPassword = etOldPassword.getText().toString().trim();
                    String newPassword = etNewPassword.getText().toString().trim();
                    String confirmNewPassword = etConfirmNewPassword.getText().toString().trim();
                    String username = sharedPreferences.getString("username", "");

                    if (TextUtils.isEmpty(oldPassword)) {
                        Toast.makeText(this, "请输入原密码", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (TextUtils.isEmpty(newPassword)) {
                        Toast.makeText(this, "请输入新密码", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (TextUtils.isEmpty(confirmNewPassword)) {
                        Toast.makeText(this, "请确认新密码", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!newPassword.equals(confirmNewPassword)) {
                        Toast.makeText(this, "两次输入的新密码不一致", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    DatabaseHelper databaseHelper = new DatabaseHelper(this);
                    if (!databaseHelper.checkOldPassword(username, oldPassword)) {
                        Toast.makeText(this, "原密码错误", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (databaseHelper.updatePassword(username, newPassword)) {
                        Toast.makeText(this, "密码修改成功，请重新登录", Toast.LENGTH_SHORT).show();
                        // 清除用户信息
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.clear();
                        editor.apply();
                        
                        // 跳转到登录界面
                        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(this, "密码修改失败", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .create()
                .show();
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.activity_main_drawer, menu);
        return true;
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_change_page) {
            Intent intent = new Intent(this, CampusActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}