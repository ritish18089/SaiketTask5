package com.example;

public class PlannerActivityItem {
    public String id;
    public String name;
    public long durationSeconds;
    public long remainingSeconds;
    public String category; // Study, Work, Exercise, Reading, Gaming, Sleep, Meeting, Custom
    public String color;    // Hex color string
    public String notes;
    public String startTime;
    public String endTime;
    public String status;   // "Pending", "Running", "Paused", "Stopped", "Completed"
    public int order;

    public PlannerActivityItem() {
        this.status = "Pending";
    }
    
    public int getProgress() {
        if (durationSeconds <= 0) return 0;
        return (int) (((durationSeconds - remainingSeconds) * 100) / durationSeconds);
    }
}
