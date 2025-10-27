package com.example.Richbondbakend.repository;

import com.example.Richbondbakend.entity.Merchendiseur;
import com.example.Richbondbakend.entity.Notification;
import com.example.Richbondbakend.entity.StatutNotification;
import com.example.Richbondbakend.entity.TypeNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    // Récupérer les notifications d'un merchandiser
    List<Notification> findByMerchandiserOrderByDateCreationDesc(Merchendiseur merchandiser);
    
    // Récupérer les notifications non lues d'un merchandiser
    List<Notification> findByMerchandiserAndStatutOrderByDateCreationDesc(
            Merchendiseur merchandiser, StatutNotification statut);
    
    // Compter les notifications non lues d'un merchandiser
    long countByMerchandiserAndStatut(Merchendiseur merchandiser, StatutNotification statut);
    
    // Récupérer les notifications par type
    List<Notification> findByMerchandiserAndTypeOrderByDateCreationDesc(
            Merchendiseur merchandiser, TypeNotification type);
    
    // Récupérer les notifications récentes (dernières 24h)
    @Query("SELECT n FROM Notification n WHERE n.merchandiser = :merchandiser " +
           "AND n.dateCreation >= :dateDebut ORDER BY n.dateCreation DESC")
    List<Notification> findRecentNotifications(
            @Param("merchandiser") Merchendiseur merchandiser,
            @Param("dateDebut") LocalDateTime dateDebut);
    
    // Supprimer les notifications anciennes (plus de 30 jours)
    @Query("DELETE FROM Notification n WHERE n.dateCreation < :dateLimite")
    void deleteOldNotifications(@Param("dateLimite") LocalDateTime dateLimite);
    
    // Récupérer les notifications d'une planification spécifique
    List<Notification> findByPlanificationIdOrderByDateCreationDesc(Long planificationId);

    List<Notification> findByMerchandiserId(Long merchandiseurId);

  Long countByStatut(StatutNotification statutNotification);
}
