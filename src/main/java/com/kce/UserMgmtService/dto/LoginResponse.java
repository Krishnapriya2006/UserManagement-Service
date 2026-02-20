package com.kce.UserMgmtService.dto;

import com.kce.UserMgmtService.model.Role;

public class LoginResponse {

    private String token;
    private Role role;
    private UserResponse user;

    public LoginResponse() {}

    public LoginResponse(String token, Role role, UserResponse user) {
        this.token = token;
        this.role = role;
        this.user = user;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public UserResponse getUser() { return user; }
    public void setUser(UserResponse user) { this.user = user; }
}
