package com.example.Richbondbakend.repository;

import com.example.Richbondbakend.entity.NotificationSuperviseur;
import com.example.Richbondbakend.entity.StatutNotification;
import com.example.Richbondbakend.entity.TypeNotification;
import com.example.Richbondbakend.entity.superviseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationSuperviseurRepository extends JpaRepository<NotificationSuperviseur, Long> {
    
    // Récupérer les notifications d'un superviseur
    List<NotificationSuperviseur> findBySuperviseurOrderByDateCreationDesc(superviseur superviseur);
    
    // Récupérer les notifications non lues d'un superviseur
    List<NotificationSuperviseur> findBySuperviseurAndStatutOrderByDateCreationDesc(
            superviseur superviseur, StatutNotification statut);
    
    // Compter les notifications non lues d'un superviseur
    long countBySuperviseurAndStatut(superviseur superviseur, StatutNotification statut);
    
    // Récupérer les notifications par type
    List<NotificationSuperviseur> findBySuperviseurAndTypeOrderByDateCreationDesc(
            superviseur superviseur, TypeNotification type);
    
    // Récupérer les notifications récentes (dernières 24h)
    @Query("SELECT n FROM NotificationSuperviseur n WHERE n.superviseur = :superviseur " +
           "AND n.dateCreation >= :dateDebut ORDER BY n.dateCreation DESC")
    List<NotificationSuperviseur> findRecentNotifications(
            @Param("superviseur") superviseur superviseur,
            @Param("dateDebut") LocalDateTime dateDebut);
    
    // Supprimer les notifications anciennes (plus de 30 jours)
    @Query("DELETE FROM NotificationSuperviseur n WHERE n.dateCreation < :dateLimite")
    void deleteOldNotifications(@Param("dateLimite") LocalDateTime dateLimite);
    
    // Récupérer les notifications d'un superviseur pour un merchandiser spécifique
    List<NotificationSuperviseur> findBySuperviseurAndMerchandiserOrderByDateCreationDesc(
            superviseur superviseur, com.example.Richbondbakend.entity.Merchendiseur merchandiser);
}
