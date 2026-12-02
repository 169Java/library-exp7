package com.example.library7.vo;

import com.example.library7.common.LoginUser;

/**
 * 登录响应视图对象：返回 JWT 与角色信息，密码等敏感字段不会暴露给前端。
 *
 * @author 169Java
 * @date 2026-12-02
 */
public class LoginResponse {

    private String token;
    private String tokenType = "Bearer";
    private long expiresIn;
    private Long id;
    private String username;
    private String name;
    private String role;

    public LoginResponse() {
    }

    public LoginResponse(String token, long expiresIn, LoginUser user) {
        this.token = token;
        this.expiresIn = expiresIn;
        this.id = user.getId();
        this.username = user.getUsername();
        this.name = user.getName();
        this.role = user.getRole();
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
