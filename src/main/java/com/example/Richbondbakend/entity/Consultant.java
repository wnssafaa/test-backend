package com.example.Richbondbakend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("CONSULTANT")
public class Consultant extends user {

    private String nom;
    private String prenom;
    private String region;
    private String ville;
    private String telephone;
    private String specialite;
    private String niveauAcces;

    @ManyToOne
    @JoinColumn(name = "superviseur_id")
    private superviseur superviseur;

    @Column(name = "consultant_date_debut_consultation")
    private LocalDateTime dateDebutConsultation;
    
    @Column(name = "consultant_date_fin_consultation")
    private LocalDateTime dateFinConsultation;
    
    @Column(name = "consultant_statut_consultation")
    private String statutConsultation;

    // Constructeurs
    public Consultant() {
        super();
        this.setRole(Role.CONSULTANT);
    }

    public Consultant(String username, String email, String password) {
        super();
        this.setUsername(username);
        this.setEmail(email);
        this.setPassword(password);
        this.setRole(Role.CONSULTANT);
    }

    // Getters et Setters
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }

    public String getNiveauAcces() { return niveauAcces; }
    public void setNiveauAcces(String niveauAcces) { this.niveauAcces = niveauAcces; }

    public superviseur getSuperviseur() { return superviseur; }
    public void setSuperviseur(superviseur superviseur) { this.superviseur = superviseur; }

    public LocalDateTime getDateDebutConsultation() { return dateDebutConsultation; }
    public void setDateDebutConsultation(LocalDateTime dateDebutConsultation) { this.dateDebutConsultation = dateDebutConsultation; }

    public LocalDateTime getDateFinConsultation() { return dateFinConsultation; }
    public void setDateFinConsultation(LocalDateTime dateFinConsultation) { this.dateFinConsultation = dateFinConsultation; }

    public String getStatutConsultation() { return statutConsultation; }
    public void setStatutConsultation(String statutConsultation) { this.statutConsultation = statutConsultation; }

    @Override
    public String toString() {
        return "Consultant{" +
                "id=" + getId() +
                ", username='" + getUsername() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", region='" + region + '\'' +
                ", ville='" + ville + '\'' +
                ", specialite='" + specialite + '\'' +
                ", role=" + getRole() +
                '}';
    }
}
