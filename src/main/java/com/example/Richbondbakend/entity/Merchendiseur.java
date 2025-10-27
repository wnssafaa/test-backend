package com.example.Richbondbakend.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("MERCHANDISEUR")
public class Merchendiseur extends user {
    //PROBLEMDE ROLE DE MERCH DANS LA BASE DE DONNES
    //MOTS PASS OBLIER
    //LOCALISATION DE MERCH DOITETRE MEME LOCALISATION DE MAGASIN
    //LA SOMME DE VIST QUI FAIT CE MERCH
    //LA VIST DOITRE AJOUTER JUST APRES CLIQUE SUR TERMINER LA COMMNDE PAS CONFIRMER
    //REMLIR LES CHAMPS QUI NULL
    //LA VIST DOIT ETRE AJOUTER UNE SUEL FOIS POUR QUE UNE SEUL VISIT CNTIEN UNE LIST DE PRODUIT SINON CHQUE VISIT DOITE TRE CONTIN UN PRODUIT
  //LOCALISATION DOIT ETRE AFFICHER EXATEMENT
    //diviser pour chque visit de produit si infos
    //verfication de update alors leur de update j voix que merch et  et et meme pour image
    //problem de ajput de sup via web problem de mot pass oblier dans tout les role
    //deatille de vist pour suo dan le cas de clique sur planif
    // DATE DE DERNIERE CONX ET NOTIFICATION POUR ADMIN ET MERCH ET SUO
    //les statistique doit etre 100% dynamique
    //les notification pour sup et merch et admin
    //une base avec des valeur vrai
    //localisation et mot passe oblier ajourdhui!!
    //syle de web
    //Vidibility de passwoed dans les deux
    private String nom;
    private String prenom;
    private String region;
    private String ville;
    private String marqueCouverte;
    private String localisation;

    private String type;
    private String telephone;

    @ElementCollection
    @CollectionTable(name = "merchandiseur_magasins", joinColumns = @JoinColumn(name = "merchandiseur_id"))
    @Column(name = "magasin_id")
    @JsonIgnoreProperties({"magasinIds", "superviseur"})
    private List<Long> magasinIds = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "superviseur_id")
    @JsonBackReference
    private superviseur superviseur;
    @Column(name = "merchandiseur_date_debut_integration")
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

    @Column(name = "merchandiseur_date_sortie")
    private LocalDate dateSortie;
    
    /**
     * Statut d'invitation du merchandiseur
     * - null : Pas d'invitation en cours (merchandiseur actif normal)
     * - EN_ATTENTE : Invité, en attente d'acceptation
     * - ACCEPTE : Invitation acceptée
     * - REFUSE : Invitation refusée
     * - EXPIRE : Invitation expirée
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "merchandiseur_invite_status")
    private InviteStatus inviteStatus;
    
    /**
     * Date d'envoi de l'invitation
     */
    @Column(name = "merchandiseur_date_invitation")
    private LocalDate dateInvitation;
    
    @ElementCollection
    private List<String> marques;

    @ElementCollection
    private List<String> enseignes;

    @OneToMany(mappedBy = "merchandiser", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties("merchandiser") // Modifiez ceci (remplacez @JsonManagedReference)
    private List<Planification> planifications = new ArrayList<>();

    public List<Planification> getPlanifications() {
        return planifications;
    }

    public void setPlanifications(List<Planification> planifications) {
        this.planifications = planifications;
    }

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

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getMarqueCouverte() {
        return marqueCouverte;
    }

    public void setMarqueCouverte(String marqueCouverte) {
        this.marqueCouverte = marqueCouverte;
    }

    public String getLocalisation() {
        return localisation;
    }

    public void setLocalisation(String localisation) {
        this.localisation = localisation;
    }


    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public List<Long> getMagasinIds() {
        return magasinIds;
    }

    public void setMagasinIds(List<Long> magasinIds) {
        this.magasinIds = magasinIds;
    }

    public superviseur getSuperviseur() {
        return superviseur;
    }

    public void setSuperviseur(superviseur superviseur) {
        this.superviseur = superviseur;
    }

    public List<String> getMarques() {
        return marques;
    }

    public void setMarques(List<String> marques) {
        this.marques = marques;
    }

    public List<String> getEnseignes() {
        return enseignes;
    }

    public void setEnseignes(List<String> enseignes) {
        this.enseignes = enseignes;
    }

    // Getters et Setters pour inviteStatus et dateInvitation
    
    public InviteStatus getInviteStatus() {
        return inviteStatus;
    }

    public void setInviteStatus(InviteStatus inviteStatus) {
        this.inviteStatus = inviteStatus;
    }

    public LocalDate getDateInvitation() {
        return dateInvitation;
    }

    public void setDateInvitation(LocalDate dateInvitation) {
        this.dateInvitation = dateInvitation;
    }
    
    /**
     * Vérifie si le merchandiseur a une invitation en attente
     */
    public boolean hasInvitationPending() {
        return inviteStatus == InviteStatus.EN_ATTENTE;
    }
    
    /**
     * Vérifie si le merchandiseur a accepté l'invitation
     */
    public boolean hasAcceptedInvitation() {
        return inviteStatus == InviteStatus.ACCEPTE;
    }
    
    /**
     * Accepter l'invitation
     */
    public void accepterInvitation() {
        this.inviteStatus = InviteStatus.ACCEPTE;
    }
    
    /**
     * Refuser l'invitation
     */
    public void refuserInvitation() {
        this.inviteStatus = InviteStatus.REFUSE;
    }
    
    /**
     * Envoyer une invitation
     */
    public void envoyerInvitation() {
        this.inviteStatus = InviteStatus.EN_ATTENTE;
        this.dateInvitation = LocalDate.now();
    }

}
