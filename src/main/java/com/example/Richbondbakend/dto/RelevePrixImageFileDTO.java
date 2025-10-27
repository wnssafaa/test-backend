package com.example.Richbondbakend.dto;

import java.time.LocalDateTime;

public class RelevePrixImageFileDTO {
    
    private Long id;
    private Long relevePrixId;
    private String fileName;
    private String originalFileName;
    private String filePath;
    private String thumbnailPath;
    private String mimeType;
    private Long fileSize;
    private Integer width;
    private Integer height;
    private boolean isPrimary;
    private LocalDateTime uploadDate;
    private String description;
    private String imageUrl; // URL complète pour l'accès
    
    // Constructeurs
    public RelevePrixImageFileDTO() {}
    
    public RelevePrixImageFileDTO(Long id, String fileName, String filePath, String imageUrl) {
        this.id = id;
        this.fileName = fileName;
        this.filePath = filePath;
        this.imageUrl = imageUrl;
    }
    
    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getRelevePrixId() {
        return relevePrixId;
    }
    
    public void setRelevePrixId(Long relevePrixId) {
        this.relevePrixId = relevePrixId;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public String getOriginalFileName() {
        return originalFileName;
    }
    
    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }
    
    public String getFilePath() {
        return filePath;
    }
    
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    
    public String getThumbnailPath() {
        return thumbnailPath;
    }
    
    public void setThumbnailPath(String thumbnailPath) {
        this.thumbnailPath = thumbnailPath;
    }
    
    public String getMimeType() {
        return mimeType;
    }
    
    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }
    
    public Long getFileSize() {
        return fileSize;
    }
    
    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }
    
    public Integer getWidth() {
        return width;
    }
    
    public void setWidth(Integer width) {
        this.width = width;
    }
    
    public Integer getHeight() {
        return height;
    }
    
    public void setHeight(Integer height) {
        this.height = height;
    }
    
    public boolean isPrimary() {
        return isPrimary;
    }
    
    public void setPrimary(boolean primary) {
        isPrimary = primary;
    }
    
    public LocalDateTime getUploadDate() {
        return uploadDate;
    }
    
    public void setUploadDate(LocalDateTime uploadDate) {
        this.uploadDate = uploadDate;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}


