package com.volunteerhub.model;

import java.time.LocalDateTime;

public class Organization {
    private int id;
    private String name;
    private String description;
    private String logoUrl;
    private String website;
    private String email;
    private String phone;
    private String address;
    private String category;
    private boolean verified;
    private LocalDateTime createdAt;
    private int projectsCount;   // аггрегированное поле (для UI)

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }
    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String u) { this.logoUrl = u; }
    public String getWebsite() { return website; }
    public void setWebsite(String w) { this.website = w; }
    public String getEmail() { return email; }
    public void setEmail(String e) { this.email = e; }
    public String getPhone() { return phone; }
    public void setPhone(String p) { this.phone = p; }
    public String getAddress() { return address; }
    public void setAddress(String a) { this.address = a; }
    public String getCategory() { return category; }
    public void setCategory(String c) { this.category = c; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean v) { this.verified = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime c) { this.createdAt = c; }
    public int getProjectsCount() { return projectsCount; }
    public void setProjectsCount(int p) { this.projectsCount = p; }
}
