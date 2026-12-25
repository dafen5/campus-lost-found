package com.example.campuslostfound;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.campuslostfound.db.ItemDao;
import com.example.campuslostfound.model.Item;
import com.example.campuslostfound.util.Constants;
import com.example.campuslostfound.util.UserPrefs;

/**
 * 新增 / 编辑信息共用页面：通过 EXTRA_ITEM_ID 区分，-1 为新增。
 */
public class ItemEditActivity extends AppCompatActivity {

    private ItemDao dao;
    private Item currentItem;
    private long itemId = -1;

    private EditText etTitle;
    private EditText etDescription;
    private EditText etContact;
    private Spinner spCategory;
    private RadioButton rbLost;
    private RadioButton rbFound;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_edit);

        dao = new ItemDao(this);
        itemId = getIntent().getLongExtra(Constants.EXTRA_ITEM_ID, -1);

        TextView tvTitle = findViewById(R.id.tv_title);
        etTitle = findViewById(R.id.et_title);
        etDescription = findViewById(R.id.et_description);
        etContact = findViewById(R.id.et_contact);
        spCategory = findViewById(R.id.sp_category);
        rbLost = findViewById(R.id.rb_lost);
        rbFound = findViewById(R.id.rb_found);

        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(
                this, R.array.edit_categories, android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(categoryAdapter);

        findViewById(R.id.iv_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_cancel).setOnClickListener(v -> finish());
        findViewById(R.id.btn_save).setOnClickListener(v -> save());

        if (itemId > 0) {
            currentItem = dao.getItem(itemId);
            if (currentItem == null) {
                Toast.makeText(this, "信息不存在或已被删除", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            tvTitle.setText(R.string.edit_title);
            if (Constants.TYPE_FOUND.equals(currentItem.getType())) {
                rbFound.setChecked(true);
            } else {
                rbLost.setChecked(true);
            }
            int categoryIndex = categoryAdapter.getPosition(currentItem.getCategory());
            spCategory.setSelection(Math.max(categoryIndex, 0));
            etTitle.setText(currentItem.getTitle());
            etDescription.setText(currentItem.getDescription());
            etContact.setText(currentItem.getContact());
        } else {
            tvTitle.setText(R.string.publish_title);
            // 新增时默认带出设置页里的联系方式，用户仍可修改
            etContact.setText(UserPrefs.getPhone(this));
        }
    }

    private void save() {
        String type = rbFound.isChecked() ? Constants.TYPE_FOUND : Constants.TYPE_LOST;
        String category = spCategory.getSelectedItem() == null
                ? "其他" : spCategory.getSelectedItem().toString();
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String contact = etContact.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("请填写物品名称");
            etTitle.requestFocus();
            return;
        }
        if (title.length() < 2) {
            etTitle.setError("物品名称至少 2 个字");
            etTitle.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(description)) {
            etDescription.setError("请填写详细描述");
            etDescription.requestFocus();
            return;
        }
        if (description.length() < 5) {
            etDescription.setError("描述至少 5 个字，方便别人辨认");
            etDescription.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(contact)) {
            etContact.setError("请填写联系方式");
            etContact.requestFocus();
            return;
        }
        if (contact.length() < 3) {
            etContact.setError("联系方式至少 3 个字符");
            etContact.requestFocus();
            return;
        }

        boolean editing = itemId > 0;
        boolean success;
        if (editing && currentItem != null) {
            currentItem.setType(type);
            currentItem.setCategory(category);
            currentItem.setTitle(title);
            currentItem.setDescription(description);
            currentItem.setContact(contact);
            success = dao.updateItem(currentItem) > 0;
        } else {
            Item item = new Item(type, category, title, description, null, contact,
                    Constants.STATUS_UNMATCHED, UserPrefs.getUserId(this));
            long newId = dao.insertItem(item);
            if (newId > 0) {
                itemId = newId;
                currentItem = item;
                currentItem.setId(newId);
            }
            success = newId > 0;
        }

        if (!success) {
            Toast.makeText(this, "保存失败，请稍后重试", Toast.LENGTH_SHORT).show();
            return;
        }

        // 发送数据变化广播，主界面收到后自动刷新
        Intent changed = new Intent(Constants.ACTION_ITEM_CHANGED);
        changed.setPackage(getPackageName());
        sendBroadcast(changed);

        Toast.makeText(this, editing ? "保存成功" : "发布成功", Toast.LENGTH_SHORT).show();
        Intent result = new Intent();
        result.putExtra(Constants.EXTRA_ITEM_ID, itemId);
        setResult(RESULT_OK, result);
        finish();
    }
}
