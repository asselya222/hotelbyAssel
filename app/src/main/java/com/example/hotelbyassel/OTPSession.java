package com.example.hotelbyassel;

public class OTPSession {
    private String otpId;
    private String adminEmail;
    private String code;
    private String createdAt;
    private long expiresAt;
    private boolean used;

    public OTPSession() {
        this.used = false;
    }

    public OTPSession(String otpId, String adminEmail, String code, String createdAt, long expiresAt) {
        this.otpId = otpId;
        this.adminEmail = adminEmail;
        this.code = code;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.used = false;
    }

    public String getOtpId() { return otpId; }
    public void setOtpId(String otpId) { this.otpId = otpId; }

    public String getAdminEmail() { return adminEmail; }
    public void setAdminEmail(String adminEmail) { this.adminEmail = adminEmail; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public long getExpiresAt() { return expiresAt; }
    public void setExpiresAt(long expiresAt) { this.expiresAt = expiresAt; }

    public boolean isUsed() { return used; }
    public void setUsed(boolean used) { this.used = used; }
}