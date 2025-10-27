package com.example.Richbondbakend.dto;

/**
 * DTO pour les variations de stock d'un produit
 */
public class ProduitVariationDTO {
    private Long produitId;
    private String produitMarque;
    private String produitArticle;
    private Integer stockInitial;
    private Integer stockFinal;
    private Integer variation;
    private Double variationPourcentage;

    // Constructeur par défaut
    public ProduitVariationDTO() {}

    // Constructeur complet
    public ProduitVariationDTO(Long produitId, String produitMarque, String produitArticle,
                               Integer stockInitial, Integer stockFinal) {
        this.produitId = produitId;
        this.produitMarque = produitMarque;
        this.produitArticle = produitArticle;
        this.stockInitial = stockInitial;
        this.stockFinal = stockFinal;
        this.variation = stockFinal - stockInitial;
        
        if (stockInitial != null && stockInitial > 0) {
            this.variationPourcentage = ((stockFinal - stockInitial) * 100.0) / stockInitial;
        } else {
            this.variationPourcentage = 0.0;
        }
    }

    // Getters et Setters
    public Long getProduitId() {
        return produitId;
    }

    public void setProduitId(Long produitId) {
        this.produitId = produitId;
    }

    public String getProduitMarque() {
        return produitMarque;
    }

    public void setProduitMarque(String produitMarque) {
        this.produitMarque = produitMarque;
    }

    public String getProduitArticle() {
        return produitArticle;
    }

    public void setProduitArticle(String produitArticle) {
        this.produitArticle = produitArticle;
    }

    public Integer getStockInitial() {
        return stockInitial;
    }

    public void setStockInitial(Integer stockInitial) {
        this.stockInitial = stockInitial;
    }

    public Integer getStockFinal() {
        return stockFinal;
    }

    public void setStockFinal(Integer stockFinal) {
        this.stockFinal = stockFinal;
    }

    public Integer getVariation() {
        return variation;
    }

    public void setVariation(Integer variation) {
        this.variation = variation;
    }

    public Double getVariationPourcentage() {
        return variationPourcentage;
    }

    public void setVariationPourcentage(Double variationPourcentage) {
        this.variationPourcentage = variationPourcentage;
    }
}

