package com.example.Richbondbakend.dto;

import com.example.Richbondbakend.entity.HistoriqueStock;
import com.example.Richbondbakend.entity.StatutStock;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

/**
 * DTO pour l'historique de stock
 */
public class HistoriqueStockDTO {
    private Long id;
    private Long produitId;
    private String produitMarque;
    private String produitArticle;
    private Long magasinId;
    private String magasinNom;
    private Long visitId;
    private Integer quantite;
    private Integer facing;
    private Double prixPromotionnel;
    private Double prixNouveaute;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dateCapture;
    
    private StatutStock statut;
    private Integer variation;
    private String commentaire;

    // Constructeur par défaut
    public HistoriqueStockDTO() {}

    // Constructeur à partir de l'entité
    public HistoriqueStockDTO(HistoriqueStock historique) {
        this.id = historique.getId();
        this.produitId = historique.getProduit().getId();
        this.produitMarque = historique.getProduit().getMarque();
        this.produitArticle = historique.getProduit().getArticle();
        this.magasinId = historique.getMagasin().getId();
        this.magasinNom = historique.getMagasin().getNom();
        this.visitId = historique.getVisit() != null ? historique.getVisit().getId() : null;
        this.quantite = historique.getQuantite();
        this.facing = historique.getFacing();
        this.prixPromotionnel = historique.getPrixPromotionnel();
        this.prixNouveaute = historique.getPrixNouveaute();
        this.dateCapture = historique.getDateCapture();
        this.statut = historique.getStatut();
        this.variation = historique.getVariation();
        this.commentaire = historique.getCommentaire();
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

    public String getProduitArticle() {
        return produitArticle;
    }

    public void setProduitArticle(String produitArticle) {
        this.produitArticle = produitArticle;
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

    public Long getVisitId() {
        return visitId;
    }

    public void setVisitId(Long visitId) {
        this.visitId = visitId;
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

    public LocalDateTime getDateCapture() {
        return dateCapture;
    }

    public void setDateCapture(LocalDateTime dateCapture) {
        this.dateCapture = dateCapture;
    }

    public StatutStock getStatut() {
        return statut;
    }

    public void setStatut(StatutStock statut) {
        this.statut = statut;
    }

    public Integer getVariation() {
        return variation;
    }

    public void setVariation(Integer variation) {
        this.variation = variation;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }
}

