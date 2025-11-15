package com.example.hotelbyassel;

import java.util.List;

public class Admin {
    private String adminId;
    private String email;
    private String name;
    private List<String> permissions;
    private boolean isSuperAdmin;

    public Admin() {
    }

    public Admin(String adminId, String email, String name, List<String> permissions, boolean isSuperAdmin) {
        this.adminId = adminId;
        this.email = email;
        this.name = name;
        this.permissions = permissions;
        this.isSuperAdmin = isSuperAdmin;
    }

    public String getAdminId() { return adminId; }
    public void setAdminId(String adminId) { this.adminId = adminId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<String> getPermissions() { return permissions; }
    public void setPermissions(List<String> permissions) { this.permissions = permissions; }

    public boolean isSuperAdmin() { return isSuperAdmin; }
    public void setSuperAdmin(boolean superAdmin) { isSuperAdmin = superAdmin; }
}