package com.example;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StatisticsFragment extends Fragment {

    private TextView textDailyHours, textWeeklyHours, textMonthlyHours, textCompletedCount, textCompletionRate;
    private LinearProgressIndicator progressDaily, progressCompletionRate;
    private HistoryManager historyManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_statistics, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        textDailyHours = view.findViewById(R.id.text_daily_hours);
        textWeeklyHours = view.findViewById(R.id.text_weekly_hours);
        textMonthlyHours = view.findViewById(R.id.text_monthly_hours);
        textCompletedCount = view.findViewById(R.id.text_completed_count);
        textCompletionRate = view.findViewById(R.id.text_completion_rate);
        progressDaily = view.findViewById(R.id.progress_daily);
        progressCompletionRate = view.findViewById(R.id.progress_completion_rate);

        historyManager = new HistoryManager(requireContext());
        calculateStatistics();
    }

    private void calculateStatistics() {
        List<HistoryItem> history = historyManager.getHistory();
        String today = new SimpleDateFormat("dd MMM yyyy", Locale.US).format(new Date());
        
        long dailySeconds = 0;
        long weeklySeconds = 0;
        long monthlySeconds = 0;
        int completedCount = 0;
        int totalCount = history.size();

        for (HistoryItem item : history) {
            long seconds = parseTimeToSeconds(item.actualTime);
            if (item.date.equals(today)) {
                dailySeconds += seconds;
            }
            // Simplified weekly/monthly logic for now
            weeklySeconds += seconds; 
            monthlySeconds += seconds;

            if ("Completed".equals(item.status)) {
                completedCount++;
            }
        }

        double dailyHours = dailySeconds / 3600.0;
        textDailyHours.setText(String.format(Locale.US, "%.1fh", dailyHours));
        progressDaily.setProgress((int) Math.min(100, (dailyHours / 8.0) * 100));

        textWeeklyHours.setText(String.format(Locale.US, "%.1fh", weeklySeconds / 3600.0));
        textMonthlyHours.setText(String.format(Locale.US, "%.1fh", monthlySeconds / 3600.0));
        
        textCompletedCount.setText(String.valueOf(completedCount));
        
        int completionRate = totalCount == 0 ? 0 : (completedCount * 100) / totalCount;
        textCompletionRate.setText(completionRate + "%");
        progressCompletionRate.setProgress(completionRate);
    }

    private long parseTimeToSeconds(String time) {
        if (time == null || time.isEmpty()) return 0;
        try {
            String[] parts = time.split(":");
            if (parts.length == 3) {
                return Long.parseLong(parts[0]) * 3600 + Long.parseLong(parts[1]) * 60 + Long.parseLong(parts[2]);
            }
        } catch (Exception e) {}
        return 0;
    }
}
