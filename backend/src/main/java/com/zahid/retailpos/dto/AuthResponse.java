package com.zahid.retailpos.dto;

import java.util.List;

public class AuthResponse {
    private String token;
    private String username;
    private String fullName;
    private String role;
    private String shopCode;
    private String shopName;
    private List<String> permissions;

    public AuthResponse(String token, String username, String fullName, String role,
                        String shopCode, String shopName, List<String> permissions) {
        this.token = token;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.shopCode = shopCode;
        this.shopName = shopName;
        this.permissions = permissions;
    }

    public String getToken() { return token; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getRole() { return role; }
    public String getShopCode() { return shopCode; }
    public String getShopName() { return shopName; }
    public List<String> getPermissions() { return permissions; }
}