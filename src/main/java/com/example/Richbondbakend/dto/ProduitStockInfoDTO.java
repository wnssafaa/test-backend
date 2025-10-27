package com.example.Richbondbakend.dto;

/**
 * DTO pour les informations de stock d'un produit
 */
public class ProduitStockInfoDTO {
    private Long produitId;
    private String produitMarque;
    private String produitReference;
    private String produitArticle;
    private String produitImageUrl;
    
    // Stock total du produit dans un magasin spécifique (si applicable)
    private Long magasinId;
    private String magasinNom;
    private Integer stockDansMagasin;
    
    // Informations globales du produit
    private Integer stockTotalGlobal; // Stock total dans tous les magasins
    private Integer nombreMagasinsAvecStock; // Nombre de magasins qui ont ce produit
    private Integer nombreMagasinsEnRupture; // Nombre de magasins en rupture pour ce produit

    // Constructeur par défaut
    public ProduitStockInfoDTO() {}

    // Constructeur pour un produit dans un magasin spécifique
    public ProduitStockInfoDTO(Long produitId, String produitMarque, String produitReference, 
                                String produitArticle, Long magasinId, String magasinNom, 
                                Integer stockDansMagasin) {
        this.produitId = produitId;
        this.produitMarque = produitMarque;
        this.produitReference = produitReference;
        this.produitArticle = produitArticle;
        this.magasinId = magasinId;
        this.magasinNom = magasinNom;
        this.stockDansMagasin = stockDansMagasin;
    }

    // Constructeur pour informations globales d'un produit
    public ProduitStockInfoDTO(Long produitId, String produitMarque, String produitReference, 
                                String produitArticle, Integer stockTotalGlobal, 
                                Integer nombreMagasinsAvecStock, Integer nombreMagasinsEnRupture) {
        this.produitId = produitId;
        this.produitMarque = produitMarque;
        this.produitReference = produitReference;
        this.produitArticle = produitArticle;
        this.stockTotalGlobal = stockTotalGlobal;
        this.nombreMagasinsAvecStock = nombreMagasinsAvecStock;
        this.nombreMagasinsEnRupture = nombreMagasinsEnRupture;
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

    public String getProduitReference() {
        return produitReference;
    }

    public void setProduitReference(String produitReference) {
        this.produitReference = produitReference;
    }

    public String getProduitArticle() {
        return produitArticle;
    }

    public void setProduitArticle(String produitArticle) {
        this.produitArticle = produitArticle;
    }

    public String getProduitImageUrl() {
        return produitImageUrl;
    }

    public void setProduitImageUrl(String produitImageUrl) {
        this.produitImageUrl = produitImageUrl;
    }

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

    public Integer getStockDansMagasin() {
        return stockDansMagasin;
    }

    public void setStockDansMagasin(Integer stockDansMagasin) {
        this.stockDansMagasin = stockDansMagasin;
    }

    public Integer getStockTotalGlobal() {
        return stockTotalGlobal;
    }

    public void setStockTotalGlobal(Integer stockTotalGlobal) {
        this.stockTotalGlobal = stockTotalGlobal;
    }

    public Integer getNombreMagasinsAvecStock() {
        return nombreMagasinsAvecStock;
    }

    public void setNombreMagasinsAvecStock(Integer nombreMagasinsAvecStock) {
        this.nombreMagasinsAvecStock = nombreMagasinsAvecStock;
    }

    public Integer getNombreMagasinsEnRupture() {
        return nombreMagasinsEnRupture;
    }

    public void setNombreMagasinsEnRupture(Integer nombreMagasinsEnRupture) {
        this.nombreMagasinsEnRupture = nombreMagasinsEnRupture;
    }
}


