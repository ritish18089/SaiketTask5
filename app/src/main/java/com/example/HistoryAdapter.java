package com.example;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    public interface OnHistoryClickListener {
        void onDelete(HistoryItem item, int position);
    }

    private List<HistoryItem> historyList;
    private OnHistoryClickListener listener;

    public HistoryAdapter(List<HistoryItem> historyList, OnHistoryClickListener listener) {
        this.historyList = historyList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HistoryItem item = historyList.get(position);
        
        String icon = "🕒";
        if ("Stopwatch".equals(item.type)) icon = "⏱";
        else if ("Planner".equals(item.type)) icon = "📅";
        
        holder.textTypeIcon.setText(icon);
        holder.textType.setText(item.activityName != null && !item.activityName.isEmpty() ? item.activityName : item.type);
        holder.textDate.setText(item.date);
        holder.textCategory.setText(item.category);
        holder.textDuration.setText(item.duration);
        holder.textStart.setText(item.startTime);
        holder.textEnd.setText(item.endTime);
        holder.chipStatus.setText(item.status);
        
        if (item.type.equals("Stopwatch")) {
            holder.layoutLaps.setVisibility(View.VISIBLE);
            holder.textLaps.setText(String.valueOf(item.laps));
        } else {
            holder.layoutLaps.setVisibility(View.GONE);
        }

        holder.btnDelete.setOnClickListener(v -> listener.onDelete(item, position));
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textTypeIcon, textType, textDate, textCategory, textDuration, textStart, textEnd, textLaps;
        Chip chipStatus;
        View layoutLaps;
        MaterialButton btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);
            textTypeIcon = itemView.findViewById(R.id.text_type_icon);
            textType = itemView.findViewById(R.id.text_history_type);
            textDate = itemView.findViewById(R.id.text_history_date);
            textCategory = itemView.findViewById(R.id.text_history_category);
            textDuration = itemView.findViewById(R.id.text_history_duration);
            textStart = itemView.findViewById(R.id.text_history_start);
            textEnd = itemView.findViewById(R.id.text_history_end);
            textLaps = itemView.findViewById(R.id.text_history_laps);
            chipStatus = itemView.findViewById(R.id.chip_history_status);
            layoutLaps = itemView.findViewById(R.id.layout_laps);
            btnDelete = itemView.findViewById(R.id.btn_delete_history);
        }
    }
}
