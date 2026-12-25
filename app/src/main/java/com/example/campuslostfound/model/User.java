package com.example.campuslostfound.model;

/**
 * 本地用户实体，对应 user 表。本应用不需要登录，设置页维护默认用户资料。
 */
public class User {
    private long id;
    private String nickname;
    private String phone;

    public User() {
    }

    public User(long id, String nickname, String phone) {
        this.id = id;
        this.nickname = nickname;
        this.phone = phone;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
