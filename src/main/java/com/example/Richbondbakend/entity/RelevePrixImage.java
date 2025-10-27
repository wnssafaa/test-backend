package com.example.Richbondbakend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "releve_prix_images")
public class RelevePrixImage {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "releve_prix_id", nullable = false)
    @JsonIgnoreProperties("images")
    private RelevePrix relevePrix;
    
    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;
    
    @Column(name = "date_creation")
    private LocalDateTime dateCreation = LocalDateTime.now();
    
    // Constructeurs
    public RelevePrixImage() {}
    
    public RelevePrixImage(RelevePrix relevePrix, String imageUrl) {
        this.relevePrix = relevePrix;
        this.imageUrl = imageUrl;
    }
    
    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public RelevePrix getRelevePrix() {
        return relevePrix;
    }
    
    public void setRelevePrix(RelevePrix relevePrix) {
        this.relevePrix = relevePrix;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
    
    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
}




