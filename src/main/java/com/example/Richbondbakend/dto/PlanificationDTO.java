package com.example.Richbondbakend.dto;

import com.example.Richbondbakend.entity.StatutVisite;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public class PlanificationDTO {
    private Long id;
    private Long magasinId;
    private String magasinNom;
    private String magasinVille;

    // Ajoutez ces champs pour le merchandiser
    private Long merchandiserId;
    private String merchandiserNom;
    private String merchandiserPrenom;
    private String merchandiserEmail;
    private String merchandiserTelephone;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime dateVisite;

    private StatutVisite statut;
    private String commentaire;
    private Integer dureeVisite;
    private boolean valide;

    // Ajoutez également la date de création si nécessaire
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime dateCreation;

    // Constructeur mis à jour
    public PlanificationDTO(Long id, Long magasinId, String magasinNom, String magasinVille,
                            Long merchandiserId, String merchandiserNom, String merchandiserPrenom,
                            String merchandiserEmail, String merchandiserTelephone,
                            LocalDateTime dateVisite, StatutVisite statut, String commentaire,
                            Integer dureeVisite, boolean valide, LocalDateTime dateCreation) {
        this.id = id;
        this.magasinId = magasinId;
        this.magasinNom = magasinNom;
        this.magasinVille = magasinVille;
        this.merchandiserId = merchandiserId;
        this.merchandiserNom = merchandiserNom;
        this.merchandiserPrenom = merchandiserPrenom;
        this.merchandiserEmail = merchandiserEmail;
        this.merchandiserTelephone = merchandiserTelephone;
        this.dateVisite = dateVisite;
        this.statut = statut;
        this.commentaire = commentaire;
        this.dureeVisite = dureeVisite;
        this.valide = valide;
        this.dateCreation = dateCreation;
    }

    // Getters et Setters pour les nouveaux champs
    public Long getMerchandiserId() {
        return merchandiserId;
    }

    public void setMerchandiserId(Long merchandiserId) {
        this.merchandiserId = merchandiserId;
    }

    public String getMerchandiserNom() {
        return merchandiserNom;
    }

    public void setMerchandiserNom(String merchandiserNom) {
        this.merchandiserNom = merchandiserNom;
    }

    public String getMerchandiserPrenom() {
        return merchandiserPrenom;
    }

    public void setMerchandiserPrenom(String merchandiserPrenom) {
        this.merchandiserPrenom = merchandiserPrenom;
    }

    public String getMerchandiserEmail() {
        return merchandiserEmail;
    }

    public void setMerchandiserEmail(String merchandiserEmail) {
        this.merchandiserEmail = merchandiserEmail;
    }

    public String getMerchandiserTelephone() {
        return merchandiserTelephone;
    }

    public void setMerchandiserTelephone(String merchandiserTelephone) {
        this.merchandiserTelephone = merchandiserTelephone;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    // Les autres getters et setters existants restent inchangés...
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDateTime getDateVisite() {
        return dateVisite;
    }

    public void setDateVisite(LocalDateTime dateVisite) {
        this.dateVisite = dateVisite;
    }

    public StatutVisite getStatut() {
        return statut;
    }

    public void setStatut(StatutVisite statut) {
        this.statut = statut;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public Integer getDureeVisite() {
        return dureeVisite;
    }

    public void setDureeVisite(Integer dureeVisite) {
        this.dureeVisite = dureeVisite;
    }

    public boolean isValide() {
        return valide;
    }

    public void setValide(boolean valide) {
        this.valide = valide;
    }

    // Constructeur par défaut
    public PlanificationDTO() {}
}