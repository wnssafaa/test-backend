package com.example.Richbondbakend.dto;

import java.math.BigDecimal;
import java.util.List;

public class RelevePrixRequestDTO {
    private Long merchandiserId;
    private Long planificationId;
    private String marqueNom;
    private BigDecimal prix;
    private String categorie;
    private String remarque;
    private List<String> imageUrls;
    
    // Constructeurs
    public RelevePrixRequestDTO() {}
    
    public RelevePrixRequestDTO(Long merchandiserId, Long planificationId, String marqueNom, 
                               BigDecimal prix, List<String> imageUrls) {
        this.merchandiserId = merchandiserId;
        this.planificationId = planificationId;
        this.marqueNom = marqueNom;
        this.prix = prix;
        this.imageUrls = imageUrls;
    }
    
    // Getters et Setters
    public Long getMerchandiserId() {
        return merchandiserId;
    }
    
    public void setMerchandiserId(Long merchandiserId) {
        this.merchandiserId = merchandiserId;
    }
    
    public Long getPlanificationId() {
        return planificationId;
    }
    
    public void setPlanificationId(Long planificationId) {
        this.planificationId = planificationId;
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
    
    public List<String> getImageUrls() {
        return imageUrls;
    }
    
    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }
}
