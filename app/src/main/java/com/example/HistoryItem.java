package com.example;

public class HistoryItem {
    public String id;
    public String type; // "Timer", "Stopwatch", "Planner"
    public String activityName;
    public String category;
    public String duration; // Total duration
    public String actualTime; // Spent time
    public String date;
    public String startTime;
    public String endTime;
    public String status; // "Completed", "Stopped", "Cancelled"
    public int laps;      // For stopwatch

    public HistoryItem() {}
}
