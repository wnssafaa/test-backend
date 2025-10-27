package com.example.Richbondbakend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entité pour l'historique des stocks
 * Capture un snapshot du stock à chaque visite
 */
@Entity
@Table(name = "historique_stock")
public class HistoriqueStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "produit_id", nullable = false)
    private Produit produit;

    @ManyToOne(optional = false)
    @JoinColumn(name = "magasin_id", nullable = false)
    private Magasin magasin;

    @ManyToOne
    @JoinColumn(name = "visit_id")
    private Visit visit;

    /**
     * Quantité en stock au moment de la capture
     */
    @Column(nullable = false)
    private Integer quantite;

    /**
     * Facing au moment de la capture
     */
    private Integer facing;

    /**
     * Prix promotionnel au moment de la capture
     */
    private Double prixPromotionnel;

    /**
     * Prix de nouveauté au moment de la capture
     */
    private Double prixNouveaute;

    /**
     * Date et heure de la capture
     */
    @Column(nullable = false)
    private LocalDateTime dateCapture;

    /**
     * Statut du stock au moment de la capture
     */
    @Enumerated(EnumType.STRING)
    private StatutStock statut;

    /**
     * Variation par rapport à la capture précédente
     */
    private Integer variation;

    /**
     * Commentaire ou remarque
     */
    @Column(columnDefinition = "TEXT")
    private String commentaire;

    // Constructeurs
    public HistoriqueStock() {
        this.dateCapture = LocalDateTime.now();
    }

    public HistoriqueStock(Produit produit, Magasin magasin, Visit visit, 
                          Integer quantite, Integer facing, 
                          Double prixPromotionnel, Double prixNouveaute, 
                          StatutStock statut) {
        this.produit = produit;
        this.magasin = magasin;
        this.visit = visit;
        this.quantite = quantite;
        this.facing = facing;
        this.prixPromotionnel = prixPromotionnel;
        this.prixNouveaute = prixNouveaute;
        this.statut = statut;
        this.dateCapture = LocalDateTime.now();
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Produit getProduit() {
        return produit;
    }

    public void setProduit(Produit produit) {
        this.produit = produit;
    }

    public Magasin getMagasin() {
        return magasin;
    }

    public void setMagasin(Magasin magasin) {
        this.magasin = magasin;
    }

    public Visit getVisit() {
        return visit;
    }

    public void setVisit(Visit visit) {
        this.visit = visit;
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

