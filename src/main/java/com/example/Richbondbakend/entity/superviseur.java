package com.example.Richbondbakend.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("SUPERVISEUR")
public class superviseur extends user {

    @Column(name = "superviseur_date_debut_integration") // Explicit column mapping
    @JsonDeserialize(using = LocalDateDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateDebutIntegration;


    public LocalDate getDateDebutIntegration() {
        return dateDebutIntegration;
    }

    public void setDateDebutIntegration(LocalDate dateDebutIntegration) {
        this.dateDebutIntegration = dateDebutIntegration;
    }

    public LocalDate getDateSortie() {
        return dateSortie;
    }

    public void setDateSortie(LocalDate dateSortie) {
        this.dateSortie = dateSortie;
    }
    @Column(name = "superviseur_date_sortie") // Explicit column mapping
    @JsonDeserialize(using = LocalDateDeserializer.class)
//    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateSortie;
    private String nom;
    private String prenom;
    private String ville;

//    private String email;
    private String telephone;


    @Enumerated(EnumType.STRING)
    @Column(name = "region")
    private Region region;

    @OneToMany(mappedBy = "superviseur",
            cascade = {CascadeType.MERGE}, // Enlevez PERSIST et orphanRemoval
            fetch = FetchType.LAZY)
    @JsonIgnoreProperties("superviseur")
    private List<Merchendiseur> merchendiseurs = new ArrayList<>();

    @Transient
    private List<Long> merchendiseurIds = new ArrayList<>();

    // Constructeurs
    public superviseur() {
    }

    public superviseur(LocalDate dateDebutIntegration, LocalDate dateSortie, String nom, String prenom, String ville, String telephone, Region region, List<Merchendiseur> merchendiseurs, List<Long> merchendiseurIds) {
        this.dateDebutIntegration = dateDebutIntegration;
        this.dateSortie = dateSortie;
        this.nom = nom;
        this.prenom = prenom;
        this.ville = ville;

//        this.email = email;
        this.telephone = telephone;
        this.region = region;
        this.merchendiseurs = merchendiseurs;
        this.merchendiseurIds = merchendiseurIds;
    }

    public superviseur(String nom, String prenom, String email) {
        this.nom = nom;
        this.prenom = prenom;
//        this.email = email;
    }

    // Getters et Setters
//    public Long getId() {
//        return id;
//    }
//
//    public void setId(Long id) {
//        this.id = id;
//    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }




//    public String getEmail() {
//        return email;
//    }
//
//    public void setEmail(String email) {
//        this.email = email;
//    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public Region getRegion() {
        return region;
    }

    public void setRegion(Region region) {
        this.region = region;
    }

    public List<Merchendiseur> getMerchendiseurs() {
        return merchendiseurs;
    }

    public void setMerchendiseurs(List<Merchendiseur> merchendiseurs) {
        this.merchendiseurs = merchendiseurs;
    }

    public List<Long> getMerchendiseurIds() {
        return merchendiseurIds;
    }

    public void setMerchendiseurIds(List<Long> merchendiseurIds) {
        this.merchendiseurIds = merchendiseurIds;
    }

    // Méthodes utilitaires
    @PostLoad
    private void populateMerchendiseurIds() {
        if (merchendiseurs != null) {
            this.merchendiseurIds = merchendiseurs.stream()
                    .map(Merchendiseur::getId)
                    .toList();
        }
    }

    public void addMerchendiseur(Merchendiseur merchendiseur) {
        if (merchendiseurs == null) {
            merchendiseurs = new ArrayList<>();
        }
        merchendiseurs.add(merchendiseur);
        merchendiseur.setSuperviseur(this);
    }

    public void removeMerchendiseur(Merchendiseur merchendiseur) {
        merchendiseurs.remove(merchendiseur);
        merchendiseur.setSuperviseur(null);
    }



    @Override
    public int hashCode() {
        return getClass().hashCode();
    }


}