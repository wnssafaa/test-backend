package com.example.Richbondbakend.entity;

import com.example.Richbondbakend.dto.VisitProduit;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Visit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @JsonBackReference
    @ManyToOne(optional = false)
    @JoinColumn(name = "planning_id")
    private Planification planning;
    @OneToMany(mappedBy = "visit", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<VisitProduit> visitProduits = new ArrayList<>();

    private LocalDateTime heureArrivee;
    private LocalDateTime heureDepart;

    private int nombreFacings;
    private int nombreFacingsTotal;
    
    // Total des facings de tous les produits de la visite (calculé automatiquement)
    private Integer totalFacingsProduits;
    
    private Double prixNormal;
    private Double prixPromotionnel;
    private Integer niveauStock;
    private String nouveauteConcurrente;
    private Double prixNouveaute;
    private double latitude;
    private double longitude;
    private boolean photoPrise;

    public List<VisitProduit> getVisitProduits() {
        return visitProduits;
    }

    public void setVisitProduits(List<VisitProduit> visitProduits) {
        this.visitProduits = visitProduits;
    }

    @JsonManagedReference
    // Nouvelle relation : une visite peut avoir plusieurs images
    @OneToMany(mappedBy = "visit", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<VisitImage> images = new ArrayList<>();

    // ======= Constructors =======

    public Visit() {}

    public Visit(Planification planning, LocalDateTime heureArrivee, LocalDateTime heureDepart,
                 int nombreFacings, int nombreFacingsTotal, Double prixNormal, Double prixPromotionnel,
                 Integer niveauStock, String nouveauteConcurrente, Double prixNouveaute,
                 double latitude, double longitude, boolean photoPrise) {
        this.planning = planning;
        this.heureArrivee = heureArrivee;
        this.heureDepart = heureDepart;
        this.nombreFacings = nombreFacings;
        this.nombreFacingsTotal = nombreFacingsTotal;
        this.prixNormal = prixNormal;
        this.prixPromotionnel = prixPromotionnel;
        this.niveauStock = niveauStock;
        this.nouveauteConcurrente = nouveauteConcurrente;
        this.prixNouveaute = prixNouveaute;
        this.latitude = latitude;
        this.longitude = longitude;
        this.photoPrise = photoPrise;
    }

    // ======= Getters & Setters =======

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Planification getPlanning() {
        return planning;
    }

    public void setPlanning(Planification planning) {
        this.planning = planning;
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

    public List<VisitImage> getImages() {
        return images;
    }

    public void setImages(List<VisitImage> images) {
        this.images = images;
    }

    public Integer getTotalFacingsProduits() {
        return totalFacingsProduits;
    }

    public void setTotalFacingsProduits(Integer totalFacingsProduits) {
        this.totalFacingsProduits = totalFacingsProduits;
    }

    /**
     * Calcule automatiquement le total des facings de tous les produits de la visite
     */
    public void calculerTotalFacingsProduits() {
        if (this.visitProduits != null && !this.visitProduits.isEmpty()) {
            this.totalFacingsProduits = this.visitProduits.stream()
                    .mapToInt(vp -> vp.getFacing() != null ? vp.getFacing() : 0)
                    .sum();
        } else {
            this.totalFacingsProduits = 0;
        }
    }
}
