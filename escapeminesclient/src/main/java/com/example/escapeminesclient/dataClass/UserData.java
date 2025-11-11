package com.example.escapeminesclient.dataClass;

import java.util.Collection;
import java.util.List;

public class UserData {
    private String imagePath;
    private String name;
    private String email;

    private String password;
    private List<LogEntry> logs;

    // Constructor
    public UserData(String imagePath, String name, String email,String password, List<LogEntry> logs) {
        this.imagePath = imagePath;
        this.name = name;
        this.email = email;
        this.logs = logs;
    }



    // Getter and Setter for imagePath
    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    // Getter and Setter for name
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Getter and Setter for name
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // Getter and Setter for email
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Getter and Setter for logs
    public List<LogEntry> getLogs() {
        return logs;
    }

    public void setLogs(List<LogEntry> logs) {
        this.logs = logs;
    }

}
