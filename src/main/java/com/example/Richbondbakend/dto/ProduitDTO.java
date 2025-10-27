package com.example.Richbondbakend.dto;

import com.example.Richbondbakend.entity.Produit;
import com.example.Richbondbakend.entity.ProduitImage;
import java.util.List;
import java.util.stream.Collectors;

public class ProduitDTO {
    private Long id;
    private String marque;
    private String reference;
    private String categorie;
    private Double prix;
    private String article;
    private String type;
    private String dimensions;
    private boolean disponible;
    private String famille;
    private String sousMarques;
    private String codeEAN;
    private String designationArticle;

    // Ancien champ image (Base64) - pour compatibilité
    private String image;

    // Nouveau système d'images - Une seule image par produit
    private ProduitImageDTO imageData;
    private String imageUrl;
    private String thumbnailUrl;

    public ProduitDTO() {}

    public ProduitDTO(Produit produit) {
        this.id = produit.getId();
        this.marque = produit.getMarque();
        this.reference = produit.getReference();
        this.categorie = produit.getCategorie();
        this.prix = produit.getPrix();
        this.article = produit.getArticle();
        this.type = produit.getType();
        this.dimensions = produit.getDimensions();
        this.disponible = produit.isDisponible();
        this.famille = produit.getFamille();
        this.sousMarques = produit.getSousMarques();
        this.codeEAN = produit.getCodeEAN();
        this.designationArticle = produit.getDesignationArticle();

        // Ancien système (Base64) - garder pour compatibilité
        this.image = produit.getImageBase64();

        // Si pas d'image Base64 mais qu'il y a une image par URL, utiliser l'URL
        if (this.image == null && produit.getImage() != null) {
            this.image = produit.getImageUrl();
        }

        // Nouveau système d'images - Une seule image par produit
        if (produit.getImage() != null) {
            this.imageData = new ProduitImageDTO(produit.getImage());
            this.imageUrl = produit.getImageUrl();
            this.thumbnailUrl = produit.getThumbnailUrl();
        }
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Double getPrix() {
        return prix;
    }

    public void setPrix(Double prix) {
        this.prix = prix;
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

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public ProduitImageDTO getImageData() {
        return imageData;
    }

    public void setImageData(ProduitImageDTO imageData) {
        this.imageData = imageData;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }
}
