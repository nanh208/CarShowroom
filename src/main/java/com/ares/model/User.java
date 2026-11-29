package com.ares.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    private String fullName;

    @Column(nullable = false)
    @JsonIgnore
    private String password;

    private String email;

    private String phone;

    private String avatarUrl;

    private Integer birthDay;

    private Integer birthMonth;

    private String gender;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private UserRole role = UserRole.USER;

    /**
     * Type of base verification according to the activity diagram:
     * "GOOGLE" (verified with Gmail), "PHONE" (verified with Phone), "STANDARD"
     */
    private String verifiedType;

    @JsonIgnore
    @Column(length = 64)
    private String totpSecret;

    @JsonIgnore
    private Boolean totpEnabled = false;

    @JsonIgnore
    private Integer totpFailedAttempts = 0;

    @JsonIgnore
    private LocalDateTime totpLockedUntil;

        private Boolean locked = false;

    private Long points = 0L;

    @Column(length = 1000)
    private String staffNote;

    @Column(length = 500)
    private String crmTags;

    private LocalDateTime createdAt = LocalDateTime.now();

    public User() {}

    public User(String username, String password, String email, String phone) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.phone = phone;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public Integer getBirthDay() {
        return birthDay;
    }

    public void setBirthDay(Integer birthDay) {
        this.birthDay = birthDay;
    }

    public Integer getBirthMonth() {
        return birthMonth;
    }

    public void setBirthMonth(Integer birthMonth) {
        this.birthMonth = birthMonth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public UserRole getRole() { return role == null ? UserRole.USER : role; }
    public void setRole(UserRole role) { this.role = role; }

    public String getVerifiedType() {
        return verifiedType;
    }

    public void setVerifiedType(String verifiedType) {
        this.verifiedType = verifiedType;
    }

    public String getTotpSecret() { return totpSecret; }
    public void setTotpSecret(String totpSecret) { this.totpSecret = totpSecret; }
    public boolean isTotpEnabled() { return Boolean.TRUE.equals(totpEnabled); }
    public void setTotpEnabled(boolean totpEnabled) { this.totpEnabled = totpEnabled; }
    public int getTotpFailedAttempts() { return totpFailedAttempts == null ? 0 : totpFailedAttempts; }
    public void setTotpFailedAttempts(int totpFailedAttempts) { this.totpFailedAttempts = totpFailedAttempts; }
    public LocalDateTime getTotpLockedUntil() { return totpLockedUntil; }
    public void setTotpLockedUntil(LocalDateTime totpLockedUntil) { this.totpLockedUntil = totpLockedUntil; }

        public boolean isLocked() { return Boolean.TRUE.equals(locked); }
    public void setLocked(boolean locked) { this.locked = locked; }
    public long getPoints() { return points == null ? 0L : points; }
    public void setPoints(long points) { this.points = points; }
    public String getStaffNote() { return staffNote; }
    public void setStaffNote(String staffNote) { this.staffNote = staffNote; }
    public String getCrmTags() { return crmTags; }
    public void setCrmTags(String crmTags) { this.crmTags = crmTags; }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
