package com.example.hotelbyassel;

public class NewsBanner {
    private String id;
    private String title;
    private String description;
    private String imageUrl;
    private String newsText;
    private long createdAt;
    private boolean isActive;
    private String targetRoomId;
    private String adminId;

    public NewsBanner() {}

    public NewsBanner(String id, String title, String description, String imageUrl,
                      String newsText, long createdAt, boolean isActive, String targetRoomId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
        this.newsText = newsText;
        this.createdAt = createdAt;
        this.isActive = isActive;
        this.targetRoomId = targetRoomId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getNewsText() { return newsText; }
    public void setNewsText(String newsText) { this.newsText = newsText; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public String getTargetRoomId() { return targetRoomId; }
    public void setTargetRoomId(String targetRoomId) { this.targetRoomId = targetRoomId; }

    public String getAdminId() { return adminId; }
    public void setAdminId(String adminId) { this.adminId = adminId; }
}