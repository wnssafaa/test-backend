package com.example.Richbondbakend.dto;

import com.example.Richbondbakend.entity.Role;
import com.example.Richbondbakend.entity.user;

public class UserInfoDTO {
    private Long id;
    private String username;
    private String email;
    private String role;
    private String imagePath; // Ancien champ pour compatibilité
    
    // Nouveau système d'images
    private UserImageDTO imageData;
    private String imageUrl;
    private String thumbnailUrl;

    public UserInfoDTO(Long id, String username, String email, String imagePath, String role) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.imagePath = imagePath;
        this.role = role;
    }
    
    public UserInfoDTO(user user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.role = user.getRole() != null ? user.getRole().name() : null;
        
        // Ancien système (imagePath) - garder pour compatibilité
        this.imagePath = user.getImagePath();
        
        // Si pas d'imagePath mais qu'il y a une image par URL, utiliser l'URL
        if (this.imagePath == null && user.getImage() != null) {
            this.imagePath = user.getImageUrl();
        }
        
        // Nouveau système d'images - Une seule image par utilisateur
        if (user.getImage() != null) {
            this.imageData = new UserImageDTO(user.getImage());
            this.imageUrl = user.getImageUrl();
            this.thumbnailUrl = user.getThumbnailUrl();
        }
    }

    // Getters et setters
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getImagePath() { return imagePath; }

    public void setId(Long id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setRole(String role) { this.role = role; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    
    public UserImageDTO getImageData() { return imageData; }
    public void setImageData(UserImageDTO imageData) { this.imageData = imageData; }
    
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    
    public String getThumbnailUrl() { return thumbnailUrl; }
    public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }
}