package com.example.Richbondbakend.service;

import com.example.Richbondbakend.entity.Consultant;
import com.example.Richbondbakend.entity.Planification;
import com.example.Richbondbakend.entity.Merchendiseur;
import com.example.Richbondbakend.entity.ResponsableAnimateur;

import java.util.List;
import java.util.Optional;

public interface ConsultantService {
    
    // CRUD Operations
    Consultant saveConsultant(Consultant consultant);
    List<Consultant> getAllConsultants();
    Optional<Consultant> getConsultantById(Long id);
    Consultant updateConsultant(Long id, Consultant consultant);
    void deleteConsultant(Long id);
    
    // Recherche et filtrage
    List<Consultant> searchConsultants(String searchTerm);
    List<Consultant> getConsultantsByRegion(String region);
    List<Consultant> getConsultantsByVille(String ville);
    List<Consultant> getConsultantsByStatus(String status);
    List<Consultant> getConsultantsBySpecialite(String specialite);
    List<Consultant> getConsultantsByNiveauAcces(String niveauAcces);
    
    // Accès en lecture seule - Dashboard (même accès que Admin)
    List<Planification> getAllPlanificationsForConsultant(Long consultantId);
    List<Planification> getPlanificationsByRegionForConsultant(Long consultantId, String region);
    List<Planification> getPlanificationsByDateRangeForConsultant(Long consultantId, String startDate, String endDate);
    List<Planification> getPlanificationsByStatutForConsultant(Long consultantId, String statut);
    List<Planification> getPlanificationsByMerchandiseurForConsultant(Long consultantId, Long merchandiseurId);
    List<Planification> getPlanificationsAujourdhuiForConsultant(Long consultantId);
    
    // Accès aux données des marchandiseurs (lecture seule)
    List<Merchendiseur> getAllMerchandiseursForConsultant(Long consultantId);
    List<Merchendiseur> getMerchandiseursByRegionForConsultant(Long consultantId, String region);
    List<Merchendiseur> getMerchandiseursByStatusForConsultant(Long consultantId, String status);
    Merchendiseur getMerchandiseurByIdForConsultant(Long consultantId, Long merchandiseurId);
    
    // Accès aux responsables/animateurs (lecture seule)
    List<ResponsableAnimateur> getAllResponsableAnimateursForConsultant(Long consultantId);
    List<ResponsableAnimateur> getResponsableAnimateursByRegionForConsultant(Long consultantId, String region);
    ResponsableAnimateur getResponsableAnimateurByIdForConsultant(Long consultantId, Long responsableId);
    
    // Accès aux superviseurs (lecture seule)
    List<com.example.Richbondbakend.entity.superviseur> getAllSuperviseursForConsultant(Long consultantId);
    com.example.Richbondbakend.entity.superviseur getSuperviseurByIdForConsultant(Long consultantId, Long superviseurId);
    
    // Accès aux magasins (lecture seule)
    List<com.example.Richbondbakend.entity.Magasin> getAllMagasinsForConsultant(Long consultantId);
    List<com.example.Richbondbakend.entity.Magasin> getMagasinsByRegionForConsultant(Long consultantId, String region);
    com.example.Richbondbakend.entity.Magasin getMagasinByIdForConsultant(Long consultantId, Long magasinId);
    
    // Accès aux notifications (lecture seule)
    List<com.example.Richbondbakend.entity.Notification> getAllNotificationsForConsultant(Long consultantId);
    List<com.example.Richbondbakend.entity.Notification> getNotificationsByMerchandiseurForConsultant(Long consultantId, Long merchandiseurId);
    Long getUnreadNotificationsCountForConsultant(Long consultantId);
    
    // Statistiques et rapports (lecture seule)
    Object getDashboardStatistics(Long consultantId);
    Object getPlanificationStatistics(Long consultantId);
    Object getMerchandiseurStatistics(Long consultantId);
    Object getRegionalStatistics(Long consultantId);
    
    // Gestion des permissions
    boolean canAccessRegion(Long consultantId, String region);
    boolean canAccessMerchandiseur(Long consultantId, Long merchandiseurId);
    boolean canAccessPlanification(Long consultantId, Long planificationId);
    
    // Validation
    boolean isConsultantActive(Long id);
    boolean isConsultationPeriodValid(Long consultantId);
    
    // Statistiques
    long countConsultants();
    long countConsultantsByRegion(String region);
    long countConsultantsByStatus(String status);
    long countConsultantsBySpecialite(String specialite);
}
