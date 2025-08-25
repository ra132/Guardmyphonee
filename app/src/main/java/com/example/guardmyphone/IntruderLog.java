package com.example.guardmyphone;

public class IntruderLog {
    public String timestamp;
    public String location;
    public String imagePath;

    public IntruderLog(String timestamp, String location, String imagePath) {
        this.timestamp = timestamp;
        this.location = location;
        this.imagePath = imagePath;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getLocation() {
        return location;
    }

    public String getImagePath() {
        return imagePath;
    }
}
