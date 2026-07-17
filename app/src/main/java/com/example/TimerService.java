package com.example;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.CountDownTimer;
import android.os.IBinder;
import android.os.Vibrator;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TimerService extends Service {
    public static final String CHANNEL_ID = "FocusTimerChannel";
    public static final int NOTIFICATION_ID = 1001;

    public static final String ACTION_START = "com.example.ACTION_START";
    public static final String ACTION_PAUSE = "com.example.ACTION_PAUSE";
    public static final String ACTION_RESUME = "com.example.ACTION_RESUME";
    public static final String ACTION_STOP = "com.example.ACTION_STOP";
    public static final String ACTION_LOAD_ACTIVITY = "com.example.ACTION_LOAD_ACTIVITY";

    private CountDownTimer countDownTimer;
    private PlannerManager plannerManager;
    private HistoryManager historyManager;
    private SettingsManager settingsManager;
    private PlannerActivityItem activeActivity;
    
    private long remainingMillis;
    private boolean isRunning = false;

    @Override
    public void onCreate() {
        super.onCreate();
        plannerManager = new PlannerManager(this);
        historyManager = new HistoryManager(this);
        settingsManager = new SettingsManager(this);
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getAction() != null) {
            String action = intent.getAction();
            activeActivity = plannerManager.getActiveActivity();
            
            if (activeActivity != null) {
                switch (action) {
                    case ACTION_START:
                    case ACTION_RESUME:
                        startTimer(activeActivity.remainingSeconds * 1000);
                        break;
                    case ACTION_LOAD_ACTIVITY:
                        if (settingsManager.isNotificationsEnabled()) {
                            showLoadedNotification();
                        }
                        break;
                    case ACTION_PAUSE:
                        pauseTimer();
                        break;
                    case ACTION_STOP:
                        stopTimer(true);
                        break;
                }
            }
        }
        return START_STICKY;
    }

    private void startTimer(long millis) {
        if (countDownTimer != null) countDownTimer.cancel();
        
        isRunning = true;
        remainingMillis = millis;
        
        if (activeActivity.startTime == null || activeActivity.startTime.isEmpty()) {
            activeActivity.startTime = new SimpleDateFormat("hh:mm a", Locale.US).format(new Date());
        }
        
        syncState("Running");
        
        // Always call startForeground to satisfy Service requirements if started via startForegroundService,
        // but respect the notification switch by using buildNotification() which we can adjust or just rely on 
        // the fact that we should always show a notification for a foreground service.
        // If notifications are OFF, we might want to still show it but minimal?
        // Requirement: "Running Timer notification should appear" when ON. "If OFF, no notifications should be shown."
        // This is a conflict for Foreground Services on Android.
        // We will assume that if they want NO notifications, they are okay with the service being background (handled in HomeFragment).
        // But if it reaches here and we are in startTimer, we should at least show it if enabled.
        
        if (settingsManager.isNotificationsEnabled()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(NOTIFICATION_ID, buildNotification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            } else {
                startForeground(NOTIFICATION_ID, buildNotification());
            }
        } else {
            // If notifications are disabled, we don't call startForeground.
            // This assumes the service was NOT started via startForegroundService.
            // If it was, this will crash on newer Android.
            // We should ensure HomeFragment respects this.
        }

        countDownTimer = new CountDownTimer(millis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingMillis = millisUntilFinished;
                activeActivity.remainingSeconds = remainingMillis / 1000;
                plannerManager.updateActivityStatus(activeActivity.id, "Running", activeActivity.remainingSeconds);
                if (settingsManager.isNotificationsEnabled()) {
                    updateNotification();
                }
                Intent intent = new Intent("PLANNER_STATUS_UPDATE");
                intent.setPackage(getPackageName());
                sendBroadcast(intent);
            }

            @Override
            public void onFinish() {
                onTimerFinished();
            }
        }.start();
    }

    private void pauseTimer() {
        isRunning = false;
        if (countDownTimer != null) countDownTimer.cancel();
        syncState("Paused");
        if (settingsManager.isNotificationsEnabled()) {
            updateNotification();
        }
    }

    private void stopTimer(boolean showNotification) {
        isRunning = false;
        if (countDownTimer != null) countDownTimer.cancel();
        saveToHistory("Stopped");
        syncState("Stopped");
        
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.cancel(NOTIFICATION_ID);
            if (showNotification && settingsManager.isNotificationsEnabled()) {
                showStoppedNotification();
            }
        }
        
        stopForeground(true);
        stopSelf();
    }

    private void onTimerFinished() {
        isRunning = false;
        activeActivity.remainingSeconds = 0;
        saveToHistory("Completed");
        syncState("Completed");
        
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.cancel(NOTIFICATION_ID);
            showFinishedNotification();
        }
        
        stopForeground(true);
        stopSelf();
    }

    private void syncState(String status) {
        if (activeActivity != null) {
            activeActivity.status = status;
            plannerManager.updateActivityStatus(activeActivity.id, status, activeActivity.remainingSeconds);
            Intent intent = new Intent("PLANNER_STATUS_UPDATE");
            intent.setPackage(getPackageName());
            sendBroadcast(intent);
        }
    }

    private void updateNotification() {
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, buildNotification());
        }
    }

    private Notification buildNotification() {
        Intent notificationIntent = new Intent(this, MainActivity.class);
        notificationIntent.putExtra("NAVIGATE_TO", "HOME");
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String title = activeActivity.name;
        String icon = activeActivity.category != null && !activeActivity.category.isEmpty() ? activeActivity.category.split(" ")[0] : "🕒";
        String statusText = isRunning ? getString(R.string.status_running) : getString(R.string.status_paused);
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(icon + " " + title)
                .setContentText(getString(R.string.remaining) + ": " + formatTime(remainingMillis / 1000) + " | " + statusText)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentIntent(pendingIntent)
                .setOnlyAlertOnce(true)
                .setOngoing(isRunning)
                .setPriority(NotificationCompat.PRIORITY_LOW);

        if (isRunning) {
            builder.addAction(android.R.drawable.ic_media_pause, getString(R.string.pause), getPendingAction(ACTION_PAUSE));
        } else {
            builder.addAction(android.R.drawable.ic_media_play, getString(R.string.resume), getPendingAction(ACTION_RESUME));
        }
        builder.addAction(android.R.drawable.ic_menu_close_clear_cancel, getString(R.string.stop), getPendingAction(ACTION_STOP));

        return builder.build();
    }

    private void showLoadedNotification() {
        if (activeActivity == null) return;
        
        Intent notificationIntent = new Intent(this, MainActivity.class);
        notificationIntent.putExtra("NAVIGATE_TO", "HOME");
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String icon = activeActivity.category != null && !activeActivity.category.isEmpty() ? activeActivity.category.split(" ")[0] : "📚";
        String contentText = getString(R.string.notif_loaded_text);
        
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(icon + " " + getString(R.string.notif_loaded_title))
                .setContentText(activeActivity.name + "\n" + contentText)
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText(activeActivity.name + "\n" + contentText))
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build();

        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, notification);
        }
    }

    private PendingIntent getPendingAction(String action) {
        Intent intent = new Intent(this, TimerService.class).setAction(action);
        return PendingIntent.getService(this, action.hashCode(), intent, PendingIntent.FLAG_IMMUTABLE);
    }

    private void showFinishedNotification() {
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        
        if (settingsManager.isNotificationsEnabled()) {
            String title = getString(R.string.notif_completed_title);
            String message = getString(R.string.notif_completed_text, activeActivity.name);

            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle("🎉 " + title)
                    .setContentText(message)
                    .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setDefaults(Notification.DEFAULT_ALL)
                    .setAutoCancel(true);

            if (manager != null) manager.notify(1002, builder.build());
        }

        if (settingsManager.isSoundEnabled()) {
            try {
                Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
                if (soundUri == null) {
                    soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
                }
                RingtoneManager.getRingtone(this, soundUri).play();
            } catch (Exception e) {}
        }
        
        if (settingsManager.isVibrationEnabled()) {
            Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (v != null) v.vibrate(1000);
        }
    }

    private void showStoppedNotification() {
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        String title = getString(R.string.notif_stopped_title);
        String message = getString(R.string.notif_stopped_text, activeActivity.name);
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true);

        if (manager != null) manager.notify(1003, builder.build());
    }

    private void saveToHistory(String status) {
        HistoryItem item = new HistoryItem();
        item.type = "Planner";
        item.activityName = activeActivity.name;
        item.category = activeActivity.category;
        item.duration = formatTime(activeActivity.durationSeconds);
        item.actualTime = formatTime(activeActivity.durationSeconds - activeActivity.remainingSeconds);
        item.date = new SimpleDateFormat("dd MMM yyyy", Locale.US).format(new Date());
        item.startTime = activeActivity.startTime;
        item.endTime = new SimpleDateFormat("hh:mm a", Locale.US).format(new Date());
        item.status = status;
        historyManager.addHistoryItem(item);
    }

    private String formatTime(long seconds) {
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) { return null; }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "FocusFlow", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Notifications for focus sessions");
            
            // Enable sound and vibration on the channel configuration for importance HIGH
            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            channel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), audioAttributes);
            channel.enableVibration(true);

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }
}
