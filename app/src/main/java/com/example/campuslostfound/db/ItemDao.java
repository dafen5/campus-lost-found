package com.example.campuslostfound.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.campuslostfound.model.Item;
import com.example.campuslostfound.model.User;
import com.example.campuslostfound.util.Constants;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * item / user 两张表的数据访问对象：所有 SQL 都集中在这里。
 */
public class ItemDao {

    private final LostFoundDBHelper helper;

    public ItemDao(Context context) {
        helper = new LostFoundDBHelper(context.getApplicationContext());
    }

    public long insertItem(Item item) {
        if (item.getStatus() == null || item.getStatus().isEmpty()) {
            item.setStatus(Constants.STATUS_UNMATCHED);
        }
        if (item.getPublishTime() == null || item.getPublishTime().isEmpty()) {
            item.setPublishTime(new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA)
                    .format(new Date()));
        }
        if (item.getUserId() <= 0) {
            item.setUserId(1L);
        }
        ContentValues values = new ContentValues();
        values.put(LostFoundDBHelper.COL_TYPE, item.getType());
        values.put(LostFoundDBHelper.COL_CATEGORY, item.getCategory());
        values.put(LostFoundDBHelper.COL_TITLE, item.getTitle());
        values.put(LostFoundDBHelper.COL_DESCRIPTION, item.getDescription());
        values.put(LostFoundDBHelper.COL_PUBLISH_TIME, item.getPublishTime());
        values.put(LostFoundDBHelper.COL_CONTACT, item.getContact());
        values.put(LostFoundDBHelper.COL_STATUS, item.getStatus());
        values.put(LostFoundDBHelper.COL_USER_ID, item.getUserId());
        return helper.getWritableDatabase().insert(LostFoundDBHelper.TABLE_ITEM, null, values);
    }

    public int updateItem(Item item) {
        ContentValues values = new ContentValues();
        values.put(LostFoundDBHelper.COL_TYPE, item.getType());
        values.put(LostFoundDBHelper.COL_CATEGORY, item.getCategory());
        values.put(LostFoundDBHelper.COL_TITLE, item.getTitle());
        values.put(LostFoundDBHelper.COL_DESCRIPTION, item.getDescription());
        values.put(LostFoundDBHelper.COL_CONTACT, item.getContact());
        return helper.getWritableDatabase().update(LostFoundDBHelper.TABLE_ITEM, values,
                LostFoundDBHelper.COL_ID + " = ?", new String[]{String.valueOf(item.getId())});
    }

    public int updateStatus(long id, String status) {
        ContentValues values = new ContentValues();
        values.put(LostFoundDBHelper.COL_STATUS, status);
        return helper.getWritableDatabase().update(LostFoundDBHelper.TABLE_ITEM, values,
                LostFoundDBHelper.COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public int deleteItem(long id) {
        return helper.getWritableDatabase().delete(LostFoundDBHelper.TABLE_ITEM,
                LostFoundDBHelper.COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    /**
     * 按 id 查询一条，使用 LEFT JOIN 带出发布者昵称。
     */
    public Item getItem(long id) {
        String sql = "SELECT i." + LostFoundDBHelper.COL_ID + ", i." +
                LostFoundDBHelper.COL_TYPE + ", i." + LostFoundDBHelper.COL_CATEGORY +
                ", i." + LostFoundDBHelper.COL_TITLE + ", i." +
                LostFoundDBHelper.COL_DESCRIPTION + ", i." +
                LostFoundDBHelper.COL_PUBLISH_TIME + ", i." +
                LostFoundDBHelper.COL_CONTACT + ", i." + LostFoundDBHelper.COL_STATUS +
                ", i." + LostFoundDBHelper.COL_USER_ID + ", u." +
                LostFoundDBHelper.COL_NICKNAME + " AS publisher_name FROM " +
                LostFoundDBHelper.TABLE_ITEM + " i LEFT JOIN " +
                LostFoundDBHelper.TABLE_USER + " u ON i." +
                LostFoundDBHelper.COL_USER_ID + " = u." + LostFoundDBHelper.COL_ID +
                " WHERE i." + LostFoundDBHelper.COL_ID + " = ?";
        Cursor cursor = null;
        try {
            cursor = helper.getReadableDatabase().rawQuery(sql,
                    new String[]{String.valueOf(id)});
            if (cursor.moveToFirst()) {
                Item item = readItem(cursor);
                int publisherIndex = cursor.getColumnIndex("publisher_name");
                if (publisherIndex >= 0) {
                    item.setPublisherName(cursor.getString(publisherIndex));
                }
                return item;
            }
            return null;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    /**
     * 列表查询：关键词（标题/描述/联系方式）+ 类型 + 类别，按发布时间倒序。
     */
    public List<Item> queryItems(String keyword, String type, String category) {
        StringBuilder where = new StringBuilder();
        List<String> args = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String like = "%" + keyword.trim() + "%";
            where.append("(").append(LostFoundDBHelper.COL_TITLE).append(" LIKE ? OR ")
                    .append(LostFoundDBHelper.COL_DESCRIPTION).append(" LIKE ? OR ")
                    .append(LostFoundDBHelper.COL_CONTACT).append(" LIKE ?)");
            args.add(like);
            args.add(like);
            args.add(like);
        }
        if (type != null && !type.isEmpty() && !"全部".equals(type)) {
            if (where.length() > 0) {
                where.append(" AND ");
            }
            where.append(LostFoundDBHelper.COL_TYPE).append(" = ?");
            args.add(type);
        }
        if (category != null && !category.isEmpty() && !"全部类别".equals(category)) {
            if (where.length() > 0) {
                where.append(" AND ");
            }
            where.append(LostFoundDBHelper.COL_CATEGORY).append(" = ?");
            args.add(category);
        }

        List<Item> items = new ArrayList<>();
        Cursor cursor = null;
        try {
            cursor = helper.getReadableDatabase().query(LostFoundDBHelper.TABLE_ITEM, null,
                    where.length() == 0 ? null : where.toString(),
                    args.isEmpty() ? null : args.toArray(new String[0]),
                    null, null,
                    LostFoundDBHelper.COL_PUBLISH_TIME + " DESC, " +
                            LostFoundDBHelper.COL_ID + " DESC");
            while (cursor.moveToNext()) {
                items.add(readItem(cursor));
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return items;
    }

    private Item readItem(Cursor cursor) {
        Item item = new Item();
        item.setId(cursor.getLong(cursor.getColumnIndexOrThrow(LostFoundDBHelper.COL_ID)));
        item.setType(cursor.getString(cursor.getColumnIndexOrThrow(LostFoundDBHelper.COL_TYPE)));
        item.setCategory(cursor.getString(
                cursor.getColumnIndexOrThrow(LostFoundDBHelper.COL_CATEGORY)));
        item.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(LostFoundDBHelper.COL_TITLE)));
        item.setDescription(cursor.getString(
                cursor.getColumnIndexOrThrow(LostFoundDBHelper.COL_DESCRIPTION)));
        item.setPublishTime(cursor.getString(
                cursor.getColumnIndexOrThrow(LostFoundDBHelper.COL_PUBLISH_TIME)));
        item.setContact(cursor.getString(
                cursor.getColumnIndexOrThrow(LostFoundDBHelper.COL_CONTACT)));
        item.setStatus(cursor.getString(
                cursor.getColumnIndexOrThrow(LostFoundDBHelper.COL_STATUS)));
        item.setUserId(cursor.getLong(cursor.getColumnIndexOrThrow(LostFoundDBHelper.COL_USER_ID)));
        return item;
    }

    /**
     * 单条件计数，用于主页统计条。
     */
    public int count(String type, String status) {
        StringBuilder where = new StringBuilder("WHERE 1=1");
        List<String> args = new ArrayList<>();
        if (type != null && !type.isEmpty()) {
            where.append(" AND ").append(LostFoundDBHelper.COL_TYPE).append(" = ?");
            args.add(type);
        }
        if (status != null && !status.isEmpty()) {
            where.append(" AND ").append(LostFoundDBHelper.COL_STATUS).append(" = ?");
            args.add(status);
        }
        Cursor cursor = null;
        try {
            cursor = helper.getReadableDatabase().rawQuery(
                    "SELECT COUNT(*) FROM " + LostFoundDBHelper.TABLE_ITEM + " " + where,
                    args.isEmpty() ? null : args.toArray(new String[0]));
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public User getUser(long id) {
        Cursor cursor = null;
        try {
            cursor = helper.getReadableDatabase().query(LostFoundDBHelper.TABLE_USER, null,
                    LostFoundDBHelper.COL_ID + " = ?", new String[]{String.valueOf(id)},
                    null, null, null);
            if (cursor.moveToFirst()) {
                User user = new User();
                user.setId(cursor.getLong(cursor.getColumnIndexOrThrow(LostFoundDBHelper.COL_ID)));
                user.setNickname(cursor.getString(cursor.getColumnIndexOrThrow(
                        LostFoundDBHelper.COL_NICKNAME)));
                user.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(
                        LostFoundDBHelper.COL_PHONE)));
                return user;
            }
            return null;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public int updateUser(User user) {
        ContentValues values = new ContentValues();
        values.put(LostFoundDBHelper.COL_NICKNAME, user.getNickname());
        values.put(LostFoundDBHelper.COL_PHONE, user.getPhone());
        return helper.getWritableDatabase().update(LostFoundDBHelper.TABLE_USER, values,
                LostFoundDBHelper.COL_ID + " = ?", new String[]{String.valueOf(user.getId())});
    }
}
