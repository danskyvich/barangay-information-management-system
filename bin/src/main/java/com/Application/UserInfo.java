package com.Application;

public class UserInfo {
    String username;
    String role;
    String regDate;
    public UserInfo(String username, String role, String regDate){
        this.username = username;
        this.role = role;
        this.regDate = regDate;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getRegDate() {
        return regDate;
    }

    public void setRegDate(String regDate) {
        this.regDate = regDate;
    }
}
