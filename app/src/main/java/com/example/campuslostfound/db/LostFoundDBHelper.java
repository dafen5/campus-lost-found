package com.example.campuslostfound.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * 数据库帮助类：创建 user、item 两张表并写入演示数据。
 * item.user_id 外键关联 user.id。
 */
public class LostFoundDBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "lost_found.db";
    public static final int DB_VERSION = 1;

    public static final String TABLE_USER = "user";
    public static final String TABLE_ITEM = "item";

    public static final String COL_ID = "_id";
    public static final String COL_NICKNAME = "nickname";
    public static final String COL_PHONE = "phone";

    public static final String COL_TYPE = "type";
    public static final String COL_CATEGORY = "category";
    public static final String COL_TITLE = "title";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_PUBLISH_TIME = "publish_time";
    public static final String COL_CONTACT = "contact";
    public static final String COL_STATUS = "status";
    public static final String COL_USER_ID = "user_id";

    public LostFoundDBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // SQLite 默认不强制外键，需要显式打开
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USER + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_NICKNAME + " TEXT NOT NULL," +
                COL_PHONE + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_ITEM + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_TYPE + " TEXT NOT NULL," +
                COL_CATEGORY + " TEXT NOT NULL," +
                COL_TITLE + " TEXT NOT NULL," +
                COL_DESCRIPTION + " TEXT NOT NULL," +
                COL_PUBLISH_TIME + " TEXT NOT NULL," +
                COL_CONTACT + " TEXT NOT NULL," +
                COL_STATUS + " TEXT NOT NULL DEFAULT '未匹配'," +
                COL_USER_ID + " INTEGER NOT NULL," +
                "FOREIGN KEY(" + COL_USER_ID + ") REFERENCES " +
                TABLE_USER + "(" + COL_ID + ") ON DELETE CASCADE)");

        seedData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEM);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        onCreate(db);
    }

    private void seedData(SQLiteDatabase db) {
        ContentValues user = new ContentValues();
        user.put(COL_ID, 1);
        user.put(COL_NICKNAME, "校园用户");
        user.put(COL_PHONE, "13800000000");
        db.insert(TABLE_USER, null, user);

        insertSeed(db, "寻物", "证件", "丢失校园卡一张",
                "今天中午在二食堂二楼窗口附近丢失，卡面姓名是张同学，拾到请联系我，非常感谢。",
                "2026-12-24 13:20", "13800000000", "未匹配");
        insertSeed(db, "招领", "证件", "拾到学生证，请失主认领",
                "在第一教学楼一楼大厅捡到，封皮为蓝色，内页姓名已遮挡。请携带能证明身份的信息领取。",
                "2026-12-24 16:05", "13800000000", "未匹配");
        insertSeed(db, "寻物", "电子产品", "丢失黑色蓝牙耳机",
                "耳机盒上贴有一张小熊贴纸，昨天傍晚在图书馆三楼自习区丢失。",
                "2026-12-23 19:10", "13800000000", "未匹配");
        insertSeed(db, "招领", "书籍", "拾到《高等数学》上册",
                "书里夹着一张写有“李同学”的草稿纸，放在教学楼 A 座 302 的抽屉里。",
                "2026-12-23 11:40", "13800000000", "未匹配");
        insertSeed(db, "寻物", "生活用品", "丢失蓝色保温杯",
                "杯身贴有白色小熊贴纸，可能是落在操场看台或体育课后。",
                "2026-12-22 18:30", "13800000000", "已匹配");
        insertSeed(db, "招领", "其他", "拾到一串钥匙",
                "三把钥匙和一个灰色门禁卡，钥匙扣是红色小熊猫，在北苑宿舍楼下捡到。",
                "2026-12-22 09:15", "13800000000", "未匹配");
    }

    private void insertSeed(SQLiteDatabase db, String type, String category, String title,
                            String description, String publishTime, String contact, String status) {
        ContentValues values = new ContentValues();
        values.put(COL_TYPE, type);
        values.put(COL_CATEGORY, category);
        values.put(COL_TITLE, title);
        values.put(COL_DESCRIPTION, description);
        values.put(COL_PUBLISH_TIME, publishTime);
        values.put(COL_CONTACT, contact);
        values.put(COL_STATUS, status);
        values.put(COL_USER_ID, 1);
        db.insert(TABLE_ITEM, null, values);
    }
}
