package com.volunteerhub.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Project {
    private int id;
    private int organizationId;
    private String organizationName;   // join
    private String title;
    private String shortDesc;
    private String fullDesc;
    private String imageUrl;
    private String category;
    private BigDecimal goalAmount;
    private BigDecimal collected;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String locationName;
    private String status;             // ACTIVE | FINISHED | PAUSED
    private LocalDateTime createdAt;
    private LocalDate deadline;

    /** Процент сбора (0–100). */
    public int progressPercent() {
        if (goalAmount == null || goalAmount.signum() == 0 || collected == null) return 0;
        int p = collected.multiply(BigDecimal.valueOf(100))
                         .divide(goalAmount, 0, java.math.RoundingMode.HALF_UP)
                         .intValue();
        return Math.max(0, Math.min(100, p));
    }

    /** Getter-версия для удобного доступа из JSP EL: ${project.progressPercent} */
    public int getProgressPercent() { return progressPercent(); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getOrganizationId() { return organizationId; }
    public void setOrganizationId(int o) { this.organizationId = o; }
    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String n) { this.organizationName = n; }
    public String getTitle() { return title; }
    public void setTitle(String t) { this.title = t; }
    public String getShortDesc() { return shortDesc; }
    public void setShortDesc(String s) { this.shortDesc = s; }
    public String getFullDesc() { return fullDesc; }
    public void setFullDesc(String f) { this.fullDesc = f; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String i) { this.imageUrl = i; }
    public String getCategory() { return category; }
    public void setCategory(String c) { this.category = c; }
    public BigDecimal getGoalAmount() { return goalAmount; }
    public void setGoalAmount(BigDecimal g) { this.goalAmount = g; }
    public BigDecimal getCollected() { return collected; }
    public void setCollected(BigDecimal c) { this.collected = c; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal l) { this.latitude = l; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal l) { this.longitude = l; }
    public String getLocationName() { return locationName; }
    public void setLocationName(String l) { this.locationName = l; }
    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime c) { this.createdAt = c; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate d) { this.deadline = d; }
}
