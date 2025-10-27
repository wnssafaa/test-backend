package com.example.Richbondbakend.dto;

import java.time.LocalDateTime;

public class LoginHistoryDTO {
    private Long id;
    private String username;
    private LocalDateTime loginTime;
    private LocalDateTime logoutTime;
    private String ipAddress;
    private String userAgent;
    private String deviceType;
    private Long sessionDuration; // en minutes

    public LoginHistoryDTO(Long id, String username, LocalDateTime loginTime, LocalDateTime logoutTime, String ipAddress, String userAgent, String deviceType, Long sessionDuration, String nom, String imagePath, String prenom) {
        this.id = id;
        this.username = username;
        this.loginTime = loginTime;
        this.logoutTime = logoutTime;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.deviceType = deviceType;
        this.sessionDuration = sessionDuration;
        this.nom = nom;
        this.imagePath = imagePath;
        this.prenom = prenom;
    }

    private Boolean isActive;
    private String nom;

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    private String imagePath;
    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    private  String prenom;
    
    // Constructeurs
    public LoginHistoryDTO() {}

    public LoginHistoryDTO(Long id, String username, LocalDateTime loginTime, LocalDateTime logoutTime, String ipAddress, String userAgent, String deviceType, Long sessionDuration, Boolean isActive, String nom, String prenom) {
        this.id = id;
        this.username = username;
        this.loginTime = loginTime;
        this.logoutTime = logoutTime;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.deviceType = deviceType;
        this.sessionDuration = sessionDuration;
        this.isActive = isActive;
        this.nom = nom;
        this.prenom = prenom;
    }

    public LoginHistoryDTO(Long id, String username, LocalDateTime loginTime, LocalDateTime logoutTime,
                           String ipAddress, String userAgent, String deviceType, Long sessionDuration, Boolean isActive) {
        this.id = id;
        this.username = username;
        this.loginTime = loginTime;
        this.logoutTime = logoutTime;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.deviceType = deviceType;
        this.sessionDuration = sessionDuration;
        this.isActive = isActive;
    }
    
    // Getters et Setters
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
}








