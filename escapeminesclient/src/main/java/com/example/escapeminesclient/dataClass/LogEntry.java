package com.example.escapeminesclient.dataClass;

public class LogEntry {
    private String startTime;
    private String endTime;
    private String duration;
    private String date;

    // Constructor
    public LogEntry(){

    }
    public LogEntry(String startTime, String endTime, String duration, String date) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.duration = duration;
        this.date = date;
    }

    // Getter and Setter for startTime
    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    // Getter and Setter for endTime
    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    // Getter and Setter for duration
    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    // Getter and Setter for date
    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
