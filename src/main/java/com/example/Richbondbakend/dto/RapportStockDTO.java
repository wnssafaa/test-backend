package com.example.Richbondbakend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO pour un rapport de stock sur une période
 */
public class RapportStockDTO {
    private Long magasinId;
    private String magasinNom;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime periodeDebut;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime periodeFin;
    
    private String typePeriode; // SEMAINE, MOIS, CUSTOM
    
    // Statistiques de la période
    private Integer stockDebutPeriode;
    private Integer stockFinPeriode;
    private Integer variationTotale;
    private Double variationMoyenne;
    private Integer nombreVisites;
    
    // Détails par produit
    private List<HistoriqueStockDTO> historique;
    
    // Produits avec plus grande variation
    private List<ProduitVariationDTO> topVariations;

    // Constructeur par défaut
    public RapportStockDTO() {}

    // Getters et Setters
    public Long getMagasinId() {
        return magasinId;
    }

    public void setMagasinId(Long magasinId) {
        this.magasinId = magasinId;
    }

    public String getMagasinNom() {
        return magasinNom;
    }

    public void setMagasinNom(String magasinNom) {
        this.magasinNom = magasinNom;
    }

    public LocalDateTime getPeriodeDebut() {
        return periodeDebut;
    }

    public void setPeriodeDebut(LocalDateTime periodeDebut) {
        this.periodeDebut = periodeDebut;
    }

    public LocalDateTime getPeriodeFin() {
        return periodeFin;
    }

    public void setPeriodeFin(LocalDateTime periodeFin) {
        this.periodeFin = periodeFin;
    }

    public String getTypePeriode() {
        return typePeriode;
    }

    public void setTypePeriode(String typePeriode) {
        this.typePeriode = typePeriode;
    }

    public Integer getStockDebutPeriode() {
        return stockDebutPeriode;
    }

    public void setStockDebutPeriode(Integer stockDebutPeriode) {
        this.stockDebutPeriode = stockDebutPeriode;
    }

    public Integer getStockFinPeriode() {
        return stockFinPeriode;
    }

    public void setStockFinPeriode(Integer stockFinPeriode) {
        this.stockFinPeriode = stockFinPeriode;
    }

    public Integer getVariationTotale() {
        return variationTotale;
    }

    public void setVariationTotale(Integer variationTotale) {
        this.variationTotale = variationTotale;
    }

    public Double getVariationMoyenne() {
        return variationMoyenne;
    }

    public void setVariationMoyenne(Double variationMoyenne) {
        this.variationMoyenne = variationMoyenne;
    }

    public Integer getNombreVisites() {
        return nombreVisites;
    }

    public void setNombreVisites(Integer nombreVisites) {
        this.nombreVisites = nombreVisites;
    }

    public List<HistoriqueStockDTO> getHistorique() {
        return historique;
    }

    public void setHistorique(List<HistoriqueStockDTO> historique) {
        this.historique = historique;
    }

    public List<ProduitVariationDTO> getTopVariations() {
        return topVariations;
    }

    public void setTopVariations(List<ProduitVariationDTO> topVariations) {
        this.topVariations = topVariations;
    }
}

