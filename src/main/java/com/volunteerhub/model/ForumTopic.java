package com.volunteerhub.model;

import java.time.LocalDateTime;

public class ForumTopic {
    private int id;
    private int authorId;
    private String authorName;
    private String authorAvatar;
    private String title;
    private String content;
    private String category;
    private int views;
    private boolean pinned;
    private boolean closed;
    private int repliesCount;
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
    public String getCategory() { return category; }
    public void setCategory(String c) { this.category = c; }
    public int getViews() { return views; }
    public void setViews(int v) { this.views = v; }
    public boolean isPinned() { return pinned; }
    public void setPinned(boolean p) { this.pinned = p; }
    public boolean isClosed() { return closed; }
    public void setClosed(boolean c) { this.closed = c; }
    public int getRepliesCount() { return repliesCount; }
    public void setRepliesCount(int r) { this.repliesCount = r; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime c) { this.createdAt = c; }
}
