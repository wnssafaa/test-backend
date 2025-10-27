package com.example.Richbondbakend.dto;

/**
 * DTO pour les statistiques de stock d'un magasin
 */
public class StockStatistiquesDTO {
    private Long magasinId;
    private String magasinNom;
    private Long totalProduits;
    private Long produitsDisponibles;
    private Long produitsStockBas;
    private Long produitsEnRupture;
    private Long produitsEnPromotion;
    private Double tauxDisponibilite; // Pourcentage de produits disponibles
    private Integer stockTotal; // Total de toutes les quantités en stock dans le magasin

    // Constructeur par défaut
    public StockStatistiquesDTO() {}

    // Constructeur complet
    public StockStatistiquesDTO(Long magasinId, String magasinNom, Long totalProduits, 
                                Long produitsDisponibles, Long produitsStockBas, 
                                Long produitsEnRupture, Long produitsEnPromotion, Integer stockTotal) {
        this.magasinId = magasinId;
        this.magasinNom = magasinNom;
        this.totalProduits = totalProduits;
        this.produitsDisponibles = produitsDisponibles;
        this.produitsStockBas = produitsStockBas;
        this.produitsEnRupture = produitsEnRupture;
        this.produitsEnPromotion = produitsEnPromotion;
        this.stockTotal = stockTotal;
        
        // Calculer le taux de disponibilité
        if (totalProduits != null && totalProduits > 0) {
            this.tauxDisponibilite = (produitsDisponibles.doubleValue() / totalProduits.doubleValue()) * 100;
        } else {
            this.tauxDisponibilite = 0.0;
        }
    }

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

    public Long getTotalProduits() {
        return totalProduits;
    }

    public void setTotalProduits(Long totalProduits) {
        this.totalProduits = totalProduits;
    }

    public Long getProduitsDisponibles() {
        return produitsDisponibles;
    }

    public void setProduitsDisponibles(Long produitsDisponibles) {
        this.produitsDisponibles = produitsDisponibles;
    }

    public Long getProduitsStockBas() {
        return produitsStockBas;
    }

    public void setProduitsStockBas(Long produitsStockBas) {
        this.produitsStockBas = produitsStockBas;
    }

    public Long getProduitsEnRupture() {
        return produitsEnRupture;
    }

    public void setProduitsEnRupture(Long produitsEnRupture) {
        this.produitsEnRupture = produitsEnRupture;
    }

    public Long getProduitsEnPromotion() {
        return produitsEnPromotion;
    }

    public void setProduitsEnPromotion(Long produitsEnPromotion) {
        this.produitsEnPromotion = produitsEnPromotion;
    }

    public Double getTauxDisponibilite() {
        return tauxDisponibilite;
    }

    public void setTauxDisponibilite(Double tauxDisponibilite) {
        this.tauxDisponibilite = tauxDisponibilite;
    }

    public Integer getStockTotal() {
        return stockTotal;
    }

    public void setStockTotal(Integer stockTotal) {
        this.stockTotal = stockTotal;
    }
}

