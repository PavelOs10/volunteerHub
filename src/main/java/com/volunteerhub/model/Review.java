package com.volunteerhub.model;

import java.time.LocalDateTime;

public class Review {
    private int id;
    private int userId;
    private String userName;
    private String userAvatar;
    private int rating;
    private String content;
    private boolean approved;
    private LocalDateTime createdAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int u) { this.userId = u; }
    public String getUserName() { return userName; }
    public void setUserName(String n) { this.userName = n; }
    public String getUserAvatar() { return userAvatar; }
    public void setUserAvatar(String a) { this.userAvatar = a; }
    public int getRating() { return rating; }
    public void setRating(int r) { this.rating = r; }
    public String getContent() { return content; }
    public void setContent(String c) { this.content = c; }
    public boolean isApproved() { return approved; }
    public void setApproved(boolean a) { this.approved = a; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime c) { this.createdAt = c; }
}
