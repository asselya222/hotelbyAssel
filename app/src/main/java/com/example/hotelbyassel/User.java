package com.example.hotelbyassel;

public class User {
    private String id;
    private String email;
    private String name;
    private String plan;
    private String avatarUrl;
    private boolean isBlacklisted;

    // Пустой конструктор для Firebase
    public User() {}

    // Конструктор с 4 параметрами (без avatarUrl)
    public User(String id, String email, String name, String plan) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.plan = plan;
        this.avatarUrl = "";
        this.isBlacklisted = false;
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPlan() { return plan; }
    public void setPlan(String plan) { this.plan = plan; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public boolean isBlacklisted() { return isBlacklisted; }
    public void setBlacklisted(boolean blacklisted) { isBlacklisted = blacklisted; }
}