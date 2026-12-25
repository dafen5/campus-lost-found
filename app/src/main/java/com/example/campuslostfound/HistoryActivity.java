package com.example.campuslostfound;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campuslostfound.adapter.ItemAdapter;
import com.example.campuslostfound.db.ItemDao;
import com.example.campuslostfound.model.Item;
import com.example.campuslostfound.util.Constants;
import com.example.campuslostfound.util.HistoryStore;

import java.util.ArrayList;
import java.util.List;

/**
 * 浏览记录页：从 SharedPreferences 取出最近浏览的 id，再回查数据库展示。
 */
public class HistoryActivity extends AppCompatActivity {

    private ItemDao dao;
    private ItemAdapter adapter;
    private TextView tvEmpty;
    private RecyclerView rvHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        dao = new ItemDao(this);
        rvHistory = findViewById(R.id.rv_history);
        tvEmpty = findViewById(R.id.tv_empty_history);

        adapter = new ItemAdapter(this);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        rvHistory.setAdapter(adapter);
        adapter.setOnItemClickListener(item -> {
            Intent intent = new Intent(this, ItemDetailActivity.class);
            intent.putExtra(Constants.EXTRA_ITEM_ID, item.getId());
            startActivity(intent);
        });

        findViewById(R.id.iv_back).setOnClickListener(v -> finish());
        findViewById(R.id.tv_clear).setOnClickListener(v -> confirmClear());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHistory();
    }

    private void loadHistory() {
        List<Item> items = new ArrayList<>();
        // 删除过的商品不再出现在浏览记录中，同时清理失效的 id
        for (Long id : HistoryStore.getIds(this)) {
            Item item = dao.getItem(id);
            if (item != null) {
                items.add(item);
            } else {
                HistoryStore.remove(this, id);
            }
        }
        adapter.setItems(items);
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void confirmClear() {
        if (HistoryStore.getIds(this).isEmpty()) {
            Toast.makeText(this, "浏览记录已经是空的", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this, R.style.Theme_CampusLostFound_Dialog)
                .setTitle("清空浏览记录")
                .setMessage("确定要清空所有浏览记录吗？")
                .setNegativeButton("取消", null)
                .setPositiveButton("清空", (dialog, which) -> {
                    HistoryStore.clear(this);
                    loadHistory();
                    Toast.makeText(this, "浏览记录已清空", Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}
