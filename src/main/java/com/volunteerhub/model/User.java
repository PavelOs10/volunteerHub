package com.volunteerhub.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Пользователь системы. */
public class User {
    private int id;
    private String username;
    private String email;
    private String passwordHash;
    private String fullName;
    private String phone;
    private String city;
    private String bio;
    private String avatarUrl;
    private String role;           // USER | ADMIN
    private BigDecimal balance;
    private BigDecimal totalDonated;
    private int volunteerHours;
    private int xp;
    private int level;
    private boolean blocked;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;

    public User() {}

    // === Вспомогательные ===
    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(role); }

    /** Сколько XP надо для следующего уровня (формула: level * 500). */
    public int xpForNextLevel() { return level * 500; }
    public int getXpForNextLevel() { return xpForNextLevel(); }

    /** Процент прогресса к следующему уровню (0–100). */
    public int levelProgressPercent() {
        int prev = (level - 1) * 500;
        int next = level * 500;
        int span = next - prev;
        int gained = xp - prev;
        if (span <= 0) return 0;
        int p = (int) Math.round(gained * 100.0 / span);
        return Math.max(0, Math.min(100, p));
    }
    public int getLevelProgressPercent() { return levelProgressPercent(); }

    // === Геттеры/сеттеры ===
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public BigDecimal getTotalDonated() { return totalDonated; }
    public void setTotalDonated(BigDecimal totalDonated) { this.totalDonated = totalDonated; }

    public int getVolunteerHours() { return volunteerHours; }
    public void setVolunteerHours(int volunteerHours) { this.volunteerHours = volunteerHours; }

    public int getXp() { return xp; }
    public void setXp(int xp) { this.xp = xp; }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }

    public boolean isBlocked() { return blocked; }
    public void setBlocked(boolean blocked) { this.blocked = blocked; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }
}
