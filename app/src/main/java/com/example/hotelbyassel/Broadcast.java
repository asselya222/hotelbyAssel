package com.example.hotelbyassel;

public class Broadcast {
    private String broadcastId;
    private String subject;
    private String message;
    private long timestamp;
    private int recipientCount;

    // Пустой конструктор для Firebase
    public Broadcast() {}

    public Broadcast(String broadcastId, String subject, String message, long timestamp) {
        this.broadcastId = broadcastId;
        this.subject = subject;
        this.message = message;
        this.timestamp = timestamp;
        this.recipientCount = 0;
    }

    public Broadcast(String broadcastId, String subject, String message, long timestamp, int recipientCount) {
        this.broadcastId = broadcastId;
        this.subject = subject;
        this.message = message;
        this.timestamp = timestamp;
        this.recipientCount = recipientCount;
    }

    // Геттеры и сеттеры
    public String getBroadcastId() { return broadcastId; }
    public void setBroadcastId(String broadcastId) { this.broadcastId = broadcastId; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public int getRecipientCount() { return recipientCount; }
    public void setRecipientCount(int recipientCount) { this.recipientCount = recipientCount; }
}