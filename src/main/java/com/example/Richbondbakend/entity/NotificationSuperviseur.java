package com.example.Richbondbakend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications_superviseur")
public class NotificationSuperviseur {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "superviseur_id", nullable = false)
    @JsonIgnoreProperties("notifications")
    private superviseur superviseur;
    
    @ManyToOne
    @JoinColumn(name = "merchandiser_id", nullable = false)
    @JsonIgnoreProperties("notifications")
    private Merchendiseur merchandiser;
    
    @Column(nullable = false)
    private String titre;
    
    @Column(columnDefinition = "TEXT")
    private String message;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeNotification type;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutNotification statut = StatutNotification.NON_LU;
    
    @Column(name = "date_creation")
    private LocalDateTime dateCreation = LocalDateTime.now();
    
    @Column(name = "date_lecture")
    private LocalDateTime dateLecture;
    
    // Référence à la planification concernée (optionnel)
    @ManyToOne
    @JoinColumn(name = "planification_id")
    @JsonIgnoreProperties("notifications")
    private Planification planification;
    
    // Données supplémentaires (JSON)
    @Column(columnDefinition = "TEXT")
    private String donneesSupplementaires;
    
    // Constructeurs
    public NotificationSuperviseur() {}
    
    public NotificationSuperviseur(superviseur superviseur, Merchendiseur merchandiser, 
                                 String titre, String message, TypeNotification type) {
        this.superviseur = superviseur;
        this.merchandiser = merchandiser;
        this.titre = titre;
        this.message = message;
        this.type = type;
    }
    
    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public superviseur getSuperviseur() {
        return superviseur;
    }
    
    public void setSuperviseur(superviseur superviseur) {
        this.superviseur = superviseur;
    }
    
    public Merchendiseur getMerchandiser() {
        return merchandiser;
    }
    
    public void setMerchandiser(Merchendiseur merchandiser) {
        this.merchandiser = merchandiser;
    }
    
    public String getTitre() {
        return titre;
    }
    
    public void setTitre(String titre) {
        this.titre = titre;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public TypeNotification getType() {
        return type;
    }
    
    public void setType(TypeNotification type) {
        this.type = type;
    }
    
    public StatutNotification getStatut() {
        return statut;
    }
    
    public void setStatut(StatutNotification statut) {
        this.statut = statut;
    }
    
    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
    
    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
    
    public LocalDateTime getDateLecture() {
        return dateLecture;
    }
    
    public void setDateLecture(LocalDateTime dateLecture) {
        this.dateLecture = dateLecture;
    }
    
    public Planification getPlanification() {
        return planification;
    }
    
    public void setPlanification(Planification planification) {
        this.planification = planification;
    }
    
    public String getDonneesSupplementaires() {
        return donneesSupplementaires;
    }
    
    public void setDonneesSupplementaires(String donneesSupplementaires) {
        this.donneesSupplementaires = donneesSupplementaires;
    }
}
