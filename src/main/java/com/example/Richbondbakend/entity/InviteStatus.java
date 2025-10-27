package com.example.Richbondbakend.entity;

/**
 * Enum pour gérer le statut d'invitation des merchandiseurs
 */
public enum InviteStatus {
    /**
     * EN_ATTENTE : Le merchandiseur a été invité et attend une action
     */
    EN_ATTENTE("En attente d'acceptation"),
    
    /**
     * ACCEPTE : Le merchandiseur a accepté l'invitation
     */
    ACCEPTE("Invitation acceptée"),
    
    /**
     * REFUSE : Le merchandiseur a refusé l'invitation
     */
    REFUSE("Invitation refusée"),
    
    /**
     * EXPIRE : L'invitation a expiré
     */
    EXPIRE("Invitation expirée");
    
    private final String description;
    
    InviteStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
