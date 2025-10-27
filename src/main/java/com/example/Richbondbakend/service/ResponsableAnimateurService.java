package com.example.Richbondbakend.service;

import com.example.Richbondbakend.entity.ResponsableAnimateur;
import com.example.Richbondbakend.entity.Planification;

import java.util.List;
import java.util.Optional;

public interface ResponsableAnimateurService {
    
    // CRUD Operations
    ResponsableAnimateur saveResponsableAnimateur(ResponsableAnimateur responsableAnimateur);
    List<ResponsableAnimateur> getAllResponsableAnimateurs();
    Optional<ResponsableAnimateur> getResponsableAnimateurById(Long id);
    ResponsableAnimateur updateResponsableAnimateur(Long id, ResponsableAnimateur responsableAnimateur);
    void deleteResponsableAnimateur(Long id);
    
    // Recherche et filtrage
    List<ResponsableAnimateur> searchResponsableAnimateurs(String searchTerm);
    List<ResponsableAnimateur> getResponsableAnimateursByRegion(String region);
    List<ResponsableAnimateur> getResponsableAnimateursByVille(String ville);
    List<ResponsableAnimateur> getResponsableAnimateursByStatus(String status);
    List<ResponsableAnimateur> getResponsableAnimateursBySuperviseur(Long superviseurId);
    
    // Gestion des planifications (comme un merchandiseur)
    List<Planification> getPlanificationsByResponsableAnimateur(Long responsableId);
    List<Planification> getPlanificationsAujourdhui(Long responsableId);
    List<Planification> getPlanificationsByDate(Long responsableId, String date);
    List<Planification> getPlanificationsByStatut(Long responsableId, String statut);
    
    // Gestion des magasins
    List<Long> getMagasinIdsByResponsableAnimateur(Long responsableId);
    void assignMagasinsToResponsableAnimateur(Long responsableId, List<Long> magasinIds);
    
    // Gestion des marques et enseignes
    List<String> getMarquesByResponsableAnimateur(Long responsableId);
    List<String> getEnseignesByResponsableAnimateur(Long responsableId);
    void assignMarquesToResponsableAnimateur(Long responsableId, List<String> marques);
    void assignEnseignesToResponsableAnimateur(Long responsableId, List<String> enseignes);
    
    // Statistiques
    long countResponsableAnimateurs();
    long countResponsableAnimateursByRegion(String region);
    long countResponsableAnimateursByStatus(String status);
    
    // Validation
    boolean isResponsableAnimateurActive(Long id);
    boolean canAccessRegion(Long responsableId, String region);
    boolean canAccessMagasin(Long responsableId, Long magasinId);
}






