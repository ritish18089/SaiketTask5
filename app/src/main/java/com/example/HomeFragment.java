package com.example;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {

    // Section 1: Current Activity UI
    private TextView textCurrentIcon, textCurrentName, textCurrentCategory, textCurrentStatus;
    
    // Section 2: Timer UI
    private TextView textTimerDisplay;
    private CircularProgressIndicator timerProgress;
    private MaterialButton btnTimerStart, btnTimerStop, btnTimerReset;

    // Section 3: Stopwatch UI
    private TextView textStopwatchDisplay;
    private MaterialButton btnStopwatchStart, btnStopwatchStop, btnStopwatchReset, btnStopwatchLap;
    private RecyclerView recyclerLaps;
    private LapAdapter lapAdapter;
    private List<String> lapList = new ArrayList<>();

    // Section 4: Summary UI
    private CircularProgressIndicator summaryProgress;
    private TextView textSummaryFocusTime, textSummaryCompleted, textSummaryPending, textSummaryRunning;

    // Managers
    private PlannerManager plannerManager;
    private HistoryManager historyManager;

    // Timer logic
    private long timerTotalSeconds = 0;
    private long timerRemainingSeconds = 0;
    private boolean isTimerRunning = false;
    private PlannerActivityItem activeActivity;
    
    // Stopwatch logic
    private long stopwatchSeconds = 0;
    private boolean isStopwatchRunning = false;
    private final Handler stopwatchHandler = new Handler(Looper.getMainLooper());
    private Runnable stopwatchRunnable;
    private String stopwatchStartTime;

    private final BroadcastReceiver statusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("PLANNER_STATUS_UPDATE".equals(intent.getAction())) {
                refreshState();
            }
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        plannerManager = new PlannerManager(requireContext());
        historyManager = new HistoryManager(requireContext());

        // Initialize Section 1
        textCurrentIcon = view.findViewById(R.id.text_current_activity_icon);
        textCurrentName = view.findViewById(R.id.text_current_activity_name);
        textCurrentCategory = view.findViewById(R.id.text_current_activity_category);
        textCurrentStatus = view.findViewById(R.id.text_current_activity_status);

        // Initialize Section 2
        textTimerDisplay = view.findViewById(R.id.text_timer_display);
        timerProgress = view.findViewById(R.id.timer_progress);
        btnTimerStart = view.findViewById(R.id.btn_timer_start);
        btnTimerStop = view.findViewById(R.id.btn_timer_stop);
        btnTimerReset = view.findViewById(R.id.btn_timer_reset);

        // Initialize Section 3
        textStopwatchDisplay = view.findViewById(R.id.text_stopwatch_display);
        btnStopwatchStart = view.findViewById(R.id.btn_stopwatch_start);
        btnStopwatchStop = view.findViewById(R.id.btn_stopwatch_stop);
        btnStopwatchReset = view.findViewById(R.id.btn_stopwatch_reset);
        btnStopwatchLap = view.findViewById(R.id.btn_stopwatch_lap);
        recyclerLaps = view.findViewById(R.id.recycler_laps);

        // Initialize Section 4
        summaryProgress = view.findViewById(R.id.summary_overall_progress);
        textSummaryFocusTime = view.findViewById(R.id.summary_focus_time);
        textSummaryCompleted = view.findViewById(R.id.summary_completed);
        textSummaryPending = view.findViewById(R.id.summary_pending);
        textSummaryRunning = view.findViewById(R.id.summary_running);

        setupTimer();
        setupStopwatch();
        refreshState();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshState();
        IntentFilter filter = new IntentFilter("PLANNER_STATUS_UPDATE");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requireContext().registerReceiver(statusReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            requireContext().registerReceiver(statusReceiver, filter);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        try {
            requireContext().unregisterReceiver(statusReceiver);
        } catch (Exception e) {}
    }

    private void refreshState() {
        activeActivity = plannerManager.getActiveActivity();
        if (activeActivity != null) {
            String icon = activeActivity.category != null && !activeActivity.category.isEmpty() ? activeActivity.category.split(" ")[0] : "📚";
            textCurrentIcon.setText(icon);
            textCurrentName.setText(activeActivity.name);
            textCurrentCategory.setText(activeActivity.category);
            textCurrentStatus.setText(getTranslatedStatus(activeActivity.status));
            
            timerTotalSeconds = activeActivity.durationSeconds;
            timerRemainingSeconds = activeActivity.remainingSeconds;
            isTimerRunning = "Running".equals(activeActivity.status);
            
            updateTimerUI();
            updateStartButtonUI();
        } else {
            textCurrentIcon.setText("🕒");
            textCurrentName.setText(getString(R.string.no_active_activity));
            textCurrentCategory.setText(getString(R.string.select_from_planner));
            textCurrentStatus.setText(getString(R.string.status_pending));
            isTimerRunning = false;
            updateStartButtonUI();
        }
        updateSummary();
    }

    private String getTranslatedStatus(String status) {
        if (status == null) return getString(R.string.status_pending);
        switch (status) {
            case "Running": return getString(R.string.status_running);
            case "Paused": return getString(R.string.status_paused);
            case "Stopped": return getString(R.string.status_stopped);
            case "Completed": return getString(R.string.status_completed);
            default: return getString(R.string.status_pending);
        }
    }

    private void updateSummary() {
        List<PlannerActivityItem> activities = plannerManager.getActivities();
        int completed = 0, pending = 0, running = 0;
        long totalFocusSeconds = 0;
        
        for (PlannerActivityItem a : activities) {
            totalFocusSeconds += (a.durationSeconds - a.remainingSeconds);
            switch (a.status) {
                case "Completed": completed++; break;
                case "Running": running++; break;
                case "Paused": running++; break;
                default: pending++; break;
            }
        }
        
        textSummaryFocusTime.setText(getString(R.string.focus_time) + String.format(Locale.US, ": %.1fh", totalFocusSeconds / 3600.0));
        textSummaryCompleted.setText(getString(R.string.completed) + ": " + completed);
        textSummaryPending.setText(getString(R.string.pending) + ": " + pending);
        textSummaryRunning.setText(getString(R.string.running) + ": " + (running > 0 ? getString(R.string.yes) : getString(R.string.no)));
        
        int total = activities.size();
        summaryProgress.setProgress(total == 0 ? 0 : (completed * 100) / total, true);
    }

    private void updateStartButtonUI() {
        if (isTimerRunning) {
            btnTimerStart.setText(R.string.pause);
            btnTimerStart.setIconResource(android.R.drawable.ic_media_pause);
        } else if (activeActivity != null && "Paused".equals(activeActivity.status)) {
            btnTimerStart.setText(R.string.resume);
            btnTimerStart.setIconResource(android.R.drawable.ic_media_play);
        } else {
            btnTimerStart.setText(R.string.start);
            btnTimerStart.setIconResource(android.R.drawable.ic_media_play);
        }
    }

    private void setupTimer() {
        btnTimerStart.setOnClickListener(v -> {
            if (activeActivity != null) {
                if (isTimerRunning) {
                    sendServiceAction(TimerService.ACTION_PAUSE);
                } else if ("Paused".equals(activeActivity.status)) {
                    sendServiceAction(TimerService.ACTION_RESUME);
                } else {
                    sendServiceAction(TimerService.ACTION_START);
                }
            }
        });

        btnTimerStop.setOnClickListener(v -> {
            if (activeActivity != null) {
                sendServiceAction(TimerService.ACTION_STOP);
            }
        });

        btnTimerReset.setOnClickListener(v -> {
            if (activeActivity != null) {
                sendServiceAction(TimerService.ACTION_STOP);
                plannerManager.updateActivityStatus(activeActivity.id, "Pending", activeActivity.durationSeconds);
                refreshState();
            }
        });
    }

    private void sendServiceAction(String action) {
        SettingsManager settingsManager = new SettingsManager(requireContext());
        boolean notificationsEnabled = settingsManager.isNotificationsEnabled();
        Intent intent = new Intent(requireContext(), TimerService.class).setAction(action);
        if (notificationsEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && (TimerService.ACTION_START.equals(action) || TimerService.ACTION_RESUME.equals(action))) {
            requireContext().startForegroundService(intent);
        } else {
            requireContext().startService(intent);
        }
    }

    private void updateTimerUI() {
        long h = timerRemainingSeconds / 3600;
        long m = (timerRemainingSeconds % 3600) / 60;
        long s = timerRemainingSeconds % 60;
        textTimerDisplay.setText(String.format(Locale.US, "%02d:%02d:%02d", h, m, s));
        
        if (timerTotalSeconds > 0) {
            int progress = (int) ((timerRemainingSeconds * 100) / timerTotalSeconds);
            timerProgress.setProgress(progress, true);
        } else {
            timerProgress.setProgress(0, true);
        }
    }

    private void setupStopwatch() {
        lapList = new ArrayList<>();
        lapAdapter = new LapAdapter(lapList);
        recyclerLaps.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerLaps.setAdapter(lapAdapter);

        btnStopwatchStart.setOnClickListener(v -> {
            if (isStopwatchRunning) stopStopwatch();
            else startStopwatch();
        });
        btnStopwatchStop.setOnClickListener(v -> stopStopwatch());
        btnStopwatchReset.setOnClickListener(v -> resetStopwatch());
        btnStopwatchLap.setOnClickListener(v -> recordLap());

        stopwatchRunnable = new Runnable() {
            @Override
            public void run() {
                stopwatchSeconds++;
                updateStopwatchUI();
                stopwatchHandler.postDelayed(this, 1000);
            }
        };
    }

    private void startStopwatch() {
        if (!isStopwatchRunning) {
            if (stopwatchStartTime == null) {
                stopwatchStartTime = new SimpleDateFormat("hh:mm a", Locale.US).format(new Date());
            }
            isStopwatchRunning = true;
            btnStopwatchStart.setText(R.string.pause);
            stopwatchHandler.postDelayed(stopwatchRunnable, 1000);
        }
    }

    private void stopStopwatch() {
        if (isStopwatchRunning) {
            isStopwatchRunning = false;
            btnStopwatchStart.setText(R.string.start);
            stopwatchHandler.removeCallbacks(stopwatchRunnable);
        }
    }

    private void resetStopwatch() {
        if (stopwatchSeconds > 0) {
            saveStopwatchHistory(getString(R.string.status_stopped));
        }
        stopStopwatch();
        stopwatchSeconds = 0;
        lapList.clear();
        lapAdapter.notifyDataSetChanged();
        stopwatchStartTime = null;
        updateStopwatchUI();
    }

    private void saveStopwatchHistory(String status) {
        if (stopwatchStartTime == null) return;
        HistoryItem item = new HistoryItem();
        item.type = "Stopwatch";
        item.activityName = getString(R.string.stopwatch_session);
        item.duration = formatTime(stopwatchSeconds);
        item.actualTime = formatTime(stopwatchSeconds);
        item.date = new SimpleDateFormat("dd MMM yyyy", Locale.US).format(new Date());
        item.startTime = stopwatchStartTime;
        item.endTime = new SimpleDateFormat("hh:mm a", Locale.US).format(new Date());
        item.status = status;
        item.laps = lapList.size();
        historyManager.addHistoryItem(item);
        stopwatchStartTime = null;
    }

    private void recordLap() {
        if (isStopwatchRunning || stopwatchSeconds > 0) {
            long h = stopwatchSeconds / 3600;
            long m = (stopwatchSeconds % 3600) / 60;
            long s = stopwatchSeconds % 60;
            String time = String.format(Locale.US, "%02d:%02d:%02d", h, m, s);
            lapList.add(0, time);
            lapAdapter.notifyItemInserted(0);
            recyclerLaps.scrollToPosition(0);
        }
    }

    private void updateStopwatchUI() {
        long h = stopwatchSeconds / 3600;
        long m = (stopwatchSeconds % 3600) / 60;
        long s = stopwatchSeconds % 60;
        textStopwatchDisplay.setText(String.format(Locale.US, "%02d:%02d:%02d", h, m, s));
    }

    private String formatTime(long seconds) {
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        stopwatchHandler.removeCallbacks(stopwatchRunnable);
    }
}
