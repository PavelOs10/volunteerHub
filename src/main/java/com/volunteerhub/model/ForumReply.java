package com.volunteerhub.model;

import java.time.LocalDateTime;

public class ForumReply {
    private int id;
    private int topicId;
    private int authorId;
    private String authorName;
    private String authorAvatar;
    private String content;
    private LocalDateTime createdAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTopicId() { return topicId; }
    public void setTopicId(int t) { this.topicId = t; }
    public int getAuthorId() { return authorId; }
    public void setAuthorId(int a) { this.authorId = a; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String a) { this.authorName = a; }
    public String getAuthorAvatar() { return authorAvatar; }
    public void setAuthorAvatar(String a) { this.authorAvatar = a; }
    public String getContent() { return content; }
    public void setContent(String c) { this.content = c; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime c) { this.createdAt = c; }
}
