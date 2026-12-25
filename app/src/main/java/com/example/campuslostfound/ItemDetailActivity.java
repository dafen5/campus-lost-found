package com.example.campuslostfound;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.campuslostfound.db.ItemDao;
import com.example.campuslostfound.model.Item;
import com.example.campuslostfound.util.Constants;
import com.example.campuslostfound.util.HistoryStore;
import com.google.android.material.button.MaterialButton;

import java.util.regex.Pattern;

/**
 * 详情页：展示、联系、标记匹配、编辑、删除，并记录浏览历史。
 */
public class ItemDetailActivity extends AppCompatActivity {

    private static final int REQUEST_EDIT = 200;
    private static final Pattern PHONE = Pattern.compile("^(1[3-9]\\d{9}|0\\d{2,3}-?\\d{7,8})$");

    private ItemDao dao;
    private long itemId = -1;
    private Item item;

    private TextView tvType;
    private TextView tvCategory;
    private TextView tvStatus;
    private TextView tvTitle;
    private TextView tvTime;
    private TextView tvDescription;
    private TextView tvPublisher;
    private TextView tvContact;
    private MaterialButton btnContact;
    private MaterialButton btnMatch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);

        dao = new ItemDao(this);
        itemId = getIntent().getLongExtra(Constants.EXTRA_ITEM_ID, -1);
        if (itemId <= 0) {
            Toast.makeText(this, "信息不存在或参数错误", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvType = findViewById(R.id.tv_detail_type);
        tvCategory = findViewById(R.id.tv_detail_category);
        tvStatus = findViewById(R.id.tv_detail_status);
        tvTitle = findViewById(R.id.tv_detail_title);
        tvTime = findViewById(R.id.tv_detail_time);
        tvDescription = findViewById(R.id.tv_detail_description);
        tvPublisher = findViewById(R.id.tv_detail_publisher);
        tvContact = findViewById(R.id.tv_detail_contact);
        btnContact = findViewById(R.id.btn_contact);
        btnMatch = findViewById(R.id.btn_match);

        findViewById(R.id.iv_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_edit).setOnClickListener(v -> openEdit());
        findViewById(R.id.btn_delete).setOnClickListener(v -> confirmDelete());
        btnMatch.setOnClickListener(v -> confirmMatch());
        btnContact.setOnClickListener(v -> contact());

        loadData();
    }

    private void loadData() {
        item = dao.getItem(itemId);
        if (item == null) {
            Toast.makeText(this, "信息不存在或已被删除", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        HistoryStore.add(this, itemId);

        tvType.setText(item.getType());
        if (Constants.TYPE_LOST.equals(item.getType())) {
            tvType.setBackgroundResource(R.drawable.bg_tag_lost);
            tvType.setTextColor(getColor(R.color.orange));
        } else {
            tvType.setBackgroundResource(R.drawable.bg_tag_found);
            tvType.setTextColor(getColor(R.color.green_text));
        }
        tvCategory.setText(item.getCategory());
        tvTitle.setText(item.getTitle());
        tvTime.setText("发布时间：" + item.getPublishTime());
        tvDescription.setText(item.getDescription());
        tvPublisher.setText(item.getPublisherName() == null ? "校园用户" : item.getPublisherName());
        tvContact.setText(item.getContact());

        boolean matched = Constants.STATUS_MATCHED.equals(item.getStatus());
        tvStatus.setText(matched ? "已匹配" : "未匹配");
        tvStatus.setBackgroundResource(matched
                ? R.drawable.bg_tag_matched : R.drawable.bg_tag_unmatched);
        tvStatus.setTextColor(getColor(matched ? R.color.green_text : R.color.red_text));

        if (matched) {
            btnMatch.setText("已匹配");
            btnMatch.setEnabled(false);
            btnMatch.setAlpha(0.55f);
        } else {
            btnMatch.setText(R.string.action_mark_matched);
            btnMatch.setEnabled(true);
            btnMatch.setAlpha(1f);
        }

        btnContact.setText(isPhone(item.getContact())
                ? R.string.action_call : R.string.action_copy_contact);
    }

    private boolean isPhone(String contact) {
        return contact != null && PHONE.matcher(contact.trim()).matches();
    }

    /**
     * 隐式 Intent：号码直接拉起系统拨号盘；非号码则复制到剪贴板。
     */
    private void contact() {
        if (item == null) {
            return;
        }
        if (isPhone(item.getContact())) {
            try {
                Intent dial = new Intent(Intent.ACTION_DIAL,
                        Uri.parse("tel:" + item.getContact().trim()));
                startActivity(dial);
            } catch (Exception e) {
                Toast.makeText(this, "未找到可用的拨号应用", Toast.LENGTH_SHORT).show();
            }
        } else {
            ClipboardManager clipboard =
                    (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText("contact", item.getContact()));
            Toast.makeText(this, "联系方式已复制", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmMatch() {
        if (item == null || Constants.STATUS_MATCHED.equals(item.getStatus())) {
            return;
        }
        new AlertDialog.Builder(this, R.style.Theme_CampusLostFound_Dialog)
                .setTitle("确认匹配")
                .setMessage("确认失主和拾到者已经联系上，并把这条信息标记为“已匹配”吗？")
                .setNegativeButton("再等等", null)
                .setPositiveButton("确认匹配", (dialog, which) -> {
                    dao.updateStatus(itemId, Constants.STATUS_MATCHED);
                    sendChangedBroadcast();
                    Toast.makeText(this, "已标记为已匹配", Toast.LENGTH_SHORT).show();
                    loadData();
                })
                .show();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this, R.style.Theme_CampusLostFound_Dialog)
                .setTitle("删除信息")
                .setMessage("删除后这条信息将无法恢复，确定要删除吗？")
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", (dialog, which) -> {
                    dao.deleteItem(itemId);
                    HistoryStore.remove(this, itemId);
                    sendChangedBroadcast();
                    Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .show();
    }

    private void openEdit() {
        Intent intent = new Intent(this, ItemEditActivity.class);
        intent.putExtra(Constants.EXTRA_ITEM_ID, itemId);
        startActivityForResult(intent, REQUEST_EDIT);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_EDIT && resultCode == RESULT_OK) {
            loadData();
        }
    }

    private void sendChangedBroadcast() {
        Intent intent = new Intent(Constants.ACTION_ITEM_CHANGED);
        intent.setPackage(getPackageName());
        sendBroadcast(intent);
    }
}
