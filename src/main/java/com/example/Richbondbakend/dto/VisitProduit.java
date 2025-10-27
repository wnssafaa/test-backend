package com.example.Richbondbakend.dto;

import com.example.Richbondbakend.entity.Produit;
import com.example.Richbondbakend.entity.Visit;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

@Entity
@Table(name = "visit_produits")
public class VisitProduit {

      @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "visit_id")
    @JsonBackReference
    private Visit visit;

    @ManyToOne
    @JoinColumn(name = "produit_id")
    private Produit produit;

    // Prix de nouveauté spécifique à cette visite pour ce produit
    private Double prixNouveaute;
    
    // Prix promotionnel spécifique à cette visite pour ce produit
    private Double prixPromotionnel;
    
    // Stock spécifique à cette visite pour ce produit
    private Integer stock;
    
    // Facing (nombre de faces du produit) observé dans le magasin
    private Integer facing;

    // Constructeurs
    public VisitProduit() {}

    public VisitProduit(Visit visit, Produit produit, Double prixNouveaute, Double prixPromotionnel, Integer stock, Integer facing) {
        this.visit = visit;
        this.produit = produit;
        this.prixNouveaute = prixNouveaute;
        this.prixPromotionnel = prixPromotionnel;
        this.stock = stock;
        this.facing = facing;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Visit getVisit() {
        return visit;
    }

    public void setVisit(Visit visit) {
        this.visit = visit;
    }

    public Produit getProduit() {
        return produit;
    }

    public void setProduit(Produit produit) {
        this.produit = produit;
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
