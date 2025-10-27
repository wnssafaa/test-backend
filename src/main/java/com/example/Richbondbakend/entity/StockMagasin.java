package com.example.Richbondbakend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entité représentant le stock d'un produit dans un magasin spécifique
 * Le stock est calculé à partir des données collectées lors des visites
 */
@Entity
@Table(name = "stock_magasin", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"produit_id", "magasin_id"}))
public class StockMagasin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "produit_id", nullable = false)
    private Produit produit;

    @ManyToOne(optional = false)
    @JoinColumn(name = "magasin_id", nullable = false)
    private Magasin magasin;

    /**
     * Quantité en stock (dernière valeur enregistrée lors d'une visite)
     */
    @Column(nullable = false)
    private Integer quantite;

    /**
     * Nombre de faces du produit exposées (facing)
     */
    private Integer facing;

    /**
     * Prix promotionnel actuellement appliqué
     */
    private Double prixPromotionnel;

    /**
     * Prix de nouveauté (si applicable)
     */
    private Double prixNouveaute;

    /**
     * Date de la dernière mise à jour du stock (date de la dernière visite)
     */
    @Column(nullable = false)
    private LocalDateTime derniereMiseAJour;

    /**
     * ID de la dernière visite qui a mis à jour ce stock
     */
    @Column(name = "derniere_visite_id")
    private Long derniereVisiteId;

    /**
     * Statut du stock
     */
    @Enumerated(EnumType.STRING)
    private StatutStock statut;

    /**
     * Commentaire ou remarque sur le stock
     */
    @Column(columnDefinition = "TEXT")
    private String commentaire;

    // Constructeurs
    public StockMagasin() {
        this.derniereMiseAJour = LocalDateTime.now();
        this.statut = StatutStock.DISPONIBLE;
    }

    public StockMagasin(Produit produit, Magasin magasin, Integer quantite) {
        this.produit = produit;
        this.magasin = magasin;
        this.quantite = quantite;
        this.derniereMiseAJour = LocalDateTime.now();
        this.statut = determinerStatut(quantite);
    }

    // Méthode utilitaire pour déterminer le statut en fonction de la quantité
    private StatutStock determinerStatut(Integer quantite) {
        if (quantite == null || quantite == 0) {
            return StatutStock.RUPTURE;
        } else if (quantite < 5) {
            return StatutStock.STOCK_BAS;
        } else {
            return StatutStock.DISPONIBLE;
        }
    }

    // Méthode pour mettre à jour le stock à partir d'une visite
    public void mettreAJourDepuisVisite(Integer nouvelleQuantite, Integer nouveauFacing, 
                                        Double nouveauPrixPromotionnel, Double nouveauPrixNouveaute, 
                                        Long visiteId) {
        this.quantite = nouvelleQuantite;
        this.facing = nouveauFacing;
        this.prixPromotionnel = nouveauPrixPromotionnel;
        this.prixNouveaute = nouveauPrixNouveaute;
        this.derniereMiseAJour = LocalDateTime.now();
        this.derniereVisiteId = visiteId;
        this.statut = determinerStatut(nouvelleQuantite);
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

    public Integer getQuantite() {
        return quantite;
    }

    public void setQuantite(Integer quantite) {
        this.quantite = quantite;
        this.statut = determinerStatut(quantite);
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

