package com.example.Richbondbakend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@DiscriminatorValue("RESPONSABLE_ANIMATEUR")
public class ResponsableAnimateur extends user {

    private String nom;
    private String prenom;
    private String region;
    private String ville;
    private String marqueCouverte;
    private String localisation;
    private String type;
    private String telephone;

    @ElementCollection
    @CollectionTable(name = "responsable_magasin_ids", joinColumns = @JoinColumn(name = "responsable_id"))
    @Column(name = "magasin_id")
    private List<Long> magasinIds;

    @ManyToOne
    @JoinColumn(name = "superviseur_id")
    private superviseur superviseur;

    @Column(name = "responsable_date_debut_integration")
    private LocalDateTime dateDebutIntegration;
    
    @Column(name = "responsable_date_sortie")
    private LocalDateTime dateSortie;
    
    @Column(name = "responsable_invite_status")
    private String inviteStatus;
    
    @Column(name = "responsable_date_invitation")
    private LocalDateTime dateInvitation;

    @ElementCollection
    @CollectionTable(name = "responsable_marques", joinColumns = @JoinColumn(name = "responsable_id"))
    @Column(name = "marque")
    private List<String> marques;

    @ElementCollection
    @CollectionTable(name = "responsable_enseignes", joinColumns = @JoinColumn(name = "responsable_id"))
    @Column(name = "enseigne")
    private List<String> enseignes;

    @OneToMany(mappedBy = "merchandiser", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Planification> planifications;

    // Constructeurs
    public ResponsableAnimateur() {
        super();
        this.setRole(Role.RESPONSABLE_ANIMATEUR);
    }

    public ResponsableAnimateur(String username, String email, String password) {
        super();
        this.setUsername(username);
        this.setEmail(email);
        this.setPassword(password);
        this.setRole(Role.RESPONSABLE_ANIMATEUR);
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

    public String getMarqueCouverte() { return marqueCouverte; }
    public void setMarqueCouverte(String marqueCouverte) { this.marqueCouverte = marqueCouverte; }

    public String getLocalisation() { return localisation; }
    public void setLocalisation(String localisation) { this.localisation = localisation; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public List<Long> getMagasinIds() { return magasinIds; }
    public void setMagasinIds(List<Long> magasinIds) { this.magasinIds = magasinIds; }

    public superviseur getSuperviseur() { return superviseur; }
    public void setSuperviseur(superviseur superviseur) { this.superviseur = superviseur; }

    public LocalDateTime getDateDebutIntegration() { return dateDebutIntegration; }
    public void setDateDebutIntegration(LocalDateTime dateDebutIntegration) { this.dateDebutIntegration = dateDebutIntegration; }

    public LocalDateTime getDateSortie() { return dateSortie; }
    public void setDateSortie(LocalDateTime dateSortie) { this.dateSortie = dateSortie; }

    public String getInviteStatus() { return inviteStatus; }
    public void setInviteStatus(String inviteStatus) { this.inviteStatus = inviteStatus; }

    public LocalDateTime getDateInvitation() { return dateInvitation; }
    public void setDateInvitation(LocalDateTime dateInvitation) { this.dateInvitation = dateInvitation; }

    public List<String> getMarques() { return marques; }
    public void setMarques(List<String> marques) { this.marques = marques; }

    public List<String> getEnseignes() { return enseignes; }
    public void setEnseignes(List<String> enseignes) { this.enseignes = enseignes; }

    public List<Planification> getPlanifications() { return planifications; }
    public void setPlanifications(List<Planification> planifications) { this.planifications = planifications; }

    @Override
    public String toString() {
        return "ResponsableAnimateur{" +
                "id=" + getId() +
                ", username='" + getUsername() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", region='" + region + '\'' +
                ", ville='" + ville + '\'' +
                ", role=" + getRole() +
                '}';
    }
}
