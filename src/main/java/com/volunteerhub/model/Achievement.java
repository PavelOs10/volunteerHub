package com.volunteerhub.model;

import java.time.LocalDateTime;

public class Achievement {
    private int id;
    private String code;
    private String title;
    private String description;
    private String icon;
    private int xpReward;
    private int threshold;
    private String metric;
    private boolean unlocked;         // для текущего пользователя
    private LocalDateTime unlockedAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String c) { this.code = c; }
    public String getTitle() { return title; }
    public void setTitle(String t) { this.title = t; }
    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }
    public String getIcon() { return icon; }
    public void setIcon(String i) { this.icon = i; }
    public int getXpReward() { return xpReward; }
    public void setXpReward(int x) { this.xpReward = x; }
    public int getThreshold() { return threshold; }
    public void setThreshold(int t) { this.threshold = t; }
    public String getMetric() { return metric; }
    public void setMetric(String m) { this.metric = m; }
    public boolean isUnlocked() { return unlocked; }
    public void setUnlocked(boolean u) { this.unlocked = u; }
    public LocalDateTime getUnlockedAt() { return unlockedAt; }
    public void setUnlockedAt(LocalDateTime u) { this.unlockedAt = u; }
}
