package com.example;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.List;
import java.util.Locale;

public class PlannerAdapter extends RecyclerView.Adapter<PlannerAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onStartFocus(PlannerActivityItem item, int position);
        void onEdit(PlannerActivityItem item, int position);
        void onDelete(PlannerActivityItem item, int position);
    }

    private List<PlannerActivityItem> activities;
    private OnItemClickListener listener;

    public PlannerAdapter(List<PlannerActivityItem> activities, OnItemClickListener listener) {
        this.activities = activities;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_planner_activity, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PlannerActivityItem item = activities.get(position);
        holder.textName.setText(item.name);
        holder.textCategoryIcon.setText(item.category != null && !item.category.isEmpty() ? item.category.split(" ")[0] : "📚");
        holder.textStatus.setText(item.status);
        holder.textDuration.setText(formatTime(item.durationSeconds));
        
        if (item.color != null && !item.color.isEmpty()) {
            try {
                holder.colorIndicator.setBackgroundColor(android.graphics.Color.parseColor(item.color));
            } catch (Exception e) {}
        }

        holder.btnStartFocus.setOnClickListener(v -> listener.onStartFocus(item, position));
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(item, position));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(item, position));
    }

    private String formatTime(long totalSeconds) {
        long h = totalSeconds / 3600;
        long m = (totalSeconds % 3600) / 60;
        long s = totalSeconds % 60;
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s);
    }

    @Override
    public int getItemCount() {
        return activities.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textName, textStatus, textDuration, textCategoryIcon;
        View colorIndicator;
        MaterialButton btnStartFocus, btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.text_activity_name);
            textStatus = itemView.findViewById(R.id.text_status);
            textDuration = itemView.findViewById(R.id.text_duration);
            textCategoryIcon = itemView.findViewById(R.id.text_category_icon);
            colorIndicator = itemView.findViewById(R.id.color_indicator);
            btnStartFocus = itemView.findViewById(R.id.btn_start_focus);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}
