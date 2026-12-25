package com.example.campuslostfound;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.campuslostfound.db.ItemDao;
import com.example.campuslostfound.model.User;
import com.example.campuslostfound.util.HistoryStore;
import com.example.campuslostfound.util.UserPrefs;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.regex.Pattern;

/**
 * 设置页：个人资料持久化、数据变化提示开关、清空浏览记录。
 */
public class SettingsActivity extends AppCompatActivity {

    private static final Pattern PHONE = Pattern.compile("^1[3-9]\\d{9}$");

    private ItemDao dao;
    private EditText etNickname;
    private EditText etPhone;
    private SwitchMaterial switchTip;
    private TextView tvDataCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        dao = new ItemDao(this);
        etNickname = findViewById(R.id.et_nickname);
        etPhone = findViewById(R.id.et_phone);
        switchTip = findViewById(R.id.switch_tip);
        tvDataCount = findViewById(R.id.tv_data_count);

        findViewById(R.id.iv_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_save).setOnClickListener(v -> saveProfile());
        MaterialButton btnClear = findViewById(R.id.btn_clear_history);
        btnClear.setOnClickListener(v -> confirmClearHistory());

        etNickname.setText(UserPrefs.getNickname(this));
        etPhone.setText(UserPrefs.getPhone(this));

        // 先设置状态再监听，避免初始化时误写一次
        switchTip.setChecked(UserPrefs.isBroadcastTipEnabled(this));
        switchTip.setOnCheckedChangeListener((buttonView, isChecked) -> {
            UserPrefs.setBroadcastTipEnabled(this, isChecked);
            Toast.makeText(this, isChecked ? "已开启数据变化提示" : "已关闭数据变化提示",
                    Toast.LENGTH_SHORT).show();
        });
        refreshDataCount();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDataCount();
    }

    private void refreshDataCount() {
        int total = dao.count(null, null);
        int history = 0;
        for (Long id : HistoryStore.getIds(this)) {
            if (dao.getItem(id) != null) {
                history++;
            }
        }
        tvDataCount.setText("本地已保存 " + total + " 条信息 · 浏览记录 " + history + " 条");
    }

    private void saveProfile() {
        String nickname = etNickname.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (TextUtils.isEmpty(nickname)) {
            etNickname.setError("请填写昵称");
            etNickname.requestFocus();
            return;
        }
        if (nickname.length() < 2) {
            etNickname.setError("昵称至少 2 个字符");
            etNickname.requestFocus();
            return;
        }
        if (!PHONE.matcher(phone).matches()) {
            etPhone.setError("请输入 11 位手机号");
            etPhone.requestFocus();
            return;
        }

        UserPrefs.saveProfile(this, nickname, phone);
        User user = new User(1L, nickname, phone);
        dao.updateUser(user);

        Toast.makeText(this, "资料已保存，新发布的信息会默认带出该联系方式",
                Toast.LENGTH_SHORT).show();
        finish();
    }

    private void confirmClearHistory() {
        new AlertDialog.Builder(this, R.style.Theme_CampusLostFound_Dialog)
                .setTitle("清空浏览记录")
                .setMessage("只会清空 SharedPreferences 中的浏览记录，不会删除发布的失物/招领信息。")
                .setNegativeButton("取消", null)
                .setPositiveButton("清空", (dialog, which) -> {
                    HistoryStore.clear(this);
                    refreshDataCount();
                    Toast.makeText(this, "浏览记录已清空", Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}
