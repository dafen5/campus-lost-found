package com.example.campuslostfound;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campuslostfound.adapter.ItemAdapter;
import com.example.campuslostfound.db.ItemDao;
import com.example.campuslostfound.model.Item;
import com.example.campuslostfound.util.Constants;
import com.example.campuslostfound.util.UserPrefs;

import java.util.List;
import java.util.Locale;

/**
 * 主界面：列表、搜索、类型/类别筛选、广播自动刷新。
 */
public class MainActivity extends AppCompatActivity {

    private ItemDao dao;
    private ItemAdapter adapter;

    private RecyclerView rvItems;
    private TextView tvEmpty;
    private TextView tvStats;
    private TextView tvGreeting;
    private EditText etSearch;
    private RadioGroup rgType;
    private Spinner spCategory;

    private String keyword = "";
    private String type = null;
    private String category = null;

    private BroadcastReceiver itemReceiver;
    private boolean receiverRegistered;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dao = new ItemDao(this);
        rvItems = findViewById(R.id.rv_items);
        tvEmpty = findViewById(R.id.tv_empty);
        tvStats = findViewById(R.id.tv_stats);
        tvGreeting = findViewById(R.id.tv_greeting);
        etSearch = findViewById(R.id.et_search);
        rgType = findViewById(R.id.rg_type);
        spCategory = findViewById(R.id.sp_category);

        adapter = new ItemAdapter(this);
        rvItems.setLayoutManager(new LinearLayoutManager(this));
        rvItems.setAdapter(adapter);
        adapter.setOnItemClickListener(item -> openDetail(item.getId()));

        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(
                this, R.array.categories, android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(categoryAdapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                keyword = s.toString().trim();
                loadItems();
            }
        });

        rgType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_lost) {
                type = Constants.TYPE_LOST;
            } else if (checkedId == R.id.rb_found) {
                type = Constants.TYPE_FOUND;
            } else {
                type = null;
            }
            loadItems();
        });

        spCategory.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                category = position == 0 ? null : parent.getItemAtPosition(position).toString();
                loadItems();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                category = null;
            }
        });

        findViewById(R.id.fab_add).setOnClickListener(v ->
                startActivity(new Intent(this, ItemEditActivity.class)));
        findViewById(R.id.tv_history_action).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.tv_settings_action).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));

        registerItemReceiver();
    }

    @Override
    protected void onResume() {
        super.onResume();
        tvGreeting.setText(String.format(Locale.CHINA,
                "你好，%s · 发布或浏览信息后列表会自动刷新", UserPrefs.getNickname(this)));
        loadItems();
    }

    private void loadItems() {
        List<Item> items = dao.queryItems(keyword, type, category);
        adapter.setItems(items);
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        int total = dao.count(null, null);
        int lost = dao.count(Constants.TYPE_LOST, null);
        int found = dao.count(Constants.TYPE_FOUND, null);
        int matched = dao.count(null, Constants.STATUS_MATCHED);
        tvStats.setText(String.format(Locale.CHINA,
                "全部 %d 条 · 寻物 %d · 招领 %d · 已匹配 %d", total, lost, found, matched));
    }

    private void registerItemReceiver() {
        itemReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (Constants.ACTION_ITEM_CHANGED.equals(intent.getAction())) {
                    loadItems();
                    if (UserPrefs.isBroadcastTipEnabled(MainActivity.this)) {
                        Toast.makeText(MainActivity.this,
                                "收到数据变化广播，列表已自动刷新", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        };
        IntentFilter filter = new IntentFilter(Constants.ACTION_ITEM_CHANGED);
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(itemReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(itemReceiver, filter);
        }
        receiverRegistered = true;
    }

    private void openDetail(long itemId) {
        Intent intent = new Intent(this, ItemDetailActivity.class);
        intent.putExtra(Constants.EXTRA_ITEM_ID, itemId);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        if (receiverRegistered && itemReceiver != null) {
            unregisterReceiver(itemReceiver);
        }
        super.onDestroy();
    }
}
