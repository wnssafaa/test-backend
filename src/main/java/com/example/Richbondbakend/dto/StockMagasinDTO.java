package com.example.Richbondbakend.dto;

import com.example.Richbondbakend.entity.StockMagasin;
import com.example.Richbondbakend.entity.StatutStock;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

/**
 * DTO pour représenter le stock d'un produit dans un magasin
 */
public class StockMagasinDTO {
    private Long id;
    private Long produitId;
    private String produitMarque;
    private String produitReference;
    private String produitArticle;
    private String produitImageUrl;
    private Long magasinId;
    private String magasinNom;
    private String magasinVille;
    private Integer quantite;
    private Integer facing;
    private Double prixPromotionnel;
    private Double prixNouveaute;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime derniereMiseAJour;
    
    private Long derniereVisiteId;
    private StatutStock statut;
    private String commentaire;

    // Constructeur par défaut
    public StockMagasinDTO() {}

    // Constructeur à partir de l'entité
    public StockMagasinDTO(StockMagasin stock) {
        this.id = stock.getId();
        this.produitId = stock.getProduit().getId();
        this.produitMarque = stock.getProduit().getMarque();
        this.produitReference = stock.getProduit().getReference();
        this.produitArticle = stock.getProduit().getArticle();
        this.produitImageUrl = stock.getProduit().getImageUrl();
        this.magasinId = stock.getMagasin().getId();
        this.magasinNom = stock.getMagasin().getNom();
        this.magasinVille = stock.getMagasin().getVille();
        this.quantite = stock.getQuantite();
        this.facing = stock.getFacing();
        this.prixPromotionnel = stock.getPrixPromotionnel();
        this.prixNouveaute = stock.getPrixNouveaute();
        this.derniereMiseAJour = stock.getDerniereMiseAJour();
        this.derniereVisiteId = stock.getDerniereVisiteId();
        this.statut = stock.getStatut();
        this.commentaire = stock.getCommentaire();
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getMagasinVille() {
        return magasinVille;
    }

    public void setMagasinVille(String magasinVille) {
        this.magasinVille = magasinVille;
    }

    public Integer getQuantite() {
        return quantite;
    }

    public void setQuantite(Integer quantite) {
        this.quantite = quantite;
    }

    public Integer getFacing() {
        return facing;
    }

    public void setFacing(Integer facing) {
        this.facing = facing;
    }

    public Double getPrixPromotionnel() {
        return prixPromotionnel;
    }

    public void setPrixPromotionnel(Double prixPromotionnel) {
        this.prixPromotionnel = prixPromotionnel;
    }

    public Double getPrixNouveaute() {
        return prixNouveaute;
    }

    public void setPrixNouveaute(Double prixNouveaute) {
        this.prixNouveaute = prixNouveaute;
    }

    public LocalDateTime getDerniereMiseAJour() {
        return derniereMiseAJour;
    }

    public void setDerniereMiseAJour(LocalDateTime derniereMiseAJour) {
        this.derniereMiseAJour = derniereMiseAJour;
    }

    public Long getDerniereVisiteId() {
        return derniereVisiteId;
    }

    public void setDerniereVisiteId(Long derniereVisiteId) {
        this.derniereVisiteId = derniereVisiteId;
    }

    public StatutStock getStatut() {
        return statut;
    }

    public void setStatut(StatutStock statut) {
        this.statut = statut;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }
}

