package com.example.Richbondbakend.entity;

public enum TypeNotification {
    NOUVELLE_PLANIFICATION("Nouvelle planification assignée"),
    NOUVELLES_PLANIFICATIONS_GROUPEES("Nouvelles planifications assignées"),
    STATUT_MIS_A_JOUR("Statut de planification mis à jour"),
    PLANIFICATION_ANNULEE("Planification annulée"),
    RAPPEL_VISITE("Rappel de visite"),
    PLANIFICATION_EN_RETARD("Planification en retard"),
    VALIDATION_REQUISE("Validation requise"),
    REPROGRAMMATION("Planification reprogrammée"),
    RAPPEL_HEBDOMADAIRE("Rappel hebdomadaire des planifications"),
    // Notifications pour superviseurs
    NOUVELLE_PLANIFICATION_MERCHANDISER("Nouvelle planification assignée à un merchandiser"),
    PLANIFICATION_TERMINEE_MERCHANDISER("Planification terminée par un merchandiser"),
    PLANIFICATION_EN_RETARD_MERCHANDISER("Planification en retard d'un merchandiser");
    
    private final String description;
    
    TypeNotification(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
