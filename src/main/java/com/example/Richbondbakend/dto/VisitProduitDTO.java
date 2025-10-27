package com.example.Richbondbakend.dto;

import com.example.Richbondbakend.entity.Produit;

public class VisitProduitDTO {
    private Long produitId;
    private String marque;
    private String reference;
    private String categorie;
    private String article;
    private String type;
    private String dimensions;
    private boolean disponible;
    private String image;
    private String famille;
    private String sousMarques;
    private String codeEAN;
    private String designationArticle;
    private Double prix;
    private Double prixNouveaute; // Prix de nouveauté spécifique à cette visite
    private Double prixPromotionnel; // Prix promotionnel spécifique à cette visite
    private Integer stock; // Stock spécifique à cette visite
    private Integer facing; // Facing observé dans le magasin

    // Constructeurs
    public VisitProduitDTO() {}

    public VisitProduitDTO(Produit produit, Double prixNouveaute, Double prixPromotionnel, Integer stock, Integer facing) {
        this.produitId = produit.getId();
        this.marque = produit.getMarque();
        this.reference = produit.getReference();
        this.categorie = produit.getCategorie();
        this.article = produit.getArticle();
        this.type = produit.getType();
        this.dimensions = produit.getDimensions();
        this.disponible = produit.isDisponible();
        // Récupérer l'URL de l'image ou l'ancien champ Base64
        if (produit.getImage() != null) {
            this.image = produit.getImageUrl(); // URL de l'image
        } else {
            this.image = produit.getImageBase64(); // Ancien champ Base64 pour compatibilité
        }
        this.famille = produit.getFamille();
        this.sousMarques = produit.getSousMarques();
        this.codeEAN = produit.getCodeEAN();
        this.designationArticle = produit.getDesignationArticle();
        this.prix = produit.getPrix();
        this.prixNouveaute = prixNouveaute;
        this.prixPromotionnel = prixPromotionnel;
        this.stock = stock;
        this.facing = facing;
    }

    // Getters et Setters
    public Long getProduitId() {
        return produitId;
    }

    public void setProduitId(Long produitId) {
        this.produitId = produitId;
    }

    public String getMarque() {
        return marque;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public String getArticle() {
        return article;
    }

    public void setArticle(String article) {
        this.article = article;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDimensions() {
        return dimensions;
    }

    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getFamille() {
        return famille;
    }

    public void setFamille(String famille) {
        this.famille = famille;
    }

    public String getSousMarques() {
        return sousMarques;
    }

    public void setSousMarques(String sousMarques) {
        this.sousMarques = sousMarques;
    }

    public String getCodeEAN() {
        return codeEAN;
    }

    public void setCodeEAN(String codeEAN) {
        this.codeEAN = codeEAN;
    }

    public String getDesignationArticle() {
        return designationArticle;
    }

    public void setDesignationArticle(String designationArticle) {
        this.designationArticle = designationArticle;
    }

    public Double getPrix() {
        return prix;
    }

    public void setPrix(Double prix) {
        this.prix = prix;
    }

    public Double getPrixNouveaute() {
        return prixNouveaute;
    }

    public void setPrixNouveaute(Double prixNouveaute) {
        this.prixNouveaute = prixNouveaute;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Double getPrixPromotionnel() {
        return prixPromotionnel;
    }

    public void setPrixPromotionnel(Double prixPromotionnel) {
        this.prixPromotionnel = prixPromotionnel;
    }

    public Integer getFacing() {
        return facing;
    }

    public void setFacing(Integer facing) {
        this.facing = facing;
    }
}
