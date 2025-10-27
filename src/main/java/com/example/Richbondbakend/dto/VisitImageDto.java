package com.example.Richbondbakend.dto;

import com.example.Richbondbakend.entity.VisitImage;
import java.time.LocalDateTime;

public class VisitImageDto {
    private Long id;
    private Long visitId;
    private String fileName;
    private String originalFileName;
    private String mimeType;
    private Long fileSize;
    private Integer width;
    private Integer height;
    private LocalDateTime uploadDate;
    private String description;
    private String imageUrl;
    private String thumbnailUrl;
    private String downloadUrl;
    
    // Constructeurs
    public VisitImageDto() {}
    
    public VisitImageDto(VisitImage image) {
        this.id = image.getId();
        this.visitId = image.getVisit() != null ? image.getVisit().getId() : null;
        this.fileName = image.getFileName();
        this.originalFileName = image.getOriginalFileName();
        this.mimeType = image.getMimeType();
        this.fileSize = image.getFileSize();
        this.width = image.getWidth();
        this.height = image.getHeight();
        this.uploadDate = image.getUploadDate();
        this.description = image.getDescription();
        this.imageUrl = image.getImageUrl();
        this.thumbnailUrl = image.getThumbnailUrl();
        this.downloadUrl = "/api/visits/" + visitId + "/images/" + id + "/download";
    }
    
    // Getters & Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getVisitId() {
        return visitId;
    }
    
    public void setVisitId(Long visitId) {
        this.visitId = visitId;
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
    
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }
    
    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }
    
    public String getDownloadUrl() {
        return downloadUrl;
    }
    
    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }
}