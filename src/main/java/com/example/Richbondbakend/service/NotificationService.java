package com.example.Richbondbakend.service;

import com.example.Richbondbakend.dto.NotificationDTO;
import com.example.Richbondbakend.entity.*;
import com.example.Richbondbakend.repository.MerchendiseurRepository;
import com.example.Richbondbakend.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class NotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private MerchendiseurRepository merchandiserRepository;
    
    @Autowired(required = false)
    private NotificationWebSocketService webSocketService;
    
    @Autowired
    private NotificationSuperviseurService notificationSuperviseurService;
    
    /**
     * Créer une nouvelle notification
     */
    public Notification createNotification(Long merchandiserId, String titre, String message, 
                                        TypeNotification type, Long planificationId) {
        try {
            Merchendiseur merchandiser = merchandiserRepository.findById(merchandiserId)
                    .orElseThrow(() -> new RuntimeException("Merchandiser non trouvé"));
            
            Notification notification = new Notification(merchandiser, titre, message, type);
            
            if (planificationId != null) {
                Planification planification = new Planification();
                planification.setId(planificationId);
                notification.setPlanification(planification);
            }
            
            Notification saved = notificationRepository.save(notification);
            logger.info("Notification créée pour le merchandiser {}: {}", 
                       merchandiser.getUsername(), titre);
            
            // Envoyer la notification en temps réel via WebSocket
            if (webSocketService != null) {
                webSocketService.sendNotificationToMerchandiser(merchandiserId, saved);
            }
            
            return saved;
        } catch (Exception e) {
            logger.error("Erreur lors de la création de la notification", e);
            throw e;
        }
    }
    
    /**
     * Notifier l'assignation d'une nouvelle planification
     */
    public void notifyNewPlanification(Planification planification) {
        String titre = "Nouvelle planification assignée";
        String message = String.format("Une nouvelle visite a été planifiée pour le magasin '%s' le %s",
                planification.getMagasin().getNom(),
                planification.getDateVisite().toString());
        
        createNotification(
                planification.getMerchandiser().getId(),
                titre,
                message,
                TypeNotification.NOUVELLE_PLANIFICATION,
                planification.getId()
        );
        
        // Notifier aussi le superviseur
        notificationSuperviseurService.notifyNewPlanificationToSuperviseur(planification);
    }
    
    /**
     * Notifier l'assignation de plusieurs planifications groupées
     */
    public void notifyMultiplePlanifications(List<Planification> planifications) {
        if (planifications == null || planifications.isEmpty()) {
            return;
        }
        
        Long merchandiserId = planifications.get(0).getMerchandiser().getId();
        int nombrePlanifications = planifications.size();
        
        String titre = "Nouvelles planifications assignées";
        String message;
        
        if (nombrePlanifications == 1) {
            Planification planification = planifications.get(0);
            message = String.format("Une nouvelle visite a été planifiée pour le magasin '%s' le %s",
                    planification.getMagasin().getNom(),
                    planification.getDateVisite().toString());
        } else {
            // Grouper les informations des planifications
            String magasins = planifications.stream()
                    .map(p -> p.getMagasin().getNom())
                    .distinct()
                    .limit(3)
                    .collect(Collectors.joining(", "));
            
            if (planifications.size() > 3) {
                magasins += " et " + (planifications.size() - 3) + " autres";
            }
            
            message = String.format("%d nouvelles visites ont été planifiées pour les magasins : %s",
                    nombrePlanifications, magasins);
        }
        
        // Créer une seule notification groupée
        Notification notification = createNotification(
                merchandiserId,
                titre,
                message,
                TypeNotification.NOUVELLES_PLANIFICATIONS_GROUPEES,
                null // Pas de planification spécifique pour les notifications groupées
        );
        
        // Ajouter les IDs des planifications dans les données supplémentaires
        String planificationIds = planifications.stream()
                .map(p -> p.getId().toString())
                .collect(Collectors.joining(","));
        
        notification.setDonneesSupplementaires("{\"planificationIds\":[" + planificationIds + "]}");
        notificationRepository.save(notification);
        
        // Envoyer la notification groupée via WebSocket
        if (webSocketService != null) {
            String magasins = planifications.stream()
                    .map(p -> p.getMagasin().getNom())
                    .distinct()
                    .limit(3)
                    .collect(Collectors.joining(", "));
            
            if (planifications.size() > 3) {
                magasins += " et " + (planifications.size() - 3) + " autres";
            }
            
            webSocketService.sendMultiplePlanificationsNotification(
                    merchandiserId, 
                    nombrePlanifications, 
                    magasins, 
                    planificationIds
            );
        }
        
        // Notifier aussi le superviseur pour chaque planification
        for (Planification planification : planifications) {
            notificationSuperviseurService.notifyNewPlanificationToSuperviseur(planification);
        }
        
        logger.info("Notification groupée créée pour {} planifications du merchandiser {}", 
                   nombrePlanifications, merchandiserId);
    }
    
    /**
     * Notifier la mise à jour du statut d'une planification
     */
    public void notifyStatusUpdate(Planification planification, StatutVisite ancienStatut) {
        String titre = "Statut de planification mis à jour";
        String message = String.format("Le statut de votre visite au magasin '%s' a été modifié de '%s' vers '%s'",
                planification.getMagasin().getNom(),
                ancienStatut.toString(),
                planification.getStatut().toString());
        
        createNotification(
                planification.getMerchandiser().getId(),
                titre,
                message,
                TypeNotification.STATUT_MIS_A_JOUR,
                planification.getId()
        );
        
        // Si la planification est terminée, notifier le superviseur
        if (planification.getStatut() == StatutVisite.EFFECTUEE) {
            notificationSuperviseurService.notifyPlanificationCompletedToSuperviseur(planification);
        }
    }
    
    /**
     * Notifier qu'une planification est en retard
     */
    public void notifyOverduePlanification(Planification planification) {
        String titre = "Planification en retard";
        String message = String.format("Votre visite au magasin '%s' prévue le %s est en retard de plus de 24h",
                planification.getMagasin().getNom(),
                planification.getDateVisite().toString());
        
        createNotification(
                planification.getMerchandiser().getId(),
                titre,
                message,
                TypeNotification.PLANIFICATION_EN_RETARD,
                planification.getId()
        );
        
        // Notifier aussi le superviseur
        notificationSuperviseurService.notifyOverduePlanificationToSuperviseur(planification);
    }
    
    /**
     * Notifier qu'une planification va bientôt être en retard
     */
    public void notifySoonToBeOverdue(Planification planification) {
        String titre = "Rappel de visite";
        String message = String.format("N'oubliez pas votre visite au magasin '%s' prévue le %s",
                planification.getMagasin().getNom(),
                planification.getDateVisite().toString());
        
        createNotification(
                planification.getMerchandiser().getId(),
                titre,
                message,
                TypeNotification.RAPPEL_VISITE,
                planification.getId()
        );
    }
    
    /**
     * Récupérer les notifications d'un merchandiser
     */
    public List<NotificationDTO> getNotificationsByMerchandiser(Long merchandiserId) {
        Merchendiseur merchandiser = merchandiserRepository.findById(merchandiserId)
                .orElseThrow(() -> new RuntimeException("Merchandiser non trouvé"));
        
        List<Notification> notifications = notificationRepository
                .findByMerchandiserOrderByDateCreationDesc(merchandiser);
        
        return notifications.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Récupérer les notifications non lues d'un merchandiser
     */
    public List<NotificationDTO> getUnreadNotifications(Long merchandiserId) {
        Merchendiseur merchandiser = merchandiserRepository.findById(merchandiserId)
                .orElseThrow(() -> new RuntimeException("Merchandiser non trouvé"));
        
        List<Notification> notifications = notificationRepository
                .findByMerchandiserAndStatutOrderByDateCreationDesc(merchandiser, StatutNotification.NON_LU);
        
        return notifications.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Marquer une notification comme lue
     */
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification non trouvée"));
        
        notification.setStatut(StatutNotification.LU);
        notification.setDateLecture(LocalDateTime.now());
        notificationRepository.save(notification);
        
        logger.info("Notification {} marquée comme lue", notificationId);
    }
    
    /**
     * Marquer toutes les notifications d'un merchandiser comme lues
     */
    public void markAllAsRead(Long merchandiserId) {
        Merchendiseur merchandiser = merchandiserRepository.findById(merchandiserId)
                .orElseThrow(() -> new RuntimeException("Merchandiser non trouvé"));
        
        List<Notification> notifications = notificationRepository
                .findByMerchandiserAndStatutOrderByDateCreationDesc(merchandiser, StatutNotification.NON_LU);
        
        LocalDateTime now = LocalDateTime.now();
        notifications.forEach(notification -> {
            notification.setStatut(StatutNotification.LU);
            notification.setDateLecture(now);
        });
        
        notificationRepository.saveAll(notifications);
        logger.info("Toutes les notifications du merchandiser {} marquées comme lues", 
                   merchandiser.getUsername());
    }
    
    /**
     * Compter les notifications non lues d'un merchandiser
     */
    public long countUnreadNotifications(Long merchandiserId) {
        Merchendiseur merchandiser = merchandiserRepository.findById(merchandiserId)
                .orElseThrow(() -> new RuntimeException("Merchandiser non trouvé"));
        
        return notificationRepository.countByMerchandiserAndStatut(merchandiser, StatutNotification.NON_LU);
    }
    
    /**
     * Supprimer les anciennes notifications (plus de 30 jours)
     */
    public void cleanupOldNotifications() {
        LocalDateTime dateLimite = LocalDateTime.now().minusDays(30);
        notificationRepository.deleteOldNotifications(dateLimite);
        logger.info("Nettoyage des notifications anciennes effectué");
    }
    
    /**
     * Convertir une entité Notification en DTO
     */
    private NotificationDTO convertToDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId());
        dto.setTitre(notification.getTitre());
        dto.setMessage(notification.getMessage());
        dto.setType(notification.getType());
        dto.setStatut(notification.getStatut());
        dto.setDateCreation(notification.getDateCreation());
        dto.setDateLecture(notification.getDateLecture());
        dto.setDonneesSupplementaires(notification.getDonneesSupplementaires());
        
        if (notification.getPlanification() != null) {
            dto.setPlanificationId(notification.getPlanification().getId());
        }
        
        if (notification.getPlanification() != null && 
            notification.getPlanification().getMagasin() != null) {
            dto.setNomMagasin(notification.getPlanification().getMagasin().getNom());
        }
        
        return dto;
    }
}
