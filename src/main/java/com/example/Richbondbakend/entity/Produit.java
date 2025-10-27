package com.example.Richbondbakend.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import java.util.List;
import jakarta.persistence.*;
import java.util.ArrayList;

@Entity
@Table(name = "produit")
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String marque;
    private String reference;
    private String categorie;

    // Ancien champ image (Base64) - à supprimer progressivement
    @Column(columnDefinition = "LONGTEXT")
    private String imageBase64;

    // Nouveau système d'images par URL - Une seule image par produit
    @JsonManagedReference
    @OneToOne(mappedBy = "produit", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private ProduitImage image;

    private Double prix;

    public Double getPrix() {
        return prix;
    }

    public void setPrix(Double prix) {
        this.prix = prix;
    }

    // URL ou base64
    private String article;     // Nom commercial
    private String type;        // Ex: HYPER, MARCHÉ, etc.
    private String dimensions;  // ex: 190×140
    private boolean disponible;

    // Nouveaux attributs d'après le tableau
    private String famille;         // ex: "MATELAS"
    private String sousMarques;     // ex: "R VITAL"
    private String codeEAN;         // ex: "6111250526067"
    private String designationArticle; // ex: "R VITAL 190X090"

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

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

    public String getImageBase64() {
        return imageBase64;
    }

    public void setImageBase64(String imageBase64) {
        this.imageBase64 = imageBase64;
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

    // Getters et Setters pour les nouveaux attributs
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

    // Méthodes pour gérer l'image unique
    public ProduitImage getImage() {
        return image;
    }

    public void setImage(ProduitImage image) {
        this.image = image;
        if (image != null) {
            image.setProduit(this);
        }
    }

    // Méthode pour obtenir l'URL de l'image (pour compatibilité)
    public String getImageUrl() {
        if (image != null) {
            return "/api/produits/" + id + "/images/" + image.getId();
        }
        return null;
    }

    // Méthode pour obtenir l'URL de la thumbnail
    public String getThumbnailUrl() {
        if (image != null) {
            return "/api/produits/" + id + "/images/" + image.getId() + "/thumbnail";
        }
        return null;
    }

}
