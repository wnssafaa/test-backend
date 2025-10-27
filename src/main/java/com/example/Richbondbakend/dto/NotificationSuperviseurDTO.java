package com.example.Richbondbakend.dto;

import com.example.Richbondbakend.entity.StatutNotification;
import com.example.Richbondbakend.entity.TypeNotification;
import java.time.LocalDateTime;

public class NotificationSuperviseurDTO {
    private Long id;
    private String titre;
    private String message;
    private TypeNotification type;
    private StatutNotification statut;
    private LocalDateTime dateCreation;
    private LocalDateTime dateLecture;
    private Long planificationId;
    private String nomMagasin;
    private String nomMerchandiser;
    private Long merchandiserId;
    private String donneesSupplementaires;
    
    // Constructeurs
    public NotificationSuperviseurDTO() {}
    
    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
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
    
    public Long getPlanificationId() {
        return planificationId;
    }
    
    public void setPlanificationId(Long planificationId) {
        this.planificationId = planificationId;
    }
    
    public String getNomMagasin() {
        return nomMagasin;
    }
    
    public void setNomMagasin(String nomMagasin) {
        this.nomMagasin = nomMagasin;
    }
    
    public String getNomMerchandiser() {
        return nomMerchandiser;
    }
    
    public void setNomMerchandiser(String nomMerchandiser) {
        this.nomMerchandiser = nomMerchandiser;
    }
    
    public Long getMerchandiserId() {
        return merchandiserId;
    }
    
    public void setMerchandiserId(Long merchandiserId) {
        this.merchandiserId = merchandiserId;
    }
    
    public String getDonneesSupplementaires() {
        return donneesSupplementaires;
    }
    
    public void setDonneesSupplementaires(String donneesSupplementaires) {
        this.donneesSupplementaires = donneesSupplementaires;
    }
}
