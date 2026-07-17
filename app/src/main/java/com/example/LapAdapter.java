package com.example;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class LapAdapter extends RecyclerView.Adapter<LapAdapter.ViewHolder> {
    private List<String> laps;

    public LapAdapter(List<String> laps) {
        this.laps = laps;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lap, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.textLapNumber.setText("Lap " + (laps.size() - position));
        holder.textLapTime.setText(laps.get(position));
    }

    @Override
    public int getItemCount() {
        return laps.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textLapNumber;
        TextView textLapTime;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textLapNumber = itemView.findViewById(R.id.text_lap_number);
            textLapTime = itemView.findViewById(R.id.text_lap_time);
        }
    }
}
