package com.example.Richbondbakend.service;

import com.example.Richbondbakend.dto.NotificationSuperviseurDTO;
import com.example.Richbondbakend.entity.*;
import com.example.Richbondbakend.repository.MerchendiseurRepository;
import com.example.Richbondbakend.repository.NotificationSuperviseurRepository;
import com.example.Richbondbakend.repository.SuperviseurRepository;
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
public class NotificationSuperviseurService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationSuperviseurService.class);
    
    @Autowired
    private NotificationSuperviseurRepository notificationSuperviseurRepository;
    
    @Autowired
    private SuperviseurRepository superviseurRepository;
    
    @Autowired
    private MerchendiseurRepository merchandiserRepository;
    
    @Autowired(required = false)
    private NotificationWebSocketService webSocketService;
    
    /**
     * Créer une nouvelle notification pour un superviseur
     */
    public NotificationSuperviseur createNotificationSuperviseur(Long superviseurId, Long merchandiserId, 
                                                               String titre, String message, 
                                                               TypeNotification type, Long planificationId) {
        try {
            superviseur superviseur = superviseurRepository.findById(superviseurId)
                    .orElseThrow(() -> new RuntimeException("Superviseur non trouvé"));
            
            Merchendiseur merchandiser = merchandiserRepository.findById(merchandiserId)
                    .orElseThrow(() -> new RuntimeException("Merchandiser non trouvé"));
            
            NotificationSuperviseur notification = new NotificationSuperviseur(superviseur, merchandiser, titre, message, type);
            
            if (planificationId != null) {
                Planification planification = new Planification();
                planification.setId(planificationId);
                notification.setPlanification(planification);
            }
            
            NotificationSuperviseur saved = notificationSuperviseurRepository.save(notification);
            logger.info("Notification créée pour le superviseur {}: {}", 
                       superviseur.getUsername(), titre);
            
            // Envoyer la notification en temps réel via WebSocket
            if (webSocketService != null) {
                webSocketService.sendNotificationToSuperviseur(superviseurId, saved);
            }
            
            return saved;
        } catch (Exception e) {
            logger.error("Erreur lors de la création de la notification superviseur", e);
            throw e;
        }
    }
    
    /**
     * Notifier l'assignation d'une nouvelle planification au superviseur
     */
    public void notifyNewPlanificationToSuperviseur(Planification planification) {
        if (planification.getMerchandiser().getSuperviseur() == null) {
            logger.warn("Le merchandiser {} n'a pas de superviseur assigné", 
                       planification.getMerchandiser().getUsername());
            return;
        }
        
        Long superviseurId = planification.getMerchandiser().getSuperviseur().getId();
        Long merchandiserId = planification.getMerchandiser().getId();
        
        String titre = "Nouvelle planification assignée";
        String message = String.format("Une nouvelle visite a été planifiée pour %s %s au magasin '%s' le %s",
                planification.getMerchandiser().getNom(),
                planification.getMerchandiser().getPrenom(),
                planification.getMagasin().getNom(),
                planification.getDateVisite().toString());
        
        createNotificationSuperviseur(superviseurId, merchandiserId, titre, message, 
                                    TypeNotification.NOUVELLE_PLANIFICATION_MERCHANDISER, 
                                    planification.getId());
        
        // Envoyer aussi une notification WebSocket
        if (webSocketService != null) {
            String merchandiserNom = planification.getMerchandiser().getNom() + " " + 
                                   planification.getMerchandiser().getPrenom();
            webSocketService.sendNewPlanificationNotificationToSuperviseur(
                superviseurId, 
                merchandiserNom,
                planification.getMagasin().getNom(),
                planification.getDateVisite().toString(),
                planification.getId()
            );
        }
    }
    
    /**
     * Notifier la finalisation d'une planification au superviseur
     */
    public void notifyPlanificationCompletedToSuperviseur(Planification planification) {
        if (planification.getMerchandiser().getSuperviseur() == null) {
            logger.warn("Le merchandiser {} n'a pas de superviseur assigné", 
                       planification.getMerchandiser().getUsername());
            return;
        }
        
        Long superviseurId = planification.getMerchandiser().getSuperviseur().getId();
        Long merchandiserId = planification.getMerchandiser().getId();
        
        String titre = "Planification terminée";
        String message = String.format("%s %s a terminé sa visite au magasin '%s' prévue le %s",
                planification.getMerchandiser().getNom(),
                planification.getMerchandiser().getPrenom(),
                planification.getMagasin().getNom(),
                planification.getDateVisite().toString());
        
        createNotificationSuperviseur(superviseurId, merchandiserId, titre, message, 
                                    TypeNotification.PLANIFICATION_TERMINEE_MERCHANDISER, 
                                    planification.getId());
        
        // Envoyer aussi une notification WebSocket
        if (webSocketService != null) {
            String merchandiserNom = planification.getMerchandiser().getNom() + " " + 
                                   planification.getMerchandiser().getPrenom();
            webSocketService.sendPlanificationCompletedNotificationToSuperviseur(
                superviseurId, 
                merchandiserNom,
                planification.getMagasin().getNom(),
                planification.getDateVisite().toString(),
                planification.getId()
            );
        }
    }
    
    /**
     * Notifier qu'une planification est en retard au superviseur
     */
    public void notifyOverduePlanificationToSuperviseur(Planification planification) {
        if (planification.getMerchandiser().getSuperviseur() == null) {
            logger.warn("Le merchandiser {} n'a pas de superviseur assigné", 
                       planification.getMerchandiser().getUsername());
            return;
        }
        
        Long superviseurId = planification.getMerchandiser().getSuperviseur().getId();
        Long merchandiserId = planification.getMerchandiser().getId();
        
        String titre = "Planification en retard";
        String message = String.format("La visite de %s %s au magasin '%s' prévue le %s est en retard de plus de 24h",
                planification.getMerchandiser().getNom(),
                planification.getMerchandiser().getPrenom(),
                planification.getMagasin().getNom(),
                planification.getDateVisite().toString());
        
        createNotificationSuperviseur(superviseurId, merchandiserId, titre, message, 
                                    TypeNotification.PLANIFICATION_EN_RETARD_MERCHANDISER, 
                                    planification.getId());
        
        // Envoyer aussi une notification WebSocket
        if (webSocketService != null) {
            String merchandiserNom = planification.getMerchandiser().getNom() + " " + 
                                   planification.getMerchandiser().getPrenom();
            webSocketService.sendOverduePlanificationNotificationToSuperviseur(
                superviseurId, 
                merchandiserNom,
                planification.getMagasin().getNom(),
                planification.getDateVisite().toString(),
                planification.getId()
            );
        }
    }
    
    /**
     * Récupérer les notifications d'un superviseur
     */
    public List<NotificationSuperviseurDTO> getNotificationsBySuperviseur(Long superviseurId) {
        superviseur superviseur = superviseurRepository.findById(superviseurId)
                .orElseThrow(() -> new RuntimeException("Superviseur non trouvé"));
        
        List<NotificationSuperviseur> notifications = notificationSuperviseurRepository
                .findBySuperviseurOrderByDateCreationDesc(superviseur);
        
        return notifications.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Récupérer les notifications non lues d'un superviseur
     */
    public List<NotificationSuperviseurDTO> getUnreadNotificationsBySuperviseur(Long superviseurId) {
        superviseur superviseur = superviseurRepository.findById(superviseurId)
                .orElseThrow(() -> new RuntimeException("Superviseur non trouvé"));
        
        List<NotificationSuperviseur> notifications = notificationSuperviseurRepository
                .findBySuperviseurAndStatutOrderByDateCreationDesc(superviseur, StatutNotification.NON_LU);
        
        return notifications.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Marquer une notification comme lue
     */
    public void markAsRead(Long notificationId) {
        NotificationSuperviseur notification = notificationSuperviseurRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification non trouvée"));
        
        notification.setStatut(StatutNotification.LU);
        notification.setDateLecture(LocalDateTime.now());
        notificationSuperviseurRepository.save(notification);
        
        logger.info("Notification superviseur {} marquée comme lue", notificationId);
    }
    
    /**
     * Marquer toutes les notifications d'un superviseur comme lues
     */
    public void markAllAsRead(Long superviseurId) {
        superviseur superviseur = superviseurRepository.findById(superviseurId)
                .orElseThrow(() -> new RuntimeException("Superviseur non trouvé"));
        
        List<NotificationSuperviseur> notifications = notificationSuperviseurRepository
                .findBySuperviseurAndStatutOrderByDateCreationDesc(superviseur, StatutNotification.NON_LU);
        
        LocalDateTime now = LocalDateTime.now();
        notifications.forEach(notification -> {
            notification.setStatut(StatutNotification.LU);
            notification.setDateLecture(now);
        });
        
        notificationSuperviseurRepository.saveAll(notifications);
        logger.info("Toutes les notifications du superviseur {} marquées comme lues", 
                   superviseur.getUsername());
    }
    
    /**
     * Compter les notifications non lues d'un superviseur
     */
    public long countUnreadNotificationsBySuperviseur(Long superviseurId) {
        superviseur superviseur = superviseurRepository.findById(superviseurId)
                .orElseThrow(() -> new RuntimeException("Superviseur non trouvé"));
        
        return notificationSuperviseurRepository.countBySuperviseurAndStatut(superviseur, StatutNotification.NON_LU);
    }
    
    /**
     * Supprimer les anciennes notifications (plus de 30 jours)
     */
    public void cleanupOldNotifications() {
        LocalDateTime dateLimite = LocalDateTime.now().minusDays(30);
        notificationSuperviseurRepository.deleteOldNotifications(dateLimite);
        logger.info("Nettoyage des notifications anciennes des superviseurs effectué");
    }
    
    /**
     * Convertir une entité NotificationSuperviseur en DTO
     */
    private NotificationSuperviseurDTO convertToDTO(NotificationSuperviseur notification) {
        NotificationSuperviseurDTO dto = new NotificationSuperviseurDTO();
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
            dto.setNomMerchandiser(notification.getMerchandiser().getNom() + " " + 
                                 notification.getMerchandiser().getPrenom());
        }
        
        return dto;
    }
}
