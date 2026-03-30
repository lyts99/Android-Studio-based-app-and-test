package com.android.news.db;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.annotation.Nullable;
import com.android.news.entity.HistoryInfo;
import java.util.ArrayList;
import java.util.List;

public class HistoryDbHelpter extends SQLiteOpenHelper {
    private static HistoryDbHelpter sHelper;
    private static final String DB_NAME = "history.db";   //数据库名
    private static final int VERSION = 1;    //版本号

    //必须实现其中一个构方法
    public HistoryDbHelpter(@Nullable Context context, @Nullable String name, @Nullable SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
    }

    //创建单例，供使用调用该类里面的的增删改查的方法
    public synchronized static HistoryDbHelpter getInstance(Context context) {
        if (null == sHelper) {
            sHelper = new HistoryDbHelpter(context, DB_NAME, null, VERSION);
        }
        return sHelper;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        //创建user_table表
        db.execSQL("create table history_table(history_id integer primary key autoincrement, " +
                "username text," +       //用户名
                "uniquekey text," +      //新闻ID
                "new_json text" +       //新闻数据
                ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {

    }
    //TODO 在这里根据自己的业务需求，编写增删改查的方法，如下所示

    /**
     * 添加历史记录
     * @param username 用户名，如果为null则不关联到特定用户
     * @param uniquekey 新闻唯一标识
     * @param new_json 新闻JSON数据
     * @return 插入的行ID，0表示已存在，-1表示插入失败
     */
    public int addHistory(String username, String uniquekey, String new_json) {
        // 1. 先检查是否存在重复的 uniquekey
        if (!isHistory(uniquekey)) {
            SQLiteDatabase db = null;
            try {
                db = getWritableDatabase();
                ContentValues values = new ContentValues();
                values.put("username", username);
                values.put("uniquekey", uniquekey);
                values.put("new_json", new_json);

                long insertId = db.insert("history_table", null, values);
                return (insertId != -1) ? (int) insertId : -1; // 返回插入的行 ID 或 -1
            } catch (Exception e) {
                return -1;
            } finally {
                if (db != null && db.isOpen()) {
                    //db.close(); // 根据业务场景决定是否关闭数据库
                }
            }
        }
        return 0;
    }
    /**
     * 添加历史记录前是否存在
     */
    @SuppressLint("Range")
    public boolean isHistory(String uniquekey) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = getReadableDatabase();
            // 优化1：使用 COUNT(*) 替代全字段查询（减少数据传输量）
            String sql = "SELECT COUNT(*) FROM history_table WHERE uniquekey=?";
            cursor = db.rawQuery(sql, new String[]{uniquekey});
            // 优化2：直接判断是否存在记录
            return cursor.moveToFirst() && cursor.getInt(0) > 0;
        } catch (Exception e) {
            return false;
        } finally {
            // 优化3：确保资源关闭（避免内存泄漏）
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                //db.close();
            }
        }
    }

    /**
     * 查询历史记录
     */
    @SuppressLint("Range")
    public List<HistoryInfo> queryHistoryListData(String name) {
        //获取SQLiteDatabase实例
        SQLiteDatabase db = getReadableDatabase();
        List<HistoryInfo> historyList = new ArrayList<>();
        String sql;
        Cursor cursor;
        if (name == null) {
            sql = "select history_id,username,uniquekey,new_json  from history_table";
            cursor = db.rawQuery(sql, null);
        } else {
            sql = "select history_id,username,uniquekey,new_json  from history_table where username=?";
            cursor = db.rawQuery(sql, new String[]{name});
        }
        while (cursor.moveToNext()) {
            int history_id = cursor.getInt(cursor.getColumnIndex("history_id"));
            String username = cursor.getString(cursor.getColumnIndex("username"));
            String uniquekey = cursor.getString(cursor.getColumnIndex("uniquekey"));
            String new_json = cursor.getString(cursor.getColumnIndex("new_json"));
            historyList.add(new HistoryInfo(history_id, username, uniquekey, new_json));
        }
        cursor.close();
        db.close();
        return historyList;
    }

    /**
     * 根据 uniquekey 删除历史记录
     * @param uniquekey 新闻唯一标识
     * @return 删除的行数（0表示未删除，-1表示异常）
     */
    public int deleteByUniquekey(String uniquekey) {
        return deleteByUniquekey(uniquekey, null);
    }
    
    /**
     * 根据 uniquekey 和用户名删除历史记录
     * @param uniquekey 新闻唯一标识
     * @param username 用户名，如果为null则只按uniquekey删除
     * @return 删除的行数（0表示未删除，-1表示异常）
     */
    public int deleteByUniquekey(String uniquekey, String username) {
        SQLiteDatabase db = null;
        try {
            db = getWritableDatabase();
            String whereClause;
            String[] whereArgs;
            
            if (username != null) {
                whereClause = "uniquekey = ? AND username = ?";
                whereArgs = new String[]{uniquekey, username};
            } else {
                whereClause = "uniquekey = ?";
                whereArgs = new String[]{uniquekey};
            }
            
            return db.delete(
                    "history_table",  // 表名
                    whereClause,       // WHERE 条件
                    whereArgs          // 参数值
            );
        } catch (Exception e) {
            return -1;
        } finally {
            if (db != null && db.isOpen()) {
                // db.close(); // 根据实际情况决定是否关闭
            }
        }
    }


    /**
     * 根据输入内容模糊查询匹配的 JSON 记录
     * @param content 模糊匹配的内容
     * @param username 用户名，如果为null则查询所有用户的记录
     * @return 包含匹配 JSON 记录的 HistoryInfo 列表
     */
    @SuppressLint("Range")
    public List<HistoryInfo> searchByJsonContent(String content, String username) {
        SQLiteDatabase db = getReadableDatabase();
        List<HistoryInfo> resultList = new ArrayList<>();
        Cursor cursor = null;

        try {
            String[] columns = {"history_id", "username", "uniquekey", "new_json"};
            String selection;
            String[] selectionArgs;
            
            if (username != null) {
                selection = "new_json LIKE ? AND username = ?";
                selectionArgs = new String[]{"%" + content + "%", username};
            } else {
                selection = "new_json LIKE ?";
                selectionArgs = new String[]{"%" + content + "%"};
            }

            cursor = db.query(
                    "history_table",
                    columns,
                    selection,
                    selectionArgs,
                    null,
                    null,
                    null
            );

            while (cursor.moveToNext()) {
                int historyId = cursor.getInt(cursor.getColumnIndex("history_id"));
                String user = cursor.getString(cursor.getColumnIndex("username"));
                String uniquekey = cursor.getString(cursor.getColumnIndex("uniquekey"));
                String newJson = cursor.getString(cursor.getColumnIndex("new_json"));

                resultList.add(new HistoryInfo(historyId, user, uniquekey, newJson));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }

        return resultList;
    }

    /**
     * 根据输入内容模糊查询匹配的 JSON 记录（查询所有用户的记录）
     * @param content 模糊匹配的内容
     * @return 包含匹配 JSON 记录的 HistoryInfo 列表
     */
    @SuppressLint("Range")
    public List<HistoryInfo> searchByJsonContent(String content) {
        return searchByJsonContent(content, null);
    }

    /**
     * 删除所有历史记录
     * @param username 用户名，如果为null则删除所有用户的历史记录
     * @return 删除的行数（0表示未删除，-1表示异常）
     */
    public int deleteAllHistoryByUsername(String username) {
        SQLiteDatabase db = null;
        try {
            db = getWritableDatabase();
            String whereClause = null;
            String[] whereArgs = null;
            
            if (username != null) {
                whereClause = "username = ?";
                whereArgs = new String[]{username};
            }
            
            return db.delete(
                    "history_table",  // 表名
                    whereClause,       // WHERE 条件
                    whereArgs          // 参数值
            );
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        } finally {
            if (db != null && db.isOpen()) {
                // db.close(); // 根据实际情况决定是否关闭
            }
        }
    }
    public int deleteAllHistory(String username) {
        SQLiteDatabase db = null;
        try {
            db = getWritableDatabase();
            String whereClause = null;
            String[] whereArgs = null;

            if (username != null) {
                whereClause = "username = ?";
                whereArgs = new String[]{username};
            }

            return db.delete(
                    "history_table",  // 表名
                    whereClause,       // WHERE 条件
                    whereArgs          // 参数值
            );
        } catch (Exception e) {
            return -1;
        } finally {
            if (db != null && db.isOpen()) {
                // db.close(); // 根据实际情况决定是否关闭
            }
        }
    }

}

