package com.volunteerhub.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Donation {
    private int id;
    private int userId;
    private int projectId;
    private String userName;       // join
    private String projectTitle;   // join
    private BigDecimal amount;
    private String message;
    private boolean anonymous;
    private LocalDateTime createdAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int u) { this.userId = u; }
    public int getProjectId() { return projectId; }
    public void setProjectId(int p) { this.projectId = p; }
    public String getUserName() { return userName; }
    public void setUserName(String n) { this.userName = n; }
    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String p) { this.projectTitle = p; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal a) { this.amount = a; }
    public String getMessage() { return message; }
    public void setMessage(String m) { this.message = m; }
    public boolean isAnonymous() { return anonymous; }
    public void setAnonymous(boolean a) { this.anonymous = a; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime c) { this.createdAt = c; }
}
