package com.volunteerhub.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Event {
    private int id;
    private Integer organizationId;
    private String organizationName;
    private String title;
    private String description;
    private String location;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private LocalDateTime eventDate;
    private Integer maxParticipants;
    private int xpReward;
    private int participantsCount;
    private boolean currentUserJoined;
    private LocalDateTime createdAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Integer getOrganizationId() { return organizationId; }
    public void setOrganizationId(Integer o) { this.organizationId = o; }
    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String o) { this.organizationName = o; }
    public String getTitle() { return title; }
    public void setTitle(String t) { this.title = t; }
    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }
    public String getLocation() { return location; }
    public void setLocation(String l) { this.location = l; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal l) { this.latitude = l; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal l) { this.longitude = l; }
    public LocalDateTime getEventDate() { return eventDate; }
    public void setEventDate(LocalDateTime e) { this.eventDate = e; }
    public Integer getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(Integer m) { this.maxParticipants = m; }
    public int getXpReward() { return xpReward; }
    public void setXpReward(int x) { this.xpReward = x; }
    public int getParticipantsCount() { return participantsCount; }
    public void setParticipantsCount(int p) { this.participantsCount = p; }
    public boolean isCurrentUserJoined() { return currentUserJoined; }
    public void setCurrentUserJoined(boolean c) { this.currentUserJoined = c; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime c) { this.createdAt = c; }
}
