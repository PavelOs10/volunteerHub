package com.volunteerhub.model;

import java.time.LocalDateTime;

public class News {
    private int id;
    private int authorId;
    private String authorName;  // join
    private String authorAvatar;
    private String title;
    private String content;
    private String imageUrl;
    private int views;
    private int likesCount;
    private boolean likedByCurrentUser;
    private LocalDateTime createdAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAuthorId() { return authorId; }
    public void setAuthorId(int a) { this.authorId = a; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String a) { this.authorName = a; }
    public String getAuthorAvatar() { return authorAvatar; }
    public void setAuthorAvatar(String a) { this.authorAvatar = a; }
    public String getTitle() { return title; }
    public void setTitle(String t) { this.title = t; }
    public String getContent() { return content; }
    public void setContent(String c) { this.content = c; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String i) { this.imageUrl = i; }
    public int getViews() { return views; }
    public void setViews(int v) { this.views = v; }
    public int getLikesCount() { return likesCount; }
    public void setLikesCount(int l) { this.likesCount = l; }
    public boolean isLikedByCurrentUser() { return likedByCurrentUser; }
    public void setLikedByCurrentUser(boolean l) { this.likedByCurrentUser = l; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime c) { this.createdAt = c; }
}
