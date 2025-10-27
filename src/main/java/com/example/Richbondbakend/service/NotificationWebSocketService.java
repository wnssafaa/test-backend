package com.example.Richbondbakend.service;

import com.example.Richbondbakend.dto.NotificationDTO;
import com.example.Richbondbakend.entity.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationWebSocketService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationWebSocketService.class);
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    /**
     * Envoyer une notification en temps réel à un merchandiser spécifique
     */
    public void sendNotificationToMerchandiser(Long merchandiserId, Notification notification) {
        try {
            String destination = "/queue/notifications/" + merchandiserId;
            NotificationDTO dto = convertToDTO(notification);
            
            messagingTemplate.convertAndSend(destination, dto);
            
            logger.info("Notification envoyée en temps réel au merchandiser {} via WebSocket", 
                       merchandiserId);
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de la notification WebSocket", e);
        }
    }
    
    /**
     * Envoyer une notification de nouvelle planification
     */
    public void sendNewPlanificationNotification(Long merchandiserId, String magasinNom, 
                                               String dateVisite, Long planificationId) {
        try {
            String destination = "/queue/notifications/" + merchandiserId;
            
            NotificationDTO dto = new NotificationDTO();
            dto.setTitre("Nouvelle planification assignée");
            dto.setMessage(String.format("Une nouvelle visite a été planifiée pour le magasin '%s' le %s", 
                                       magasinNom, dateVisite));
            dto.setType(com.example.Richbondbakend.entity.TypeNotification.NOUVELLE_PLANIFICATION);
            dto.setPlanificationId(planificationId);
            dto.setNomMagasin(magasinNom);
            
            messagingTemplate.convertAndSend(destination, dto);
            
            logger.info("Notification de nouvelle planification envoyée au merchandiser {}", 
                       merchandiserId);
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de la notification de nouvelle planification", e);
        }
    }
    
    /**
     * Envoyer une notification groupée de plusieurs planifications
     */
    public void sendMultiplePlanificationsNotification(Long merchandiserId, int nombrePlanifications, 
                                                     String magasins, String planificationIds) {
        try {
            String destination = "/queue/notifications/" + merchandiserId;
            
            NotificationDTO dto = new NotificationDTO();
            dto.setTitre("Nouvelles planifications assignées");
            dto.setMessage(String.format("%d nouvelles visites ont été planifiées pour les magasins : %s",
                                       nombrePlanifications, magasins));
            dto.setType(com.example.Richbondbakend.entity.TypeNotification.NOUVELLES_PLANIFICATIONS_GROUPEES);
            dto.setDonneesSupplementaires("{\"planificationIds\":[" + planificationIds + "]}");
            
            messagingTemplate.convertAndSend(destination, dto);
            
            logger.info("Notification groupée de {} planifications envoyée au merchandiser {}", 
                       nombrePlanifications, merchandiserId);
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de la notification groupée", e);
        }
    }
    
    /**
     * Envoyer une notification de mise à jour de statut
     */
    public void sendStatusUpdateNotification(Long merchandiserId, String magasinNom, 
                                           String ancienStatut, String nouveauStatut, Long planificationId) {
        try {
            String destination = "/queue/notifications/" + merchandiserId;
            
            NotificationDTO dto = new NotificationDTO();
            dto.setTitre("Statut de planification mis à jour");
            dto.setMessage(String.format("Le statut de votre visite au magasin '%s' a été modifié de '%s' vers '%s'", 
                                       magasinNom, ancienStatut, nouveauStatut));
            dto.setType(com.example.Richbondbakend.entity.TypeNotification.STATUT_MIS_A_JOUR);
            dto.setPlanificationId(planificationId);
            dto.setNomMagasin(magasinNom);
            
            messagingTemplate.convertAndSend(destination, dto);
            
            logger.info("Notification de mise à jour de statut envoyée au merchandiser {}", 
                       merchandiserId);
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de la notification de mise à jour de statut", e);
        }
    }
    
    /**
     * Envoyer une notification hebdomadaire
     */
    public void sendWeeklyNotification(Long merchandiserId, int totalPlanifications, 
                                     int planificationsPlanifiees, int planificationsTerminees, 
                                     int planificationsEnRetard) {
        try {
            String destination = "/queue/notifications/" + merchandiserId;
            
            NotificationDTO dto = new NotificationDTO();
            dto.setTitre("📅 Planning de la semaine");
            dto.setMessage(String.format("Vous avez %d planification(s) à effectuer cette semaine", 
                                       planificationsPlanifiees));
            dto.setType(com.example.Richbondbakend.entity.TypeNotification.RAPPEL_HEBDOMADAIRE);
            dto.setDonneesSupplementaires(String.format("{\"total\":%d,\"planifiees\":%d,\"terminees\":%d,\"enRetard\":%d}", 
                                                       totalPlanifications, planificationsPlanifiees, 
                                                       planificationsTerminees, planificationsEnRetard));
            
            messagingTemplate.convertAndSend(destination, dto);
            
            logger.info("Notification hebdomadaire envoyée au merchandiser {} via WebSocket", 
                       merchandiserId);
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de la notification hebdomadaire WebSocket", e);
        }
    }

    /**
     * Envoyer une notification de planification en retard
     */
    public void sendOverdueNotification(Long merchandiserId, String magasinNom, 
                                      String dateVisite, Long planificationId) {
        try {
            String destination = "/queue/notifications/" + merchandiserId;
            
            NotificationDTO dto = new NotificationDTO();
            dto.setTitre("Planification en retard");
            dto.setMessage(String.format("Votre visite au magasin '%s' prévue le %s est en retard de plus de 24h", 
                                       magasinNom, dateVisite));
            dto.setType(com.example.Richbondbakend.entity.TypeNotification.PLANIFICATION_EN_RETARD);
            dto.setPlanificationId(planificationId);
            dto.setNomMagasin(magasinNom);
            
            messagingTemplate.convertAndSend(destination, dto);
            
            logger.info("Notification de planification en retard envoyée au merchandiser {}", 
                       merchandiserId);
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de la notification de planification en retard", e);
        }
    }
    
    /**
     * Envoyer une notification de rappel
     */
    public void sendReminderNotification(Long merchandiserId, String magasinNom, 
                                       String dateVisite, Long planificationId) {
        try {
            String destination = "/queue/notifications/" + merchandiserId;
            
            NotificationDTO dto = new NotificationDTO();
            dto.setTitre("Rappel de visite");
            dto.setMessage(String.format("N'oubliez pas votre visite au magasin '%s' prévue le %s", 
                                       magasinNom, dateVisite));
            dto.setType(com.example.Richbondbakend.entity.TypeNotification.RAPPEL_VISITE);
            dto.setPlanificationId(planificationId);
            dto.setNomMagasin(magasinNom);
            
            messagingTemplate.convertAndSend(destination, dto);
            
            logger.info("Notification de rappel envoyée au merchandiser {}", 
                       merchandiserId);
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de la notification de rappel", e);
        }
    }
    
    /**
     * Envoyer une notification en temps réel à un superviseur spécifique
     */
    public void sendNotificationToSuperviseur(Long superviseurId, com.example.Richbondbakend.entity.NotificationSuperviseur notification) {
        try {
            String destination = "/queue/notifications/superviseur/" + superviseurId;
            com.example.Richbondbakend.dto.NotificationSuperviseurDTO dto = convertSuperviseurNotificationToDTO(notification);
            
            messagingTemplate.convertAndSend(destination, dto);
            
            logger.info("Notification envoyée en temps réel au superviseur {} via WebSocket", 
                       superviseurId);
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de la notification WebSocket au superviseur", e);
        }
    }
    
    /**
     * Envoyer une notification de nouvelle planification au superviseur
     */
    public void sendNewPlanificationNotificationToSuperviseur(Long superviseurId, String merchandiserNom, 
                                                             String magasinNom, String dateVisite, Long planificationId) {
        try {
            String destination = "/queue/notifications/superviseur/" + superviseurId;
            
            com.example.Richbondbakend.dto.NotificationSuperviseurDTO dto = new com.example.Richbondbakend.dto.NotificationSuperviseurDTO();
            dto.setTitre("Nouvelle planification assignée");
            dto.setMessage(String.format("Une nouvelle visite a été planifiée pour %s au magasin '%s' le %s", 
                                       merchandiserNom, magasinNom, dateVisite));
            dto.setType(com.example.Richbondbakend.entity.TypeNotification.NOUVELLE_PLANIFICATION_MERCHANDISER);
            dto.setPlanificationId(planificationId);
            dto.setNomMagasin(magasinNom);
            dto.setNomMerchandiser(merchandiserNom);
            
            messagingTemplate.convertAndSend(destination, dto);
            
            logger.info("Notification de nouvelle planification envoyée au superviseur {}", 
                       superviseurId);
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de la notification de nouvelle planification au superviseur", e);
        }
    }
    
    /**
     * Envoyer une notification de planification terminée au superviseur
     */
    public void sendPlanificationCompletedNotificationToSuperviseur(Long superviseurId, String merchandiserNom, 
                                                                   String magasinNom, String dateVisite, Long planificationId) {
        try {
            String destination = "/queue/notifications/superviseur/" + superviseurId;
            
            com.example.Richbondbakend.dto.NotificationSuperviseurDTO dto = new com.example.Richbondbakend.dto.NotificationSuperviseurDTO();
            dto.setTitre("Planification terminée");
            dto.setMessage(String.format("%s a terminé sa visite au magasin '%s' prévue le %s", 
                                       merchandiserNom, magasinNom, dateVisite));
            dto.setType(com.example.Richbondbakend.entity.TypeNotification.PLANIFICATION_TERMINEE_MERCHANDISER);
            dto.setPlanificationId(planificationId);
            dto.setNomMagasin(magasinNom);
            dto.setNomMerchandiser(merchandiserNom);
            
            messagingTemplate.convertAndSend(destination, dto);
            
            logger.info("Notification de planification terminée envoyée au superviseur {}", 
                       superviseurId);
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de la notification de planification terminée au superviseur", e);
        }
    }
    
    /**
     * Envoyer une notification de planification en retard au superviseur
     */
    public void sendOverduePlanificationNotificationToSuperviseur(Long superviseurId, String merchandiserNom, 
                                                                 String magasinNom, String dateVisite, Long planificationId) {
        try {
            String destination = "/queue/notifications/superviseur/" + superviseurId;
            
            com.example.Richbondbakend.dto.NotificationSuperviseurDTO dto = new com.example.Richbondbakend.dto.NotificationSuperviseurDTO();
            dto.setTitre("Planification en retard");
            dto.setMessage(String.format("La visite de %s au magasin '%s' prévue le %s est en retard de plus de 24h", 
                                       merchandiserNom, magasinNom, dateVisite));
            dto.setType(com.example.Richbondbakend.entity.TypeNotification.PLANIFICATION_EN_RETARD_MERCHANDISER);
            dto.setPlanificationId(planificationId);
            dto.setNomMagasin(magasinNom);
            dto.setNomMerchandiser(merchandiserNom);
            
            messagingTemplate.convertAndSend(destination, dto);
            
            logger.info("Notification de planification en retard envoyée au superviseur {}", 
                       superviseurId);
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de la notification de planification en retard au superviseur", e);
        }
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
    
    /**
     * Convertir une entité NotificationSuperviseur en DTO
     */
    private com.example.Richbondbakend.dto.NotificationSuperviseurDTO convertSuperviseurNotificationToDTO(
            com.example.Richbondbakend.entity.NotificationSuperviseur notification) {
        com.example.Richbondbakend.dto.NotificationSuperviseurDTO dto = new com.example.Richbondbakend.dto.NotificationSuperviseurDTO();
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
        
        if (notification.getMerchandiser() != null) {
            dto.setMerchandiserId(notification.getMerchandiser().getId());
            dto.setNomMerchandiser(notification.getMerchandiser().getNom() + " " + notification.getMerchandiser().getPrenom());
        }
        
        return dto;
    }
}
