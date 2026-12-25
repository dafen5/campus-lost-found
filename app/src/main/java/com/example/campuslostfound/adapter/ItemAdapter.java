package com.example.campuslostfound.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campuslostfound.R;
import com.example.campuslostfound.model.Item;
import com.example.campuslostfound.util.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * 失物/招领列表适配器，使用 ViewHolder 复用视图。
 */
public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Item item);
    }

    private final Context context;
    private final List<Item> items = new ArrayList<>();
    private OnItemClickListener listener;

    public ItemAdapter(Context context) {
        this.context = context;
    }

    public void setItems(List<Item> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_lost_found, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        Item item = items.get(position);
        holder.tvType.setText(item.getType());
        if (Constants.TYPE_LOST.equals(item.getType())) {
            holder.tvType.setBackgroundResource(R.drawable.bg_tag_lost);
            holder.tvType.setTextColor(context.getColor(R.color.orange));
        } else {
            holder.tvType.setBackgroundResource(R.drawable.bg_tag_found);
            holder.tvType.setTextColor(context.getColor(R.color.green_text));
        }
        holder.tvCategory.setText(item.getCategory());
        holder.tvTitle.setText(item.getTitle());
        holder.tvDescription.setText(item.getDescription());
        holder.tvTime.setText(item.getPublishTime());
        holder.tvContact.setText("联系：" + item.getContact());

        boolean matched = Constants.STATUS_MATCHED.equals(item.getStatus());
        holder.tvStatus.setText(matched ? "已匹配" : "未匹配");
        holder.tvStatus.setBackgroundResource(matched
                ? R.drawable.bg_tag_matched : R.drawable.bg_tag_unmatched);
        holder.tvStatus.setTextColor(context.getColor(
                matched ? R.color.green_text : R.color.red_text));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        final TextView tvType;
        final TextView tvCategory;
        final TextView tvStatus;
        final TextView tvTitle;
        final TextView tvDescription;
        final TextView tvTime;
        final TextView tvContact;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tv_type);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvContact = itemView.findViewById(R.id.tv_contact);
        }
    }
}
