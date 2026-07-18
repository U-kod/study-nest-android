package com.example.study_nest_app;

public class Task {
    String taskId; // Firestore document ID
    String title, description, status, date, time, userId;
    boolean alarm;

    public Task() {}

    public String getTaskId() { return taskId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getUserId() { return userId; }
    public boolean isAlarm() { return alarm; }

    public void setTaskId(String taskId) { this.taskId = taskId; }
}