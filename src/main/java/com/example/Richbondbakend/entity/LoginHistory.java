package com.example.Richbondbakend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "login_history")
public class LoginHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private user user;
    
    @Column(name = "login_time", nullable = false)
    private LocalDateTime loginTime;
    
    @Column(name = "logout_time")
    private LocalDateTime logoutTime;
    
    @Column(name = "ip_address")
    private String ipAddress;
    
    @Column(name = "user_agent")
    private String userAgent;
    
    @Column(name = "device_type")
    private String deviceType; // WEB, MOBILE
    
    @Column(name = "session_duration")
    private Long sessionDuration; // en minutes
    
    @Column(name = "is_active")
    private Boolean isActive = true; // true si la session est encore active
    
    // Constructeurs
    public LoginHistory() {}
    
    public LoginHistory(user user, LocalDateTime loginTime, String ipAddress, String userAgent, String deviceType) {
        this.user = user;
        this.loginTime = loginTime;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.deviceType = deviceType;
        this.isActive = true;
    }
    
    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public user getUser() {
        return user;
    }
    
    public void setUser(user user) {
        this.user = user;
    }
    
    public LocalDateTime getLoginTime() {
        return loginTime;
    }
    
    public void setLoginTime(LocalDateTime loginTime) {
        this.loginTime = loginTime;
    }
    
    public LocalDateTime getLogoutTime() {
        return logoutTime;
    }
    
    public void setLogoutTime(LocalDateTime logoutTime) {
        this.logoutTime = logoutTime;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    public String getUserAgent() {
        return userAgent;
    }
    
    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }
    
    public String getDeviceType() {
        return deviceType;
    }
    
    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }
    
    public Long getSessionDuration() {
        return sessionDuration;
    }
    
    public void setSessionDuration(Long sessionDuration) {
        this.sessionDuration = sessionDuration;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    // Méthode utilitaire pour calculer la durée de session
    public void calculateSessionDuration() {
        if (logoutTime != null && loginTime != null) {
            this.sessionDuration = java.time.Duration.between(loginTime, logoutTime).toMinutes();
        }
    }
}








