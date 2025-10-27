package com.example.Richbondbakend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class RelevePrixDTO {
    private Long id;
    private Long merchandiserId;
    private String merchandiserNom;
    private Long planificationId;
    private String planificationMagasin;
    private String marqueNom;
    private BigDecimal prix;
    private String categorie;
    private String remarque;
    private LocalDateTime dateCreation;
    private List<String> imageUrls;
    
    // Constructeurs
    public RelevePrixDTO() {}
    
    public RelevePrixDTO(Long id, Long merchandiserId, String merchandiserNom, Long planificationId, 
                        String planificationMagasin, String marqueNom, BigDecimal prix, 
                        LocalDateTime dateCreation, List<String> imageUrls) {
        this.id = id;
        this.merchandiserId = merchandiserId;
        this.merchandiserNom = merchandiserNom;
        this.planificationId = planificationId;
        this.planificationMagasin = planificationMagasin;
        this.marqueNom = marqueNom;
        this.prix = prix;
        this.dateCreation = dateCreation;
        this.imageUrls = imageUrls;
    }
    
    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getMerchandiserId() {
        return merchandiserId;
    }
    
    public void setMerchandiserId(Long merchandiserId) {
        this.merchandiserId = merchandiserId;
    }
    
    public String getMerchandiserNom() {
        return merchandiserNom;
    }
    
    public void setMerchandiserNom(String merchandiserNom) {
        this.merchandiserNom = merchandiserNom;
    }
    
    public Long getPlanificationId() {
        return planificationId;
    }
    
    public void setPlanificationId(Long planificationId) {
        this.planificationId = planificationId;
    }
    
    public String getPlanificationMagasin() {
        return planificationMagasin;
    }
    
    public void setPlanificationMagasin(String planificationMagasin) {
        this.planificationMagasin = planificationMagasin;
    }
    
    public String getMarqueNom() {
        return marqueNom;
    }
    
    public void setMarqueNom(String marqueNom) {
        this.marqueNom = marqueNom;
    }
    
    public BigDecimal getPrix() {
        return prix;
    }
    
    public void setPrix(BigDecimal prix) {
        this.prix = prix;
    }
    
    public String getCategorie() {
        return categorie;
    }
    
    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }
    
    public String getRemarque() {
        return remarque;
    }
    
    public void setRemarque(String remarque) {
        this.remarque = remarque;
    }
    
    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
    
    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
    
    public List<String> getImageUrls() {
        return imageUrls;
    }
    
    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }
}
