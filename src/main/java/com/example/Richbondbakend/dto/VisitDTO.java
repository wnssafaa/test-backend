package com.example.Richbondbakend.dto;

import com.example.Richbondbakend.entity.Visit;
import com.example.Richbondbakend.entity.VisitImage;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class VisitDTO {
    private Long id;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime heureArrivee;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime heureDepart;
    
    private int nombreFacings;
    private int nombreFacingsTotal;
    private Integer totalFacingsProduits; // Total des facings de tous les produits de la visite
    private Double prixNormal;
    private Double prixPromotionnel;
    private Integer niveauStock;
    private String nouveauteConcurrente;
    private Double prixNouveaute;
    private double latitude;
    private double longitude;
    private boolean photoPrise;
    private List<String> imageUrls;
    private Long planningId;
    private List<VisitProduitDTO> produits;

    // Constructeur par défaut
    public VisitDTO() {
    }

    // Constructeur à partir d'une entité Visit
    public VisitDTO(Visit visit) {
        this.id = visit.getId();
        this.heureArrivee = visit.getHeureArrivee();
        this.heureDepart = visit.getHeureDepart();
        this.nombreFacings = visit.getNombreFacings();
        this.nombreFacingsTotal = visit.getNombreFacingsTotal();
        this.totalFacingsProduits = visit.getTotalFacingsProduits();
        this.prixNormal = visit.getPrixNormal();
        this.prixPromotionnel = visit.getPrixPromotionnel();
        this.niveauStock = visit.getNiveauStock();
        this.nouveauteConcurrente = visit.getNouveauteConcurrente();
        this.prixNouveaute = visit.getPrixNouveaute();
        this.latitude = visit.getLatitude();
        this.longitude = visit.getLongitude();
        this.photoPrise = visit.isPhotoPrise();
        this.planningId = visit.getPlanning() != null ? visit.getPlanning().getId() : null;
        
        // Conversion des images
        this.imageUrls = visit.getImages() != null
                ? visit.getImages().stream()
                .map(VisitImage::getImageUrl)
                .collect(Collectors.toList())
                : Collections.emptyList();

        // Conversion des produits avec leurs prix de nouveauté, prix promotionnel, stock et facing
        this.produits = visit.getVisitProduits() != null
                ? visit.getVisitProduits().stream()
                .map(vp -> new VisitProduitDTO(vp.getProduit(), vp.getPrixNouveaute(), vp.getPrixPromotionnel(), vp.getStock(), vp.getFacing()))
                .collect(Collectors.toList())
                : Collections.emptyList();
    }

    // Getters et Setters
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getHeureArrivee() {
        return heureArrivee;
    }

    public void setHeureArrivee(LocalDateTime heureArrivee) {
        this.heureArrivee = heureArrivee;
    }

    public LocalDateTime getHeureDepart() {
        return heureDepart;
    }

    public void setHeureDepart(LocalDateTime heureDepart) {
        this.heureDepart = heureDepart;
    }

    public int getNombreFacings() {
        return nombreFacings;
    }

    public void setNombreFacings(int nombreFacings) {
        this.nombreFacings = nombreFacings;
    }

    public int getNombreFacingsTotal() {
        return nombreFacingsTotal;
    }

    public void setNombreFacingsTotal(int nombreFacingsTotal) {
        this.nombreFacingsTotal = nombreFacingsTotal;
    }

    public Double getPrixNormal() {
        return prixNormal;
    }

    public void setPrixNormal(Double prixNormal) {
        this.prixNormal = prixNormal;
    }

    public Double getPrixPromotionnel() {
        return prixPromotionnel;
    }

    public void setPrixPromotionnel(Double prixPromotionnel) {
        this.prixPromotionnel = prixPromotionnel;
    }

    public Integer getNiveauStock() {
        return niveauStock;
    }

    public void setNiveauStock(Integer niveauStock) {
        this.niveauStock = niveauStock;
    }

    public String getNouveauteConcurrente() {
        return nouveauteConcurrente;
    }

    public void setNouveauteConcurrente(String nouveauteConcurrente) {
        this.nouveauteConcurrente = nouveauteConcurrente;
    }

    public Double getPrixNouveaute() {
        return prixNouveaute;
    }

    public void setPrixNouveaute(Double prixNouveaute) {
        this.prixNouveaute = prixNouveaute;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public boolean isPhotoPrise() {
        return photoPrise;
    }

    public void setPhotoPrise(boolean photoPrise) {
        this.photoPrise = photoPrise;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }

    public Long getPlanningId() {
        return planningId;
    }

    public void setPlanningId(Long planningId) {
        this.planningId = planningId;
    }

    public List<VisitProduitDTO> getProduits() {
        return produits;
    }

    public void setProduits(List<VisitProduitDTO> produits) {
        this.produits = produits;
    }

    public Integer getTotalFacingsProduits() {
        return totalFacingsProduits;
    }

    public void setTotalFacingsProduits(Integer totalFacingsProduits) {
        this.totalFacingsProduits = totalFacingsProduits;
    }
}
